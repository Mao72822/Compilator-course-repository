package SemanticAnalyzer;

import AST.Node;

/**
 * A semantic diagnostic with a severity and source position.
 * @param severity the diagnostic severity
 * @param line the one-based source line
 * @param column the one-based source column
 * @param text the diagnostic description
 */
public record Message(Severity severity, int line, int column, String text) {

    /** Severity levels reported by the semantic checker. */
    public enum Severity {
        /** An error that prevents further processing. */
        ERROR,
        /** A diagnostic that allows processing to continue. */
        WARNING
    }

    /**
     * Creates an error at the supplied node's position.
     * @param node the node that triggered the diagnostic
     * @param text the diagnostic description
     * @return the error diagnostic
     */
    public static Message error(Node node, String text) {
        return new Message(Severity.ERROR, node.getLine(), node.getColumn(), text);
    }

    /**
     * Creates a warning at the supplied node's position.
     * @param node the node that triggered the diagnostic
     * @param text the diagnostic description
     * @return the warning diagnostic
     */
    public static Message warning(Node node, String text) {
        return new Message(Severity.WARNING, node.getLine(), node.getColumn(), text);
    }

    /** {@return whether this diagnostic is an error} */
    public boolean isError() {
        return severity == Severity.ERROR;
    }

    /**
     * Formats the diagnostic for display.
     * @return the severity, location, and diagnostic text
     */
    @Override
    public String toString() {
        return severity.name().toLowerCase() + " [line " + line + " symbol " + column + "] " + text;
    }
}
