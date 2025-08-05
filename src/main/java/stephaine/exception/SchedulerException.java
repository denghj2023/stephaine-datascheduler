package stephaine.exception;

/**
 * 配置错误异常
 */
public class SchedulerException extends RuntimeException {

    public SchedulerException(String message) {
        super(message);
    }

    public SchedulerException(String message, Throwable e) {
        super(message, e);
    }
}
