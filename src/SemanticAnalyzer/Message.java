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
        ERROR,
        WARNING
    }

    public static Message error(Node node, String text) {
        return new Message(Severity.ERROR, node.getLine(), node.getColumn(), text);
    }

    public static Message warning(Node node, String text) {
        return new Message(Severity.WARNING, node.getLine(), node.getColumn(), text);
    }

    public boolean isError() {
        return severity == Severity.ERROR;
    }

    @Override
    public String toString() {
        return severity.name().toLowerCase() + " [line " + line + " symbol " + column + "] " + text;
    }
}
