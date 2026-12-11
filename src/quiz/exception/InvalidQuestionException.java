package quiz.exception;

/**
 * Thrown when a question has invalid fields or an invalid CSV representation.
 */
public class InvalidQuestionException extends IllegalArgumentException {
    public InvalidQuestionException(String message) {
        super(message);
    }
}
