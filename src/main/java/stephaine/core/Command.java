package stephaine.core;

/**
 * 命令
 */
public interface Command {

    /**
     * 命令名称
     */
    String getName();

    /**
     * 命令输入
     */
    Object getInput();
}
