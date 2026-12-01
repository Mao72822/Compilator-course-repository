package Interpreter;

import AST.TypeKind;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Values {

    private Values() {
    }

    public static TypeKind typeOf(Object value) {
        return switch (value) {
            case Long v -> TypeKind.INT;
            case Double v -> TypeKind.REAL;
            case String v -> TypeKind.STRING;
            case Boolean v -> TypeKind.BOOL;
            case NoneValue v -> TypeKind.NONE;
            case ArrayValue v -> TypeKind.ARRAY;
            case TupleValue v -> TypeKind.TUPLE;
            case FunctionValue v -> TypeKind.FUNC;
            default -> throw new IllegalArgumentException("not a D value: " + value);
        };
    }

    public static String typeName(Object value) {
        return typeOf(value).name().toLowerCase();
    }

    public static boolean isSimple(Object value) {
        return value instanceof Long || value instanceof Double
                || value instanceof String || value instanceof Boolean;
    }

    public static boolean equal(Object left, Object right) {
        if (left instanceof Number l && right instanceof Number r) {
            return l.doubleValue() == r.doubleValue();
        }
        if (left instanceof ArrayValue l && right instanceof ArrayValue r) {
            return equalArrays(l, r);
        }
        if (left instanceof TupleValue l && right instanceof TupleValue r) {
            return equalTuples(l, r);
        }
        return left.equals(right);
    }

    private static boolean equalArrays(ArrayValue left, ArrayValue right) {
        List<Map.Entry<Long, Object>> l = new ArrayList<>(left.entries());
        List<Map.Entry<Long, Object>> r = new ArrayList<>(right.entries());
        if (l.size() != r.size()) {
            return false;
        }
        for (int i = 0; i < l.size(); i++) {
            if (!l.get(i).getKey().equals(r.get(i).getKey())
                    || !equal(l.get(i).getValue(), r.get(i).getValue())) {
                return false;
            }
        }
        return true;
    }

    private static boolean equalTuples(TupleValue left, TupleValue right) {
        if (left.size() != right.size()) {
            return false;
        }
        for (int i = 1; i <= left.size(); i++) {
            String leftName = left.getName(i);
            String rightName = right.getName(i);
            boolean sameName = leftName == null ? rightName == null : leftName.equals(rightName);
            if (!sameName || !equal(left.get(i), right.get(i))) {
                return false;
            }
        }
        return true;
    }

    // Printing
    
    public static String format(Object value) {
        return value instanceof String s ? s : toText(value);
    }

    private static String toText(Object value) {
        return switch (value) {
            case String s -> "\"" + s + "\"";
            case ArrayValue a -> arrayText(a);
            case TupleValue t -> tupleText(t);
            case FunctionValue f -> "func";
            default -> value.toString();   // Long, Double, Boolean, NoneValue
        };
    }

    private static String arrayText(ArrayValue array) {
        boolean showKeys = !array.hasNoGaps();
        List<String> parts = new ArrayList<>();
        for (Map.Entry<Long, Object> entry : array.entries()) {
            String text = toText(entry.getValue());
            parts.add(showKeys ? entry.getKey() + ":=" + text : text);
        }
        return "[" + String.join(", ", parts) + "]";
    }

    private static String tupleText(TupleValue tuple) {
        List<String> parts = new ArrayList<>();
        for (int i = 1; i <= tuple.size(); i++) {
            String name = tuple.getName(i);
            String text = toText(tuple.get(i));
            parts.add(name == null ? text : name + ":=" + text);
        }
        return "{" + String.join(", ", parts) + "}";
    }
}
