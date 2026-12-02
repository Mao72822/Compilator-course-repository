package AST;

/** Base type for all expression nodes in the Project D syntax tree. */
public sealed interface Expr extends Node
        permits ArrayLit, BinaryExpr, BoolLit, CallExpr, FieldAccess, FuncLit, Ident,
                IndexExpr, IntLit, IsExpr, NoneLit, RealLit, StringLit, TupleIndex,
                TupleLit, UnaryExpr {
}
