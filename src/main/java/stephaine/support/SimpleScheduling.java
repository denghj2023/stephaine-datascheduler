package stephaine.support;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.MDC;
import stephaine.core.Scheduling;
import stephaine.core.Task;
import stephaine.metrics.SchedulingMetrics;

import java.util.Map;

/**
 * Simple Task Scheduling
 */
@Slf4j
@Data
public class SimpleScheduling implements Scheduling, SchedulingMetrics {

    private String name;
    private String description;
    private Task[] tasks;
    private Long delay;
    private Map<String, String[]> delayArgs;
    private String cron;
    private Map<String, String[]> cronArgs;

    private int delayStatus = STATUS_NOT_STARTED;
    private int cronStatus = STATUS_NOT_STARTED;
    private Long delayLastExecuteAt;
    private Long cronLastExecute;
    private Long delayLastConsumeTime;
    private Long cronLastConsumeTime;

    @Override
    public void runDelayTask() {
        this.runDelayTask(delayArgs);
    }

    @Override
    public void runDelayTask(Map<String, String[]> argsMap) {
        long start = System.currentTimeMillis();
        try {
            MDC.put("traceId", this.getName() + "-" + RandomStringUtils.randomAlphanumeric(6));
            log.info("-----------------------------------------------");
            log.info("Scheduling [{}] {} start.\n", name, description);

            this.run(argsMap);
            this.setDelayStatus(STATUS_NORMAL);
            log.info("Scheduling [{}] success!", name);
        } catch (Exception e) {
            this.setDelayStatus(STATUS_EXCEPTION);
            log.error("Schedule [{}] error!", name, e);
            throw e;
        } finally {
            this.setDelayLastExecuteAt(System.currentTimeMillis());
            this.setDelayLastConsumeTime(System.currentTimeMillis() - start);
            log.info("Scheduling [{}] completed in {} ms.", name, System.currentTimeMillis() - start);
            log.info("-----------------------------------------------\n\n");
            MDC.remove("traceId");
        }
    }

    @Override
    public void runCronTask() {
        this.runCronTask(cronArgs);
    }

    @Override
    public void runCronTask(Map<String, String[]> cronArgsMap) {
        long start = System.currentTimeMillis();
        try {
            log.info("-----------------------------------------------");
            MDC.put("traceId", this.getName() + "-" + RandomStringUtils.randomAlphanumeric(6));
            log.info("Scheduling [{}] {} start.\n", name, description);

            this.run(cronArgsMap);
            this.setCronStatus(STATUS_NORMAL);
            log.info("Scheduling [{}] success!", name);
        } catch (Exception e) {
            this.setCronStatus(STATUS_EXCEPTION);
            log.error("Schedule [{}] error!", name, e);
            throw e;
        } finally {
            this.setCronLastExecute(System.currentTimeMillis());
            this.setCronLastConsumeTime(System.currentTimeMillis() - start);
            log.info("Scheduling [{}] completed in {} ms.", name, System.currentTimeMillis() - start);
            log.info("-----------------------------------------------\n\n");
            MDC.remove("traceId");
        }
    }

    void run(Map<String, String[]> argsMap) {
        for (Task task : tasks) {
            if (argsMap == null) {
                task.run();
            } else {
                String[] args = argsMap.get(task.getName());
                task.run(args);
            }
        }
    }

    @Override
    public String[] getDelayArgs(String taskName) {
        return delayArgs == null ? null : delayArgs.get(taskName);
    }

    @Override
    public String[] getCronArgs(String taskName) {
        return cronArgs == null ? null : cronArgs.get(taskName);
    }
}
