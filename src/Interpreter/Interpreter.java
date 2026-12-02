package Interpreter;

import AST.*;
import SemanticAnalyzer.OperationException;
import SemanticAnalyzer.Operations;

import java.util.ArrayList;
import java.util.List;

/** Executes Project D syntax trees using lexical scopes. */
public class Interpreter {

    private Environment environment = new Environment(null);

    /**
     * Executes top-level statements in order and retains global bindings between calls.
     * @param program the semantically checked program
     * @throws RuntimeError if execution encounters a language-level error
     */
    public void run(Program program) {
        try {
            for (Stmt statement : program.getStatements()) {
                execute(statement);
            }
        } catch (StackOverflowError e) {
            throw new RuntimeError("too deep recursion");
        }
    }

    // Statements
    private void execute(Stmt stmt) {
        switch (stmt) {
            case VarDecl d -> {
                for (VarDef def : d.getDefs()) {
                    Object value = def.getInit() == null ? NoneValue.NONE : evaluate(def.getInit());
                    environment.declare(def.getName(), value);
                }
            }
            case Assign a -> assign(a.getTarget(), evaluate(a.getValue()));
            case ExprStmt e -> evaluate(e.getCall());
            case IfStmt i -> {
                if (condition(i.getCond(), "if")) {
                    executeBlock(i.getThenBody(), new Environment(environment));
                } else if (i.getElseBody() != null) {
                    executeBlock(i.getElseBody(), new Environment(environment));
                }
            }
            case WhileStmt w -> {
                try {
                    while (condition(w.getCond(), "while")) {
                        executeBlock(w.getBody(), new Environment(environment));
                    }
                } catch (ExitSignal exit) {
                    // 'exit' leaves the loop
                }
            }
            case LoopStmt l -> {
                try {
                    while (true) {
                        executeBlock(l.getBody(), new Environment(environment));
                    }
                } catch (ExitSignal exit) {
                    // 'exit' leaves the loop
                }
            }
            case ForStmt f -> executeFor(f);
            case ExitStmt e -> throw new ExitSignal();
            case ReturnStmt r -> {
                Object value = r.getValue() == null ? NoneValue.NONE : evaluate(r.getValue());
                throw new ReturnSignal(value);
            }
            case PrintStmt p -> print(p);
        }
    }

    private void executeBlock(List<Stmt> statements, Environment scope) {
        Environment previous = environment;
        environment = scope;
        try {
            for (Stmt statement : statements) {
                execute(statement);
            }
        } finally {
            environment = previous;
        }
    }

    private boolean condition(Expr cond, String statement) {
        Object value = evaluate(cond);
        if (!(value instanceof Boolean b)) {
            throw new RuntimeError(cond, "condition of '" + statement + "' must be bool, found "
                    + Values.typeName(value));
        }
        return b;
    }

    private void executeFor(ForStmt f) {
        try {
            if (f.getEnd() != null) {
                // for i in a..b: both bounds are computed once, b is included
                long from = rangeBound(f.getStart());
                long to = rangeBound(f.getEnd());
                for (long i = from; i <= to; i++) {
                    iterate(f, i);
                }
            } else {
                // for x in array / tuple
                for (Object element : elementsOf(f.getStart())) {
                    iterate(f, element);
                }
            }
        } catch (ExitSignal exit) {
            // 'exit' leaves the loop
        }
    }

    // One iteration of a for loop: the loop variable and the body share one new scope
    private void iterate(ForStmt f, Object value) {
        Environment scope = new Environment(environment);
        if (f.getVarName() != null) {
            scope.declare(f.getVarName(), value);
        }
        executeBlock(f.getBody(), scope);
    }

    private long rangeBound(Expr bound) {
        Object value = evaluate(bound);
        if (!(value instanceof Long l)) {
            throw new RuntimeError(bound, "range bounds must be int, found " + Values.typeName(value));
        }
        return l;
    }

