package SemanticAnalyzer;

import AST.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** Checks an AST for semantic errors and warnings and tracks unused declarations. */
public class SemanticChecker {

    private final List<Message> messages = new ArrayList<>();
    private final Set<VarDef> unusedVariables = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<String> reportedUndeclared = new HashSet<>();

    private Scope scope = null;
    private int loopDepth = 0;
    private boolean insideFunction = false;

    /**
     * Checks the program and sorts accumulated diagnostics by source position.
     * @param program the program to analyze
     */
    public void check(Program program) {
        enterScope();
        checkStatements(program.getStatements());
        exitScope();
        messages.sort(Comparator.comparingInt(Message::line).thenComparingInt(Message::column));
    }

    /**
     * Returns the checker's diagnostics.
     * @return the live list of errors and warnings
     */
    public List<Message> getMessages() {
        return messages;
    }

    /**
     * Tests whether checking produced a semantic error.
     * @return whether at least one diagnostic is an error
     */
    public boolean hasErrors() {
        return messages.stream().anyMatch(Message::isError);
    }

    /**
     * Returns declarations with no reads or assignments after initialization.
     * @return the live set of unused declarations, compared by node identity
     */
    public Set<VarDef> getUnusedVariables() {
        return unusedVariables;
    }

    // ------------------------------------------------------------------
    // Scopes
    // ------------------------------------------------------------------

    private void enterScope() {
        scope = new Scope(scope);
    }

    private void exitScope() {
        for (Symbol symbol : scope.getSymbols()) {
            if (symbol.getKind() == Symbol.Kind.VARIABLE && !symbol.isRead()) {
                messages.add(Message.warning(symbol.getDeclaration(),
                        "variable '" + symbol.getName() + "' is declared but never used"));
                if (!symbol.isAssigned()) {
                    unusedVariables.add((VarDef) symbol.getDeclaration());
                }
            }
        }
        scope = scope.getParent();
    }

    private void declare(Symbol symbol, Node where) {
        if (!scope.declare(symbol)) {
            error(where, "'" + symbol.getName() + "' is already declared in this scope");
        }
    }

    private Symbol resolve(Ident ident) {
        Symbol symbol = scope.lookup(ident.getName());
        if (symbol == null && reportedUndeclared.add(ident.getName())) {
            error(ident, "'" + ident.getName() + "' is not declared");
        }
        return symbol;
    }

    // ------------------------------------------------------------------
    // Statements
    // ------------------------------------------------------------------

    /** Checks a block that opens a new scope (then/else part, loop body). */
    private void checkBlock(List<Stmt> statements) {
        enterScope();
        checkStatements(statements);
        exitScope();
    }

    private void checkStatements(List<Stmt> statements) {
        boolean afterJump = false;
        boolean reported = false;
        for (Stmt statement : statements) {
            if (afterJump && !reported) {
                warning(statement, "unreachable code");
                reported = true;
            }
            checkStatement(statement);
            if (statement instanceof ReturnStmt || statement instanceof ExitStmt) {
                afterJump = true;
            }
        }
    }

    private void checkStatement(Stmt stmt) {
        switch (stmt) {
            case VarDecl d -> {
                for (VarDef def : d.getDefs()) {
                    checkVarDef(def);
                }
            }
            case Assign a -> {
                checkExpr(a.getValue());
                checkAssignTarget(a.getTarget());
            }
            case ExprStmt e -> checkExpr(e.getCall());
            case IfStmt i -> {
                checkCondition(i.getCond(), "if");
                checkBlock(i.getThenBody());
                if (i.getElseBody() != null) {
                    checkBlock(i.getElseBody());
                }
            }
            case WhileStmt w -> {
                checkCondition(w.getCond(), "while");
                loopDepth++;
                checkBlock(w.getBody());
                loopDepth--;
            }
            case LoopStmt l -> {
                loopDepth++;
                checkBlock(l.getBody());
                loopDepth--;
            }
            case ForStmt f -> checkFor(f);
            case ExitStmt e -> {
                if (loopDepth == 0) {
                    error(e, "'exit' is used outside of a loop");
                }
            }
            case ReturnStmt r -> {
                if (!insideFunction) {
                    error(r, "'return' is used outside of a function");
                }
                if (r.getValue() != null) {
                    checkExpr(r.getValue());
                }
            }
            case PrintStmt p -> {
                for (Expr value : p.getValues()) {
                    checkExpr(value);
                }
            }
        }
    }

    private void checkVarDef(VarDef def) {
        Symbol symbol = new Symbol(def.getName(), Symbol.Kind.VARIABLE, def);
        Expr init = def.getInit();
        if (init instanceof FuncLit) {
            // declare first, so that the function can call itself (recursion)
            declare(symbol, def);
            checkExpr(init);
        } else {
            // check first, so that 'var x := x + 1' does not see the new x
            if (init != null) {
                checkExpr(init);
            }
            declare(symbol, def);
        }
    }

    private void checkAssignTarget(Expr target) {
        if (target instanceof Ident ident) {
            Symbol symbol = resolve(ident);
            if (symbol != null) {
                symbol.markAssigned();
            }
        } else {
            // a[i] := ..., t.x := ... use the current value of a / t
            checkExpr(target);
        }
    }

