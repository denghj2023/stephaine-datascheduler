package stephaine.core;

import java.util.Map;

/**
 * 调度
 */
public interface Scheduling {

    /**
     * 调度名称
     */
    String getName();

    /**
     * 调度描述
     */
    String getDescription();

    /**
     * 任务
     */
    Task[] getTasks();

    /**
     * 执行间隔时长
     */
    Long getDelay();

    /**
     * 参数，当使用delay时，此参数为delay的参数
     * <p>
     * Key: Task Name
     * Value:  Args
     */
    Map<String, String[]> getDelayArgs();

    /**
     * 参数，当使用delay时，此参数为delay的参数
     *
     * @param taskName 任务名称
     */
    String[] getDelayArgs(String taskName);

    /**
     * cron表达式
     */
    String getCron();

    /**
     * 参数，当使用cron表达式时，此参数为cron表达式的参数
     * <p>
     * Key: Task Name
     * Value: Args
     */
    Map<String, String[]> getCronArgs();

    /**
     * 参数，当使用cron表达式时，此参数为cron表达式的参数
     *
     * @param taskName 任务名称
     */
    String[] getCronArgs(String taskName);

    /**
     * 执行Delay任务
     */
    void runDelayTask();

    /**
     * 执行Delay任务
     *
     * @param delayArgs 参数
     */
    void runDelayTask(Map<String, String[]> delayArgs);

    /**
     * 执行定时任务
     */
    void runCronTask();

    /**
     * 执行定时任务
     *
     * @param cronArgs 参数
     */
    void runCronTask(Map<String, String[]> cronArgs);
}
