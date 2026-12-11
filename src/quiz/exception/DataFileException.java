package quiz.exception;

/**
 * Thrown when reading from or writing to a persistence file fails.
 */
public class DataFileException extends Exception {
    public DataFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
