package stephaine.support;

import stephaine.core.TaskProvider;

import java.io.IOException;

/**
 * Task Provider base on file
 */
public interface FileTaskProvider extends TaskProvider {

    /**
     * 读取任务配置文件
     */
    void readAsTree() throws IOException;

    /**
     * 将任务配置文件映射为任务
     */
    void mapToTask() throws IOException;
}
