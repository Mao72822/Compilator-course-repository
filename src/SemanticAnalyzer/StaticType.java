package SemanticAnalyzer;

import AST.*;

/**
 * Finds the type of an expression when it is known without running the program,
 * e.g. {@code 5} is int, {@code [1, 2]} is array, {@code x < 3} is bool.
 * Returns null when the type is unknown (variables, calls, indexing, ...).
 */
public final class StaticType {

    private StaticType() {
    }

    /**
     * Infers an expression's result type from its syntax and operand types.
     * @param expr the expression to inspect
     * @return the inferred type, or {@code null} if it cannot be inferred or the operation is invalid
     */
    public static TypeKind of(Expr expr) {
        return switch (expr) {
            case IntLit e -> TypeKind.INT;
            case RealLit e -> TypeKind.REAL;
            case StringLit e -> TypeKind.STRING;
            case BoolLit e -> TypeKind.BOOL;
            case NoneLit e -> TypeKind.NONE;
            case ArrayLit e -> TypeKind.ARRAY;
            case TupleLit e -> TypeKind.TUPLE;
            case FuncLit e -> TypeKind.FUNC;
            case IsExpr e -> TypeKind.BOOL;
            case BinaryExpr e -> {
                TypeKind left = of(e.getLeft());
                TypeKind right = of(e.getRight());
                if (left != null && right != null) {
                    // null if the operation is invalid: that error is reported once, not again by the parent
                    yield Operations.binaryType(e.getOp(), left, right);
                }
                yield Operations.returnsBool(e.getOp()) ? TypeKind.BOOL : null;
            }
            case UnaryExpr e -> {
                TypeKind operand = of(e.getOperand());
                if (operand != null) {
                    yield Operations.unaryType(e.getOp(), operand);
                }
                yield e.getOp() == UnaryOp.NOT ? TypeKind.BOOL : null;
            }
            case Ident e -> null;
            case CallExpr e -> null;
            case IndexExpr e -> null;
            case FieldAccess e -> null;
            case TupleIndex e -> null;
        };
    }
}
