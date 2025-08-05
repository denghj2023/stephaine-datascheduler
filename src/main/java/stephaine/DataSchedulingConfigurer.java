package stephaine;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.scheduling.config.IntervalTask;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import stephaine.core.Scheduling;
import stephaine.core.SchedulingProvider;

import javax.annotation.Nonnull;
import javax.annotation.Resource;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Scheduling Register
 */
@Slf4j
public class DataSchedulingConfigurer implements SchedulingConfigurer {

    @Resource
    private SchedulingProvider schedulingProvider;

    @Override
    public void configureTasks(@Nonnull ScheduledTaskRegistrar taskRegistrar) {
        taskRegistrar.setScheduler(new ScheduledThreadPoolExecutor(schedulingProvider.getScheduling().length,
                new CustomizableThreadFactory("scheduler-"),
                new ThreadPoolExecutor.CallerRunsPolicy()));

        for (Scheduling scheduling : schedulingProvider.getScheduling()) {
            this.registerScheduling(taskRegistrar, scheduling);
        }
    }

    void registerScheduling(ScheduledTaskRegistrar taskRegistrar, Scheduling scheduling) {
        if (scheduling.getDelay() != null) {
            IntervalTask intervalTask = new IntervalTask(scheduling::runDelayTask,
                    scheduling.getDelay(),
                    RandomUtils.nextLong(1000, 15000));
            taskRegistrar.addFixedDelayTask(intervalTask);
            log.info("JobScheduling [{}: delay {}] Registered.", scheduling.getName(), scheduling.getDelay());
        }
        if (scheduling.getCron() != null) {
            taskRegistrar.addCronTask(scheduling::runCronTask, scheduling.getCron());
            log.info("JobScheduling [{}: cron {}] Registered.", scheduling.getName(), scheduling.getCron());
        }
    }
}
