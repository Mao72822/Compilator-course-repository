package SemanticAnalyzer;

import AST.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Simplifies a correct AST (docs/semantics.md, section 6):
 * <ol>
 *     <li>constant folding: {@code 2 * 3 + 1} becomes {@code 7};</li>
 *     <li>constant conditions: {@code if true}, {@code while false}, {@code while true};</li>
 *     <li>dead code: statements after {@code return} / {@code exit} are removed;</li>
 *     <li>unused variables are removed (only when this cannot change the program output).</li>
 * </ol>
 * The AST is immutable, so the optimizer does not change the given tree:
 * it builds and returns a new one. Run it only when the checker found no errors.
 */
public class Optimizer {

    private final Set<VarDef> unusedVariables;

    /**
     * Creates an optimizer configured with the results of semantic analysis.
     * @param unusedVariables the unused declaration nodes reported by {@link SemanticChecker#getUnusedVariables()}
     */
    public Optimizer(Set<VarDef> unusedVariables) {
        this.unusedVariables = unusedVariables;
    }

    /**
     * Applies constant folding, control-flow simplification, and unused-declaration elimination.
     * @param program the program that passed semantic analysis
     * @return the optimized program
     */
    public Program optimize(Program program) {
        return new Program(optimizeBlock(program.getStatements()), program.getLine(), program.getColumn());
    }

    // ------------------------------------------------------------------
    // Statements
    // ------------------------------------------------------------------

    private List<Stmt> optimizeBlock(List<Stmt> statements) {
        List<Stmt> result = new ArrayList<>();
        for (Stmt statement : statements) {
            result.addAll(optimizeStatement(statement));
            if (!result.isEmpty() && isJump(result.get(result.size() - 1))) {
                break;   // everything after return / exit is dead code
            }
        }
        return result;
    }

    private static boolean isJump(Stmt statement) {
        return statement instanceof ReturnStmt || statement instanceof ExitStmt;
    }

    /** Returns the optimized statement. The list can be empty (statement removed) or longer than one. */
    private List<Stmt> optimizeStatement(Stmt stmt) {
        return switch (stmt) {
            case VarDecl d -> optimizeVarDecl(d);
            case Assign a -> List.of(new Assign(optimizeExpr(a.getTarget()), optimizeExpr(a.getValue()),
                    a.getLine(), a.getColumn()));
            case ExprStmt e -> List.of(new ExprStmt(optimizeExpr(e.getCall()), e.getLine(), e.getColumn()));
            case IfStmt i -> optimizeIf(i);
            case WhileStmt w -> {
                Expr cond = optimizeExpr(w.getCond());
                if (cond instanceof BoolLit b && !b.getValue()) {
                    yield List.of();
                }
                List<Stmt> body = optimizeBlock(w.getBody());
                if (cond instanceof BoolLit) {
                    yield List.of(new LoopStmt(body, w.getLine(), w.getColumn()));
                }
                yield List.of(new WhileStmt(cond, body, w.getLine(), w.getColumn()));
            }
            case LoopStmt l -> List.of(new LoopStmt(optimizeBlock(l.getBody()), l.getLine(), l.getColumn()));
            case ForStmt f -> List.of(new ForStmt(
                    f.getVarName(),
                    optimizeExpr(f.getStart()),
                    f.getEnd() == null ? null : optimizeExpr(f.getEnd()),
                    optimizeBlock(f.getBody()),
                    f.getLine(), f.getColumn()));
            case ExitStmt e -> List.of(e);
            case ReturnStmt r -> r.getValue() == null
                    ? List.of(r)
                    : List.of(new ReturnStmt(optimizeExpr(r.getValue()), r.getLine(), r.getColumn()));
            case PrintStmt p -> List.of(new PrintStmt(optimizeAll(p.getValues()), p.getLine(), p.getColumn()));
        };
    }

    private List<Stmt> optimizeIf(IfStmt i) {
        Expr cond = optimizeExpr(i.getCond());
        if (!(cond instanceof BoolLit b)) {
            List<Stmt> elseBody = i.getElseBody() == null ? null : optimizeBlock(i.getElseBody());
            return List.of(new IfStmt(cond, optimizeBlock(i.getThenBody()), elseBody, i.getLine(), i.getColumn()));
        }

        List<Stmt> branch = b.getValue() ? i.getThenBody() : i.getElseBody();
        if (branch == null) {
            return List.of();
        }
        List<Stmt> body = optimizeBlock(branch);
        if (declaresVariables(body)) {
            // keep the 'if' so that the variables stay in their own scope
            BoolLit always = new BoolLit(true, cond.getLine(), cond.getColumn());
            return List.of(new IfStmt(always, body, null, i.getLine(), i.getColumn()));
        }
        return body;
    }

    private static boolean declaresVariables(List<Stmt> statements) {
        return statements.stream().anyMatch(s -> s instanceof VarDecl);
    }

    private List<Stmt> optimizeVarDecl(VarDecl d) {
        List<Stmt> result = new ArrayList<>();
        List<VarDef> kept = new ArrayList<>();
        for (VarDef def : d.getDefs()) {
            Expr init = def.getInit() == null ? null : optimizeExpr(def.getInit());
            if (unusedVariables.contains(def)) {
                if (init == null || isPure(init)) {
                    continue;   // remove the variable completely
                }
                if (init instanceof CallExpr call) {
                    // the variable is not needed, but the call may print something: keep the call
                    flush(kept, result, d);
                    result.add(new ExprStmt(call, def.getLine(), def.getColumn()));
                    continue;
                }
            }
            kept.add(new VarDef(def.getName(), init, def.getLine(), def.getColumn()));
        }
        flush(kept, result, d);
        return result;
    }

