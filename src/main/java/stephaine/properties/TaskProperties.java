package stephaine.properties;

import lombok.Data;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

/**
 * Task Config properties {@link stephaine.core.Task}
 */
@Data
@Validated
public class TaskProperties {

    /**
     * 任务配置文件所在目录，多个目录用逗号分隔
     */
    private String locations;
    /**
     * 任务配置
     */
    @NotEmpty
    private Config[] configs;

    @Data
    public static class Config {

        /**
         * 任务名称
         */
        @NotBlank
        private String name;
        /**
         * 任务描述
         */
        private String description;
        /**
         * 命令行工具
         */
        @NotBlank
        private String commandTool;
        /**
         * 脚本文件名，如果命令内容在多个文件中，则用逗号分隔
         */
        @NotEmpty
        private String[] scripts;
        /**
         * 是否并行执行
         */
        private boolean parallel;
    }
}
