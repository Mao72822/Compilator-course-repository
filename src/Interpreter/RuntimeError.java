package Interpreter;

import AST.Node;

/** Reports an error encountered while executing a Project D program. */
public class RuntimeError extends RuntimeException {

    /**
     * Creates an error with a source location.
     * @param where the AST node associated with the error
     * @param text the error description
     */
    public RuntimeError(Node where, String text) {
        super("runtime error [line " + where.getLine() + " symbol " + where.getColumn() + "] " + text);
    }

    /**
     * Creates an error without a source location.
     * @param text the error description
     */
    public RuntimeError(String text) {
        super("runtime error: " + text);
    }
}
