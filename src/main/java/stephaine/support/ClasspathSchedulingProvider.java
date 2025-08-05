package stephaine.support;

import lombok.extern.slf4j.Slf4j;
import stephaine.core.Scheduling;
import stephaine.core.SchedulingProvider;
import stephaine.core.Task;
import stephaine.core.TaskProvider;
import stephaine.exception.SchedulerConfigErrorException;
import stephaine.properties.SchedulingProperties;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Load scheduling from classpath
 */
@Slf4j
public class ClasspathSchedulingProvider implements SchedulingProvider {

    /**
     * scheduling name -> scheduling
     */
    private final Map<String, SimpleScheduling> schedulingMap = new ConcurrentHashMap<>();

    @Resource
    private SchedulingProperties schedulingProperties;
    @Resource
    private TaskProvider taskProvider;

    @PostConstruct
    public void loadScheduling() {
        if (schedulingProperties.getConfigs() == null) {
            return;
        }
        for (SchedulingProperties.Config config : schedulingProperties.getConfigs()) {
            if (schedulingMap.containsKey(config.getName())) {
                throw new SchedulerConfigErrorException("Scheduling [" + config.getName() + "] Already Exists.");
            }

            Task[] tasks = this.getTasks(config.getTasks());

            SimpleScheduling scheduling = new SimpleScheduling();
            scheduling.setName(config.getName());
            scheduling.setDescription(config.getDescription());
            scheduling.setTasks(tasks);
            scheduling.setDelay(config.getDelaySecond() == null ? null : config.getDelaySecond() * 1000);
            scheduling.setDelayArgs(config.getDelayArgs());
            scheduling.setCron(config.getCron());
            scheduling.setCronArgs(config.getCronArgs());

            schedulingMap.put(scheduling.getName(), scheduling);
            log.info("Scheduling [{}] Loaded.", scheduling.getName());
        }
    }

    // 根据任务名称获取任务
    Task[] getTasks(String[] taskNames) {
        return Arrays.stream(taskNames)
                .map(taskName -> {
                    Task task = taskProvider.getTask(taskName);
                    if (task == null) {
                        throw new SchedulerConfigErrorException("Task [" + taskName + "] Not Found.");
                    }
                    return task;
                })
                .toArray(Task[]::new);
    }

    @Override
    public Scheduling[] getScheduling() {
        return schedulingMap.values().toArray(new Scheduling[0]);
    }

    @Override
    public Scheduling getScheduling(String name) {
        return schedulingMap.get(name);
    }
}
