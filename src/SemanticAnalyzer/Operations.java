package SemanticAnalyzer;

import AST.BinaryOp;
import AST.TypeKind;
import AST.UnaryOp;

/**
 * The rules of the Project D operators (docs/semantics.md, section 4).
 * <p>
 * The semantic checker uses the type rules, the optimizer uses the value rules
 * for constant folding. The interpreter should use the same class, so that
 * folded and interpreted code always give the same result.
 * <p>
 * Values are plain Java objects: {@code Long} (int), {@code Double} (real),
 * {@code String} and {@code Boolean}. Arrays and tuples are not handled here.
 */
public final class Operations {

    private Operations() {
    }

    // ------------------------------------------------------------------
    // Type rules
    // ------------------------------------------------------------------

    /** Result type of {@code left op right}, or null if the operation is not allowed. */
    public static TypeKind binaryType(BinaryOp op, TypeKind left, TypeKind right) {
        boolean numbers = isNumber(left) && isNumber(right);
        return switch (op) {
            case ADD -> {
                if (numbers) {
                    yield numberType(left, right);
                }
                boolean concatenation = left == right
                        && (left == TypeKind.STRING || left == TypeKind.ARRAY || left == TypeKind.TUPLE);
                yield concatenation ? left : null;
            }
            case SUB, MUL, DIV -> numbers ? numberType(left, right) : null;
            case LESS, LESS_EQUAL, GREATER, GREATER_EQUAL -> numbers ? TypeKind.BOOL : null;
            case EQUAL, NOT_EQUAL -> TypeKind.BOOL;
            case AND, OR, XOR -> left == TypeKind.BOOL && right == TypeKind.BOOL ? TypeKind.BOOL : null;
        };
    }

    /** Result type of {@code op operand}, or null if the operation is not allowed. */
    public static TypeKind unaryType(UnaryOp op, TypeKind operand) {
        return switch (op) {
            case PLUS, MINUS -> isNumber(operand) ? operand : null;
            case NOT -> operand == TypeKind.BOOL ? TypeKind.BOOL : null;
        };
    }

    /** True for operators whose result is always bool (if the operation succeeds). */
    public static boolean returnsBool(BinaryOp op) {
        return switch (op) {
            case ADD, SUB, MUL, DIV -> false;
            default -> true;
        };
    }

    // ------------------------------------------------------------------
    // Value rules
    // ------------------------------------------------------------------

    public static Object binary(BinaryOp op, Object left, Object right) {
        TypeKind leftType = typeOf(left);
        TypeKind rightType = typeOf(right);
        if (binaryType(op, leftType, rightType) == null) {
            throw new OperationException("operator '" + symbol(op) + "' cannot be applied to "
                    + typeName(leftType) + " and " + typeName(rightType));
        }

        if (op == BinaryOp.EQUAL || op == BinaryOp.NOT_EQUAL) {
            boolean equal = valuesEqual(left, right);
            return op == BinaryOp.EQUAL ? equal : !equal;
        }
        if (op == BinaryOp.AND) {
            return (Boolean) left && (Boolean) right;
        }
        if (op == BinaryOp.OR) {
            return (Boolean) left || (Boolean) right;
        }
        if (op == BinaryOp.XOR) {
            return (Boolean) left ^ (Boolean) right;
        }
        if (left instanceof String l && right instanceof String r) {
            return l + r;
        }
        if (op == BinaryOp.DIV && ((Number) right).doubleValue() == 0) {
            throw new OperationException("division by zero");
        }
        if (left instanceof Long l && right instanceof Long r) {
            return switch (op) {
                case ADD -> l + r;
                case SUB -> l - r;
                case MUL -> l * r;
                case DIV -> l / r;
                default -> compare(op, Long.compare(l, r));
            };
        }
        double l = ((Number) left).doubleValue();
        double r = ((Number) right).doubleValue();
        return switch (op) {
            case ADD -> l + r;
            case SUB -> l - r;
            case MUL -> l * r;
            case DIV -> l / r;
            default -> compare(op, Double.compare(l, r));
        };
    }

    public static Object unary(UnaryOp op, Object operand) {
        TypeKind type = typeOf(operand);
        if (unaryType(op, type) == null) {
            throw new OperationException("operator '" + symbol(op) + "' cannot be applied to " + typeName(type));
        }
        return switch (op) {
            case PLUS -> operand;
            case MINUS -> operand instanceof Long l ? (Object) (-l) : (Object) (-(Double) operand);
            case NOT -> !(Boolean) operand;
        };
    }

    public static TypeKind typeOf(Object value) {
        if (value instanceof Long) return TypeKind.INT;
        if (value instanceof Double) return TypeKind.REAL;
        if (value instanceof String) return TypeKind.STRING;
        if (value instanceof Boolean) return TypeKind.BOOL;
        throw new IllegalArgumentException("not a simple value: " + value);
    }

    // ------------------------------------------------------------------
    // Names for error messages
    // ------------------------------------------------------------------

    public static String typeName(TypeKind type) {
        return type.name().toLowerCase();
    }

    public static String symbol(BinaryOp op) {
        return switch (op) {
            case ADD -> "+";
            case SUB -> "-";
            case MUL -> "*";
            case DIV -> "/";
            case LESS -> "<";
            case LESS_EQUAL -> "<=";
            case GREATER -> ">";
            case GREATER_EQUAL -> ">=";
            case EQUAL -> "=";
            case NOT_EQUAL -> "/=";
            case AND -> "and";
            case OR -> "or";
            case XOR -> "xor";
        };
    }

    public static String symbol(UnaryOp op) {
        return switch (op) {
            case PLUS -> "+";
            case MINUS -> "-";
            case NOT -> "not";
        };
    }

    // ------------------------------------------------------------------

    private static boolean isNumber(TypeKind type) {
        return type == TypeKind.INT || type == TypeKind.REAL;
    }

    private static TypeKind numberType(TypeKind left, TypeKind right) {
        return left == TypeKind.INT && right == TypeKind.INT ? TypeKind.INT : TypeKind.REAL;
    }

    private static boolean valuesEqual(Object left, Object right) {
        if (left instanceof Number l && right instanceof Number r) {
            return l.doubleValue() == r.doubleValue();
        }
        return left.equals(right);
    }

    private static boolean compare(BinaryOp op, int result) {
        return switch (op) {
            case LESS -> result < 0;
            case LESS_EQUAL -> result <= 0;
            case GREATER -> result > 0;
            case GREATER_EQUAL -> result >= 0;
            default -> throw new IllegalArgumentException("not a comparison: " + op);
        };
    }
}
