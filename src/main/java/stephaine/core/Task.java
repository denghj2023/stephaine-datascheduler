package stephaine.core;

/**
 * 任务
 */
public interface Task {

    /**
     * 任务名称
     */
    String getName();

    /**
     * 任务描述
     */
    String getDescription();

    /**
     * 使用的命令行工具
     */
    CommandTool getCommandTool();

    /**
     * 命令
     */
    Command[] getCommands();

    /**
     * 是否并行执行
     */
    boolean isParallel();

    /**
     * 执行
     */
    void run(String... args);
}
