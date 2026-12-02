package SemanticAnalyzer;

/**
 * Thrown by {@link Operations} when an operation cannot be performed,
 * e.g. {@code 1 + "a"} or division by zero.
 */
public class OperationException extends RuntimeException {

    /**
     * Creates an exception with a diagnostic message.
     * @param message the error description
     */
    public OperationException(String message) {
        super(message);
    }
}
