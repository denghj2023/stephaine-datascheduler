package stephaine.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 文件读取工具类
 */
public class FileReadUtil {

    private FileReadUtil() {
    }

    /**
     * 读取文件树
     *
     * @return Map<JobName, Map < CommandName, File>>
     */
    public static Map<String, Map<String, File>> readFileTree(File root) {
        if (!root.exists()) {
            throw new IllegalArgumentException("No sql-jobs found in classpath.");
        }

        if (!root.isDirectory()) {
            throw new IllegalArgumentException("sql-jobs is not a directory.");
        }

        Map<String, Map<String, File>> tree = new LinkedHashMap<>();

        File[] jobFiles = root.listFiles();
        if (jobFiles == null || jobFiles.length == 0) {
            return Collections.emptyMap();
        }

        for (File jobFile : jobFiles) {
            if (!jobFile.isDirectory()) {
                throw new IllegalArgumentException("SqlJob is not a directory: " + jobFile.getName());
            }

            // 获取指令集文件
            File[] commandFiles = jobFile.listFiles();
            if (commandFiles == null || commandFiles.length == 0) {
                throw new IllegalArgumentException("No Commands found in SqlJob: " + jobFile.getName());
            }

            tree.put(jobFile.getName(), Arrays.stream(commandFiles)
                    .collect(Collectors.toMap(f -> removeFileExtension(f.getName()), f -> f))
            );
        }

        return tree;
    }

    /**
     * 读取文件内容
     *
     * @param file 文件
     * @return 文件内容
     */
    public static String readFile(File file) throws IOException {
        StringBuilder text = new StringBuilder();
        try (FileReader reader = new FileReader(file);
             BufferedReader br = new BufferedReader(reader)) {

            String line;
            while ((line = br.readLine()) != null) {
                text.append(line).append("\n");
            }
        }

        return text.toString();
    }

    // 移除文件扩展名
    public static String removeFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf(".");
        return lastDotIndex != -1 ? fileName.substring(0, lastDotIndex) : fileName;
    }
}
