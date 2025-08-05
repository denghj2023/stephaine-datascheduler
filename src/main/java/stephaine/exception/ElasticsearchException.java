package stephaine.exception;

import java.io.IOException;

public class ElasticsearchException extends RuntimeException {

    public ElasticsearchException(String message) {
        super(message);
    }

    public ElasticsearchException(String message, IOException e) {
        super(message, e);
    }
}
