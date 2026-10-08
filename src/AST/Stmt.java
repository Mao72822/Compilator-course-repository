package AST;

/**
 * Base interface for all statement nodes (grammar.md section 6.1).
 * Extends {@link Node} so every statement exposes its source position.
 */
public interface Stmt extends Node {
}
