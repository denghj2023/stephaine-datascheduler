package stephaine;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.SchedulingConfiguration;
import stephaine.controller.DataSchedulerReplayController;
import stephaine.core.SchedulingProvider;
import stephaine.core.TaskProvider;
import stephaine.metrics.SchedulingMetricsRegister;
import stephaine.properties.SchedulingProperties;
import stephaine.properties.TaskProperties;
import stephaine.support.*;

@Configuration
@ConditionalOnBean(SchedulingConfiguration.class)
@ConditionalOnProperty(prefix = "datascheduler", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DataSchedulerAutoConfiguration {

    // 任务配置
    @Bean
    @ConfigurationProperties(prefix = "datascheduler.task")
    TaskProperties taskProperties() {
        return new TaskProperties();
    }

    // 调度策略配置
    @Bean
    @ConfigurationProperties(prefix = "datascheduler.scheduling")
    SchedulingProperties schedulingProperties() {
        return new SchedulingProperties();
    }

    // 调度配置
    @Bean
    DataSchedulingConfigurer DataSchedulingConfigurer() {
        return new DataSchedulingConfigurer();
    }

    // 调度指标
    @Bean
    @ConditionalOnClass(name = "io.micrometer.core.instrument.MeterRegistry")
    SchedulingMetricsRegister schedulingMetricsRegister() {
        return new SchedulingMetricsRegister();
    }

    // 调度策略提供者
    @Bean
    @Primary
    SchedulingProvider schedulingProvider() {
        return new MajorSchedulingProvider();
    }

    @Bean
    ClasspathSchedulingProvider classpathSchedulingProvider() {
        return new ClasspathSchedulingProvider();
    }

    // 任务提供者
    @Bean
    TaskProvider taskProvider() {
        return new MajorTaskProvider();
    }

    @Bean
    ClasspathTaskProvider classpathTaskProvider() {
        return new ClasspathTaskProvider();
    }

    // SQL命令工具
    @Bean
    SqlCommandTool sqlCommandTool() {
        return new SqlCommandTool();
    }

    // 回放控制器
    @Bean
    DataSchedulerReplayController dataSchedulerReplayController() {
        return new DataSchedulerReplayController();
    }
}