    // A copy of the elements, so that the loop body can change the array safely
    private List<Object> elementsOf(Expr collection) {
        Object value = evaluate(collection);
        return switch (value) {
            case ArrayValue a -> new ArrayList<>(a.values());
            case TupleValue t -> new ArrayList<>(t.values());
            default -> throw new RuntimeError(collection, "cannot iterate over " + Values.typeName(value));
        };
    }

    private void print(PrintStmt p) {
        StringBuilder line = new StringBuilder();
        for (Expr expr : p.getValues()) {
            // values are separated by a space, unless the previous text already ends with one
            if (!line.isEmpty() && !Character.isWhitespace(line.charAt(line.length() - 1))) {
                line.append(' ');
            }
            line.append(Values.format(evaluate(expr)));
        }
        IO.println(line);
    }

    private void assign(Expr target, Object value) {
        switch (target) {
            case Ident t -> environment.assign(t.getName(), value);
            case IndexExpr t -> {
                ArrayValue array = toArray(evaluate(t.getTarget()), t);
                array.set(toIndex(evaluate(t.getIndex()), t.getIndex()), value);
            }
            case FieldAccess t -> {
                TupleValue tuple = toTuple(evaluate(t.getTarget()), t);
                tuple.set(fieldNumber(tuple, t), value);
            }
            case TupleIndex t -> {
                TupleValue tuple = toTuple(evaluate(t.getTarget()), t);
                tuple.set(checkTupleIndex(tuple, t), value);
            }
            default -> throw new IllegalStateException("cannot assign to " + target);   // not allowed by the parser
        }
    }

    // Expressions

    private Object evaluate(Expr expr) {
        return switch (expr) {
            case IntLit e -> e.getValue();
            case RealLit e -> e.getValue();
            case StringLit e -> e.getValue();
            case BoolLit e -> e.getValue();
            case NoneLit e -> NoneValue.NONE;
            case Ident e -> environment.get(e.getName());
            case ArrayLit e -> new ArrayValue(evaluateAll(e.getElements()));
            case TupleLit e -> evaluateTuple(e);
            case FuncLit e -> new FunctionValue(e, environment);
            case BinaryExpr e -> evaluateBinary(e);
            case UnaryExpr e -> evaluateUnary(e);
            case IsExpr e -> Values.typeOf(evaluate(e.getOperand())) == e.getType();
            case CallExpr e -> call(e);
            case IndexExpr e -> {
                ArrayValue array = toArray(evaluate(e.getTarget()), e);
                long index = toIndex(evaluate(e.getIndex()), e.getIndex());
                if (!array.has(index)) {
                    throw new RuntimeError(e, "array has no element with index " + index);
                }
                yield array.get(index);
            }
            case FieldAccess e -> {
                TupleValue tuple = toTuple(evaluate(e.getTarget()), e);
                yield tuple.get(fieldNumber(tuple, e));
            }
            case TupleIndex e -> {
                TupleValue tuple = toTuple(evaluate(e.getTarget()), e);
                yield tuple.get(checkTupleIndex(tuple, e));
            }
        };
    }

    private List<Object> evaluateAll(List<Expr> exprs) {
        List<Object> values = new ArrayList<>();
        for (Expr expr : exprs) {
            values.add(evaluate(expr));
        }
        return values;
    }

    private TupleValue evaluateTuple(TupleLit tuple) {
        List<String> names = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        for (TupleElem element : tuple.getElements()) {
            names.add(element.getName());
            values.add(evaluate(element.getValue()));
        }
        return new TupleValue(names, values);
    }

    private Object evaluateBinary(BinaryExpr e) {
        BinaryOp op = e.getOp();
        Object left = evaluate(e.getLeft());
        if (op == BinaryOp.AND && Boolean.FALSE.equals(left)) {
            return false;
        }
        if (op == BinaryOp.OR && Boolean.TRUE.equals(left)) {
            return true;
        }
        Object right = evaluate(e.getRight());

        if (Values.isSimple(left) && Values.isSimple(right)) {
            try {
                return Operations.binary(op, left, right);   // the same rules as in the optimizer
            } catch (OperationException ex) {
                throw new RuntimeError(e, ex.getMessage());
            }
        }
        if (op == BinaryOp.EQUAL) {
            return Values.equal(left, right);
        }
        if (op == BinaryOp.NOT_EQUAL) {
            return !Values.equal(left, right);
        }
        if (op == BinaryOp.ADD && left instanceof ArrayValue l && right instanceof ArrayValue r) {
            return l.concat(r);
        }
        if (op == BinaryOp.ADD && left instanceof TupleValue l && right instanceof TupleValue r) {
            return concatTuples(l, r, e);
        }
        throw new RuntimeError(e, "operator '" + Operations.symbol(op) + "' cannot be applied to "
                + Values.typeName(left) + " and " + Values.typeName(right));
    }

