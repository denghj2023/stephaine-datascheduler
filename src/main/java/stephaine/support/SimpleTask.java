package stephaine.support;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import stephaine.core.Command;
import stephaine.core.CommandTool;
import stephaine.core.Task;
import stephaine.exception.SchedulerException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple Task
 */
@Data
@Slf4j
public class SimpleTask implements Task {

    /**
     * 任务锁：防止同一个任务并发执行
     */
    private static final Map<String, Task> PARALLEL_LOCK = new ConcurrentHashMap<>();

    private String name;
    private String description;
    private CommandTool commandTool;
    private Command[] commands;
    private boolean parallel;

    public SimpleTask() {
    }

    public SimpleTask(String name) {
        this.name = name;
    }

    @Override
    public void run(String... args) {
        long start = System.currentTimeMillis();
        try {
            if (!parallel) {
                log.info("Task [{}] pending ...", name);
                synchronized (PARALLEL_LOCK.computeIfAbsent(name, v -> new SimpleTask(name))) {
                    log.info("Task [{}] prepare to start.", name);
                    this.execute(args);
                }
            } else {
                this.execute(args);
            }
        } catch (Exception e) {
            log.info("Task [{}] error!", name);
            throw e;
        } finally {
            log.info("Task [{}] completed in {} ms.\n", name, System.currentTimeMillis() - start);
        }
    }

    void execute(String... args) {
        log.info("Task [{}] {} start.", name, description);
        if (args != null && args.length > 0) {
            for (Command command : commands) {
                for (String arg : args) {
                    commandTool.execute(command, arg);
                    // 间隔1秒
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new SchedulerException("Sleep error!", e);
                    }
                }
            }
        } else {
            for (Command command : commands) {
                commandTool.execute(command, null);
            }
        }
        log.info("Task [{}] success.", name);
    }
}
