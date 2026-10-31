package SemanticAnalyzer;

/**
 * Thrown by {@link Operations} when an operation cannot be performed,
 * e.g. {@code 1 + "a"} or division by zero.
 */
public class OperationException extends RuntimeException {

    public OperationException(String message) {
        super(message);
    }
}
