package stephaine.support;

import stephaine.core.Scheduling;
import stephaine.core.SchedulingProvider;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Major Scheduling Provider, which is a composite of all Job Scheduling Providers
 */
public class MajorSchedulingProvider implements SchedulingProvider {

    @Resource
    private List<SchedulingProvider> schedulingProviders;

    @Override
    public Scheduling[] getScheduling() {
        return schedulingProviders.stream()
                .flatMap(provider -> Stream.of(provider.getScheduling()))
                .toArray(Scheduling[]::new);
    }

    @Override
    public Scheduling getScheduling(String name) {
        return schedulingProviders.stream()
                .map(provider -> provider.getScheduling(name))
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Scheduling [" + name + "] Not Found."));
    }
}
