package AST;

/**
 * Base interface for all statement nodes (grammar.md section 6.1).
 * Extends {@link Node} so every statement exposes its source position.
 * The interface is sealed, so a {@code switch} over it must handle every node type.
 */
public sealed interface Stmt extends Node
        permits Assign, ExitStmt, ExprStmt, ForStmt, IfStmt, LoopStmt, PrintStmt,
                ReturnStmt, VarDecl, WhileStmt {
}