    private void checkCondition(Expr cond, String statement) {
        checkExpr(cond);
        TypeKind type = StaticType.of(cond);
        if (type != null && type != TypeKind.BOOL) {
            error(cond, "condition of '" + statement + "' must be bool, found " + Operations.typeName(type));
        }
    }

    private void checkFor(ForStmt f) {
        checkExpr(f.getStart());
        TypeKind startType = StaticType.of(f.getStart());
        if (f.getEnd() == null) {
            if (startType != null && startType != TypeKind.ARRAY && startType != TypeKind.TUPLE) {
                error(f.getStart(), "cannot iterate over " + Operations.typeName(startType));
            }
        } else {
            checkExpr(f.getEnd());
            checkRangeBound(f.getStart());
            checkRangeBound(f.getEnd());
        }

        loopDepth++;
        enterScope();
        if (f.getVarName() != null) {
            declare(new Symbol(f.getVarName(), Symbol.Kind.LOOP_VARIABLE, f), f);
        }
        checkStatements(f.getBody());
        exitScope();
        loopDepth--;
    }

    private void checkRangeBound(Expr bound) {
        TypeKind type = StaticType.of(bound);
        if (type != null && type != TypeKind.INT) {
            error(bound, "range bounds must be int, found " + Operations.typeName(type));
        }
    }

    // ------------------------------------------------------------------
    // Expressions
    // ------------------------------------------------------------------

    private void checkExpr(Expr expr) {
        switch (expr) {
            case IntLit e -> { }
            case RealLit e -> { }
            case StringLit e -> { }
            case BoolLit e -> { }
            case NoneLit e -> { }
            case Ident e -> {
                Symbol symbol = resolve(e);
                if (symbol != null) {
                    symbol.markRead();
                }
            }
            case BinaryExpr e -> {
                checkExpr(e.getLeft());
                checkExpr(e.getRight());
                checkBinaryTypes(e);
            }
            case UnaryExpr e -> {
                checkExpr(e.getOperand());
                TypeKind type = StaticType.of(e.getOperand());
                if (type != null && Operations.unaryType(e.getOp(), type) == null) {
                    error(e, "operator '" + Operations.symbol(e.getOp()) + "' cannot be applied to "
                            + Operations.typeName(type));
                }
            }
            case IsExpr e -> checkExpr(e.getOperand());
            case ArrayLit e -> {
                for (Expr element : e.getElements()) {
                    checkExpr(element);
                }
            }
            case TupleLit e -> checkTuple(e);
            case FuncLit e -> checkFunction(e);
            case CallExpr e -> {
                checkExpr(e.getCallee());
                for (Expr arg : e.getArgs()) {
                    checkExpr(arg);
                }
            }
            case IndexExpr e -> {
                checkExpr(e.getTarget());
                checkExpr(e.getIndex());
                TypeKind type = StaticType.of(e.getIndex());
                if (type != null && type != TypeKind.INT) {
                    error(e.getIndex(), "index must be int, found " + Operations.typeName(type));
                }
            }
            case FieldAccess e -> checkExpr(e.getTarget());
            case TupleIndex e -> {
                checkExpr(e.getTarget());
                if (e.getIndex() < 1) {
                    error(e, "tuple elements are numbered from 1, found ." + e.getIndex());
                }
            }
        }
    }

    private void checkBinaryTypes(BinaryExpr e) {
        TypeKind left = StaticType.of(e.getLeft());
        TypeKind right = StaticType.of(e.getRight());
        if (left != null && right != null && Operations.binaryType(e.getOp(), left, right) == null) {
            error(e, "operator '" + Operations.symbol(e.getOp()) + "' cannot be applied to "
                    + Operations.typeName(left) + " and " + Operations.typeName(right));
        } else if (e.getOp() == BinaryOp.DIV && isZero(e.getRight())) {
            error(e, "division by zero");
        }
    }

    private static boolean isZero(Expr expr) {
        return (expr instanceof IntLit i && i.getValue() == 0)
                || (expr instanceof RealLit r && r.getValue() == 0.0);
    }

    private void checkTuple(TupleLit tuple) {
        Set<String> names = new HashSet<>();
        for (TupleElem element : tuple.getElements()) {
            checkExpr(element.getValue());
            if (element.getName() != null && !names.add(element.getName())) {
                error(element, "tuple element '" + element.getName() + "' is declared twice");
            }
        }
    }

    private void checkFunction(FuncLit function) {
        int savedLoopDepth = loopDepth;
        boolean savedInsideFunction = insideFunction;
        loopDepth = 0;             // 'exit' inside a function cannot leave a loop outside of it
        insideFunction = true;

        enterScope();
        for (String param : function.getParams()) {
            if (!scope.declare(new Symbol(param, Symbol.Kind.PARAMETER, function))) {
                error(function, "parameter '" + param + "' is declared twice");
            }
        }
        checkStatements(function.getBody());
        exitScope();

        loopDepth = savedLoopDepth;
        insideFunction = savedInsideFunction;
    }

    // ------------------------------------------------------------------

    private void error(Node node, String text) {
        messages.add(Message.error(node, text));
    }

    private void warning(Node node, String text) {
        messages.add(Message.warning(node, text));
    }
}
