package stephaine.support;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.util.StreamUtils;
import stephaine.core.Command;
import stephaine.core.CommandTool;
import stephaine.core.Task;
import stephaine.exception.SchedulerConfigErrorException;
import stephaine.properties.TaskProperties;
import stephaine.util.FileReadUtil;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Load task from classpath
 */
@Slf4j
public class ClasspathTaskProvider implements FileTaskProvider {

    /**
     * key: task name
     * value: script filename -> script file
     */
    private final Map<String, Map<String, org.springframework.core.io.Resource>> tree = new ConcurrentHashMap<>();
    /**
     * key: task name
     * value: task
     */
    private final Map<String, Task> taskMap = new ConcurrentHashMap<>();
    private static final String DEFAULT_CONFIG_ROOT = "classpath:/tasks/**/*";

    @Resource
    private TaskProperties taskProperties;
    @Resource
    private ApplicationContext applicationContext;

    @PostConstruct
    public void init() throws IOException {
        this.readAsTree();

        this.mapToTask();
    }

    @Override
    public void readAsTree() throws IOException {
        if (taskProperties.getLocations() != null) {
            String[] locations = Arrays.stream(taskProperties.getLocations().split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .toArray(String[]::new);
            for (String location : locations) {
                // 扫描脚本配置文件
                this.scanScriptConfig(location);
            }
        } else {
            // 扫描脚本配置文件
            this.scanScriptConfig(DEFAULT_CONFIG_ROOT);
        }
    }

    // 扫描脚本配置文件
    private void scanScriptConfig(String location) throws IOException {
        org.springframework.core.io.Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources(location == null ? DEFAULT_CONFIG_ROOT : location + "/**");

        for (org.springframework.core.io.Resource resource : resources) {
            // 推断任务名称
            String taskName = determineTaskName(resource.getURL());

            // 保存脚本配置文件
            Map<String, org.springframework.core.io.Resource> scriptFiles
                    = tree.computeIfAbsent(taskName, k -> new HashMap<>());
            String filename = FileReadUtil.removeFileExtension(Objects.requireNonNull(resource.getFilename()));
            scriptFiles.put(filename, resource);
        }
    }

    // 推断任务名称
    String determineTaskName(URL url) {
        return Optional.of(url.getPath().split("/"))
                .map(arr -> arr[arr.length - 2])
                .orElse(null);
    }

    @Override
    public void mapToTask() throws IOException {
        for (TaskProperties.Config config : taskProperties.getConfigs()) {
            String taskName = config.getName();
            CommandTool commandTool = applicationContext.getBean(config.getCommandTool() +
                    CommandTool.class.getSimpleName(), CommandTool.class);

            SimpleTask task = new SimpleTask();
            task.setName(taskName);
            task.setDescription(config.getDescription());
            task.setCommandTool(commandTool);
            task.setParallel(config.isParallel());
            task.setCommands(this.loadCommands(taskName, commandTool, config.getScripts())); // 加载命令

            if (this.taskMap.containsKey(config.getName())) {
                throw new SchedulerConfigErrorException("Task [" + config.getName() + "] already exists.");
            }

            this.taskMap.put(config.getName(), task);
            log.info("Task [{}] loaded.", config.getName());
        }
    }

    // 加载命令
    Command[] loadCommands(String taskName, CommandTool commandTool, String[] scriptConfigs) {
        Map<String, org.springframework.core.io.Resource> scriptFiles = tree.get(taskName);
        if (scriptFiles == null) {
            throw new SchedulerConfigErrorException("Task " + taskName + " does not have any Script configured.");
        }

        SimpleCommand[] commands = new SimpleCommand[scriptConfigs.length];
        int index = 0;
        for (String scriptConfig : scriptConfigs) {
            SimpleCommand simpleCommand = new SimpleCommand();
            simpleCommand.setName(scriptConfig);
            simpleCommand.setInput(this.readInput(commandTool, scriptConfig, scriptFiles)); // 读取输入

            commands[index++] = simpleCommand;
        }

        return commands;
    }

    // 读取输入
    Object readInput(CommandTool commandTool, String scriptConfig,
                     Map<String, org.springframework.core.io.Resource> scriptFiles) {
        // 输入类型
        Class<?> inputType = commandTool.getInputType();
        if (inputType == String.class) {
            return this.readFile(scriptConfig, scriptFiles);
        } else if (inputType.isArray()) {
            return Arrays.stream(scriptConfig.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .map(config -> this.readFile(config, scriptFiles))
                    .toArray(String[]::new);
        } else if (inputType.isAssignableFrom(Collection.class)) {
            return Arrays.stream(scriptConfig.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotBlank)
                    .map(config -> this.readFile(config, scriptFiles))
                    .collect(Collectors.toList());
        } else {
            Map<String, String> inputMap = Arrays.stream(scriptConfig.split(","))
                    .map(String::trim)
                    .map(s -> s.split("="))
                    .collect(Collectors.toMap(arr -> arr[0].trim(), arr -> arr[1].trim()));
            return readInputObject(inputType, inputMap, scriptFiles);
        }
    }

    String readFile(String scriptConfig, Map<String, org.springframework.core.io.Resource> scriptFiles) {
        scriptConfig = FileReadUtil.removeFileExtension(scriptConfig); // 移除扩展名
        org.springframework.core.io.Resource resource = scriptFiles.get(scriptConfig);
        if (resource == null) {
            throw new SchedulerConfigErrorException("Script file [" + scriptConfig + "] not found.");
        }

        try {
            return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SchedulerConfigErrorException("Read script file [" + scriptConfig + "] failed.", e);
        }
    }

    Object readInputObject(Class<?> inputType, Map<String, String> inputMap,
                           Map<String, org.springframework.core.io.Resource> scriptFiles) {
        Object input;
        try {
            input = inputType.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            throw new SchedulerConfigErrorException("Create input instance failed.", e);
        }

        for (Map.Entry<String, String> entry : inputMap.entrySet()) {
            String fieldName = entry.getKey();
            String scriptConfig = entry.getValue();
            String script = this.readFile(scriptConfig, scriptFiles);
            try {
                Method method = inputType.getDeclaredMethod("set" + StringUtils.capitalize(fieldName),
                        String.class);
                method.invoke(input, script);
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                throw new SchedulerConfigErrorException("Set input field failed.", e);
            }
        }

        return input;
    }

    @Override
    public Task getTask(String name) {
        return taskMap.get(name);
    }

    @Override
    public Task[] getTasks() {
        return taskMap.values().toArray(new Task[0]);
    }
}
