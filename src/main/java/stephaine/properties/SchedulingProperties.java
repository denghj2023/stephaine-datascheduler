package stephaine.properties;

import lombok.Data;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotBlank;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Scheduling Config properties
 */
@Data
@Validated
public class SchedulingProperties {

    /**
     * 是否启用调度
     */
    private boolean enabled = true;
    private Config[] configs;

    @Data
    public static class Config {

        /**
         * 调度名称
         */
        @NotBlank
        private String name;
        /**
         * 调度描述
         */
        private String description;
        /**
         * 任务名称, 为空时默认为调度名称
         */
        private String[] tasks;
        /**
         * 间隔时间
         */
        private Long delaySecond;
        /**
         * 默认的调度参数，如果Task没有配置参数，则使用默认参数
         */
        private String[] defaultDelayArgs;
        /**
         * 调度参数
         * <p>
         * KEY: 任务名称
         * VALUE: 参数
         */
        private Map<String, String[]> delayArgs;
        /**
         * cron表达式
         */
        private String cron;
        /**
         * 默认的cron参数，如果Task没有配置参数，则使用默认参数
         */
        private String[] defaultCronArgs;
        /**
         * cron参数
         * <p>
         * KEY: 任务名称
         * VALUE: 参数
         */
        private Map<String, String[]> cronArgs;

        public String[] getTasks() {
            return tasks == null ? new String[]{name} : tasks;
        }

        public Map<String, String[]> getDelayArgs() {
            if (defaultDelayArgs == null)
                return delayArgs;
            if (delayArgs == null)
                delayArgs = new LinkedHashMap<>();
            for (String task : this.getTasks())
                delayArgs.putIfAbsent(task, defaultDelayArgs);
            return delayArgs;
        }

        public Map<String, String[]> getCronArgs() {
            if (defaultCronArgs == null)
                return cronArgs;
            if (cronArgs == null)
                cronArgs = new LinkedHashMap<>();
            for (String task : this.getTasks())
                cronArgs.putIfAbsent(task, defaultCronArgs);
            return cronArgs;
        }
    }
}