    private TupleValue concatTuples(TupleValue left, TupleValue right, Node where) {
        for (int i = 1; i <= right.size(); i++) {
            String name = right.getName(i);
            if (name != null && left.indexOf(name) != 0) {
                throw new RuntimeError(where, "tuple element '" + name + "' is declared twice");
            }
        }
        return left.concat(right);
    }

    private Object evaluateUnary(UnaryExpr e) {
        Object operand = evaluate(e.getOperand());
        if (!Values.isSimple(operand)) {
            throw new RuntimeError(e, "operator '" + Operations.symbol(e.getOp()) + "' cannot be applied to "
                    + Values.typeName(operand));
        }
        try {
            return Operations.unary(e.getOp(), operand);
        } catch (OperationException ex) {
            throw new RuntimeError(e, ex.getMessage());
        }
    }

    private Object call(CallExpr e) {
        Object callee = evaluate(e.getCallee());
        if (!(callee instanceof FunctionValue function)) {
            throw new RuntimeError(e, "cannot call a value of type " + Values.typeName(callee));
        }
        List<Object> args = evaluateAll(e.getArgs());
        List<String> params = function.code().getParams();
        if (args.size() != params.size()) {
            throw new RuntimeError(e, "the function expects " + params.size() + " argument(s), found " + args.size());
        }

        // parameters and the body share one new scope; its parent is the scope where the function was created
        Environment scope = new Environment(function.closure());
        for (int i = 0; i < params.size(); i++) {
            scope.declare(params.get(i), args.get(i));
        }
        try {
            executeBlock(function.code().getBody(), scope);
        } catch (ReturnSignal r) {
            return r.value;
        }
        return NoneValue.NONE;   // the body ended without 'return'
    }

    // Arrays and tuples

    private ArrayValue toArray(Object value, Node where) {
        if (!(value instanceof ArrayValue array)) {
            throw new RuntimeError(where, "cannot index a value of type " + Values.typeName(value));
        }
        return array;
    }

    private long toIndex(Object value, Node where) {
        if (!(value instanceof Long index)) {
            throw new RuntimeError(where, "index must be int, found " + Values.typeName(value));
        }
        if (index < 1) {
            throw new RuntimeError(where, "array indexes start from 1, found " + index);
        }
        return index;
    }

    private TupleValue toTuple(Object value, Node where) {
        if (!(value instanceof TupleValue tuple)) {
            throw new RuntimeError(where, "cannot access an element of a value of type " + Values.typeName(value));
        }
        return tuple;
    }

    private int fieldNumber(TupleValue tuple, FieldAccess access) {
        int number = tuple.indexOf(access.getName());
        if (number == 0) {
            throw new RuntimeError(access, "tuple has no element '" + access.getName() + "'");
        }
        return number;
    }

    private int checkTupleIndex(TupleValue tuple, TupleIndex access) {
        if (access.getIndex() > tuple.size()) {
            throw new RuntimeError(access, "tuple has " + tuple.size() + " element(s), found ." + access.getIndex());
        }
        return access.getIndex();
    }

    // Signals for 'exit' and 'return'

    private static final class ExitSignal extends RuntimeException {
        ExitSignal() {
            super(null, null, false, false);
        }
    }

    private static final class ReturnSignal extends RuntimeException {
        final Object value;

        ReturnSignal(Object value) {
            super(null, null, false, false);
            this.value = value;
        }
    }
}
