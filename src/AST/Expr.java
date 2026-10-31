package AST;

/**
 * Base interface for all expression nodes (grammar.md section 6.2).
 * Extends {@link Node} so every expression exposes its source position.
 * The interface is sealed, so a {@code switch} over it must handle every node type.
 */
public sealed interface Expr extends Node
        permits ArrayLit, BinaryExpr, BoolLit, CallExpr, FieldAccess, FuncLit, Ident,
                IndexExpr, IntLit, IsExpr, NoneLit, RealLit, StringLit, TupleIndex,
                TupleLit, UnaryExpr {
}
