package stephaine.support;

import stephaine.core.Task;
import stephaine.core.TaskProvider;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Major Task Provider, which is a composite of all Task Providers
 */
public class MajorTaskProvider implements TaskProvider {

    @Resource
    private List<TaskProvider> taskProviders;

    @Override
    public Task getTask(String name) {
        return taskProviders.stream()
                .map(taskManager -> taskManager.getTask(name))
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Task not found. name: " + name));
    }

    @Override
    public Task[] getTasks() {
        return taskProviders.stream()
                .flatMap(taskManager -> Stream.of(taskManager.getTasks()))
                .toArray(Task[]::new);
    }
}
