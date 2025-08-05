package stephaine.core;

/**
 * 命令行工具
 */
public interface CommandTool {

    /**
     * 命令行工具名称
     */
    default String getName() {
        String simpleName = this.getClass().getSimpleName();
        return simpleName.substring(0, 1).toLowerCase() + simpleName.substring(1);
    }

    /**
     * 执行命令
     *
     * @param command 命令
     * @param arg     参数
     */
    void execute(Command command, String arg);

    /**
     * 命令输入类型
     */
    Class<?> getInputType();

    /**
     * 注入参数
     *
     * @param input 命令输入
     * @param args  参数
     * @return 注入参数后的命令输入
     */
    default String injectArgs(String input, String[] args) {
        if (args == null) {
            return input;
        }

        for (int i = 0; i < args.length; i++) {
            input = input.replace("$" + i, args[i].trim());
        }

        return input;
    }
}
