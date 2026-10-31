package SemanticAnalyzer;

import AST.Node;

/**
 * An error or a warning found by the semantic checker.
 * Errors stop the program from running, warnings do not.
 */
public record Message(Severity severity, int line, int column, String text) {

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