    private static void flush(List<VarDef> kept, List<Stmt> result, VarDecl original) {
        if (!kept.isEmpty()) {
            result.add(new VarDecl(new ArrayList<>(kept), original.getLine(), original.getColumn()));
            kept.clear();
        }
    }

    /** An expression is pure if computing it can neither fail nor have side effects. */
    private static boolean isPure(Expr expr) {
        return switch (expr) {
            case IntLit e -> true;
            case RealLit e -> true;
            case StringLit e -> true;
            case BoolLit e -> true;
            case NoneLit e -> true;
            case Ident e -> true;
            case FuncLit e -> true;   // creating a function does not run it
            case ArrayLit e -> e.getElements().stream().allMatch(Optimizer::isPure);
            case TupleLit e -> e.getElements().stream().allMatch(el -> isPure(el.getValue()));
            default -> false;
        };
    }

    // ------------------------------------------------------------------
    // Expressions
    // ------------------------------------------------------------------

    private List<Expr> optimizeAll(List<Expr> exprs) {
        List<Expr> result = new ArrayList<>();
        for (Expr expr : exprs) {
            result.add(optimizeExpr(expr));
        }
        return result;
    }

    private Expr optimizeExpr(Expr expr) {
        return switch (expr) {
            case IntLit e -> e;
            case RealLit e -> e;
            case StringLit e -> e;
            case BoolLit e -> e;
            case NoneLit e -> e;
            case Ident e -> e;
            case BinaryExpr e -> foldBinary(e);
            case UnaryExpr e -> foldUnary(e);
            case IsExpr e -> {
                Expr operand = optimizeExpr(e.getOperand());
                if (isPure(operand) && !(operand instanceof Ident)) {
                    yield new BoolLit(StaticType.of(operand) == e.getType(), e.getLine(), e.getColumn());
                }
                yield new IsExpr(operand, e.getType(), e.getLine(), e.getColumn());
            }
            case ArrayLit e -> new ArrayLit(optimizeAll(e.getElements()), e.getLine(), e.getColumn());
            case TupleLit e -> {
                List<TupleElem> elements = new ArrayList<>();
                for (TupleElem el : e.getElements()) {
                    elements.add(new TupleElem(el.getName(), optimizeExpr(el.getValue()), el.getLine(), el.getColumn()));
                }
                yield new TupleLit(elements, e.getLine(), e.getColumn());
            }
            case FuncLit e -> new FuncLit(e.getParams(), optimizeBlock(e.getBody()), e.getLine(), e.getColumn());
            case CallExpr e -> new CallExpr(optimizeExpr(e.getCallee()), optimizeAll(e.getArgs()),
                    e.getLine(), e.getColumn());
            case IndexExpr e -> new IndexExpr(optimizeExpr(e.getTarget()), optimizeExpr(e.getIndex()),
                    e.getLine(), e.getColumn());
            case FieldAccess e -> new FieldAccess(optimizeExpr(e.getTarget()), e.getName(), e.getLine(), e.getColumn());
            case TupleIndex e -> new TupleIndex(optimizeExpr(e.getTarget()), e.getIndex(), e.getLine(), e.getColumn());
        };
    }

    private Expr foldBinary(BinaryExpr e) {
        Expr left = optimizeExpr(e.getLeft());
        Expr right = optimizeExpr(e.getRight());
        Object leftValue = constantValue(left);
        Object rightValue = constantValue(right);
        if (leftValue != null && rightValue != null) {
            try {
                return toLiteral(Operations.binary(e.getOp(), leftValue, rightValue), e);
            } catch (OperationException ignored) {
                // e.g. 5 / (2 - 2): leave it, the interpreter will report the error
            }
        }
        return new BinaryExpr(e.getOp(), left, right, e.getLine(), e.getColumn());
    }

    private Expr foldUnary(UnaryExpr e) {
        Expr operand = optimizeExpr(e.getOperand());
        Object value = constantValue(operand);
        if (value != null) {
            try {
                return toLiteral(Operations.unary(e.getOp(), value), e);
            } catch (OperationException ignored) {
                // leave it, the interpreter will report the error
            }
        }
        return new UnaryExpr(e.getOp(), operand, e.getLine(), e.getColumn());
    }

    /** The value of a literal (Long, Double, String, Boolean), or null if the expression is not a literal. */
    private static Object constantValue(Expr expr) {
        return switch (expr) {
            case IntLit e -> e.getValue();
            case RealLit e -> e.getValue();
            case StringLit e -> e.getValue();
            case BoolLit e -> e.getValue();
            default -> null;
        };
    }

    private static Expr toLiteral(Object value, Node position) {
        int line = position.getLine();
        int column = position.getColumn();
        return switch (value) {
            case Long v -> new IntLit(v, line, column);
            case Double v -> new RealLit(v, line, column);
            case String v -> new StringLit(v, line, column);
            case Boolean v -> new BoolLit(v, line, column);
            default -> throw new IllegalArgumentException("not a simple value: " + value);
        };
    }
}
