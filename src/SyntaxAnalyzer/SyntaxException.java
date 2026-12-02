package SyntaxAnalyzer;

/**
 * Thrown when the token stream does not match the grammar (project D).
 * Carries a human-readable message including the offending source position.
 */
public class SyntaxException extends RuntimeException {

    public SyntaxException(String message) {
        super(message);
    }
}
