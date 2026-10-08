package AST;

/**
 * Base interface for all expression nodes (grammar.md section 6.2).
 * Extends {@link Node} so every expression exposes its source position.
 */
public interface Expr extends Node {
}
