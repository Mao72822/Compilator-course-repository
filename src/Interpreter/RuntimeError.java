package Interpreter;

import AST.Node;

/** Reports an error encountered while executing a Project D program. */
public class RuntimeError extends RuntimeException {

    public RuntimeError(Node where, String text) {
        super("runtime error [line " + where.getLine() + " symbol " + where.getColumn() + "] " + text);
    }

    public RuntimeError(String text) {
        super("runtime error: " + text);
    }
}
