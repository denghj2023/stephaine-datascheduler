package stephaine.metrics;

/**
 * Scheduler metrics
 */
public interface SchedulingMetrics {

    int STATUS_NOT_STARTED = 0;
    int STATUS_NORMAL = 1;
    int STATUS_EXCEPTION = 2;

    /**
     * Scheduler name
     */
    String getName();

    /**
     * Status of Scheduling with Delay
     *
     * @return 0: 未启动 1：正常；2: 异常
     */
    int getDelayStatus();

    /**
     * Status of Scheduling with Cron
     *
     * @return 0: 未启动 1：正常；2: 异常
     */
    int getCronStatus();

    /**
     * Last execute at of Scheduler with Delay
     */
    Long getDelayLastExecuteAt();

    /**
     * Last execute at of Scheduler with Cron
     */
    Long getCronLastExecute();

    /**
     * Last consume time of Scheduler with Delay
     */
    Long getDelayLastConsumeTime();

    /**
     * Last consume time of Scheduler with Cron
     */
    Long getCronLastConsumeTime();
}
