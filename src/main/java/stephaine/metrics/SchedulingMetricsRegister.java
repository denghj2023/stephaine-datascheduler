package stephaine.metrics;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import stephaine.core.SchedulingProvider;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Arrays;

public class SchedulingMetricsRegister {

    @Resource
    private MeterRegistry meterRegistry;
    @Resource
    private SchedulingProvider schedulingProvider;

    @PostConstruct
    public void register() {
        Arrays.stream(schedulingProvider.getScheduling())
                .filter(SchedulingMetrics.class::isInstance)
                .map(SchedulingMetrics.class::cast)
                .forEach(this::register);
    }

    void register(SchedulingMetrics m) {
        Gauge.builder("scheduling.delayStatus", m, SchedulingMetrics::getDelayStatus)
                .tag("name", m.getName())
                .register(meterRegistry);
        Gauge.builder("scheduling.cronStatus", m, SchedulingMetrics::getCronStatus)
                .tag("name", m.getName())
                .register(meterRegistry);

        Gauge.builder("scheduling.delayLastExecuteAt", m, SchedulingMetrics::getDelayLastExecuteAt)
                .tag("name", m.getName())
                .register(meterRegistry);
        Gauge.builder("scheduling.cronLastExecuteAt", m, SchedulingMetrics::getCronLastExecute)
                .tag("name", m.getName())
                .register(meterRegistry);

        Gauge.builder("scheduling.delayLastConsumeTime", m, SchedulingMetrics::getDelayLastConsumeTime)
                .tag("name", m.getName())
                .register(meterRegistry);
        Gauge.builder("scheduling.cronLastConsumeTime", m, SchedulingMetrics::getCronLastConsumeTime)
                .tag("name", m.getName())
                .register(meterRegistry);
    }
}
