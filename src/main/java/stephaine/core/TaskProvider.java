package stephaine.core;

/**
 * Task Provider
 */
public interface TaskProvider {

    /**
     * 获取任务
     */
    Task getTask(String name);

    /**
     * 获取所有任务
     */
    Task[] getTasks();
}
