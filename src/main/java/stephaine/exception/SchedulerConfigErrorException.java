package stephaine.exception;

/**
 * 配置错误异常
 */
public class SchedulerConfigErrorException extends RuntimeException {

    public SchedulerConfigErrorException(String message) {
        super(message);
    }

    public SchedulerConfigErrorException(String message, Throwable e) {
        super(message, e);
    }
}
