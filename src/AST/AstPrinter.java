package AST;

import java.util.List;

/**
 * Turns an AST into an indented text tree, e.g.
 * <pre>
 * Program
 *     VarDecl
 *         VarDef x
 *             BinaryExpr ADD
 *                 Int 1
 *                 Int 2
 * </pre>
 */
public final class AstPrinter {

    private final StringBuilder out = new StringBuilder();

    private AstPrinter() {
    }

    /**
     * Formats a program as an indented tree.
     * @param program the program to render
     * @return the tree as plain text
     */
    public static String print(Program program) {
        AstPrinter printer = new AstPrinter();
        printer.line(0, "Program");
        printer.statements(program.getStatements(), 1);
        return printer.out.toString();
    }

    private void line(int depth, String text) {
        out.append("    ".repeat(depth)).append(text).append('\n');
    }

    private void statements(List<Stmt> statements, int depth) {
        for (Stmt statement : statements) {
            statement(statement, depth);
        }
    }

    private void statement(Stmt stmt, int depth) {
        switch (stmt) {
            case VarDecl d -> {
                line(depth, "VarDecl");
                for (VarDef def : d.getDefs()) {
                    line(depth + 1, "VarDef " + def.getName());
                    if (def.getInit() != null) {
                        expr(def.getInit(), depth + 2);
                    }
                }
            }
            case Assign a -> {
                line(depth, "Assign");
                expr(a.getTarget(), depth + 1);
                expr(a.getValue(), depth + 1);
            }
            case ExprStmt e -> {
                line(depth, "ExprStmt");
                expr(e.getCall(), depth + 1);
            }
            case IfStmt i -> {
                line(depth, "IfStmt");
                expr(i.getCond(), depth + 1);
                line(depth + 1, "[then]");
                statements(i.getThenBody(), depth + 2);
                if (i.getElseBody() != null) {
                    line(depth + 1, "[else]");
                    statements(i.getElseBody(), depth + 2);
                }
            }
            case WhileStmt w -> {
                line(depth, "WhileStmt");
                expr(w.getCond(), depth + 1);
                line(depth + 1, "[body]");
                statements(w.getBody(), depth + 2);
            }
            case LoopStmt l -> {
                line(depth, "LoopStmt");
                statements(l.getBody(), depth + 1);
            }
            case ForStmt f -> {
                String name = f.getVarName() != null ? " " + f.getVarName() : "";
                line(depth, "ForStmt" + name + (f.getEnd() == null ? " (in)" : " (range)"));
                expr(f.getStart(), depth + 1);
                if (f.getEnd() != null) {
                    expr(f.getEnd(), depth + 1);
                }
                line(depth + 1, "[body]");
                statements(f.getBody(), depth + 2);
            }
            case ExitStmt e -> line(depth, "ExitStmt");
            case ReturnStmt r -> {
                line(depth, "ReturnStmt");
                if (r.getValue() != null) {
                    expr(r.getValue(), depth + 1);
                }
            }
            case PrintStmt p -> {
                line(depth, "PrintStmt");
                for (Expr value : p.getValues()) {
                    expr(value, depth + 1);
                }
            }
        }
    }

    private void expr(Expr expr, int depth) {
        switch (expr) {
            case IntLit l -> line(depth, "Int " + l.getValue());
            case RealLit l -> line(depth, "Real " + l.getValue());
            case StringLit l -> line(depth, "String \"" + l.getValue() + "\"");
            case BoolLit l -> line(depth, "Bool " + l.getValue());
            case NoneLit l -> line(depth, "None");
            case Ident i -> line(depth, "Ident " + i.getName());
            case BinaryExpr b -> {
                line(depth, "BinaryExpr " + b.getOp());
                expr(b.getLeft(), depth + 1);
                expr(b.getRight(), depth + 1);
            }
            case UnaryExpr u -> {
                line(depth, "UnaryExpr " + u.getOp());
                expr(u.getOperand(), depth + 1);
            }
            case IsExpr i -> {
                line(depth, "IsExpr " + i.getType());
                expr(i.getOperand(), depth + 1);
            }
            case ArrayLit a -> {
                line(depth, "ArrayLit");
                for (Expr element : a.getElements()) {
                    expr(element, depth + 1);
                }
            }
            case TupleLit t -> {
                line(depth, "TupleLit");
                for (TupleElem element : t.getElements()) {
                    line(depth + 1, "Elem" + (element.getName() != null ? " " + element.getName() : ""));
                    expr(element.getValue(), depth + 2);
                }
            }
            case FuncLit f -> {
                line(depth, "Func " + f.getParams());
                statements(f.getBody(), depth + 1);
            }
            case CallExpr c -> {
                line(depth, "CallExpr");
                expr(c.getCallee(), depth + 1);
                for (Expr arg : c.getArgs()) {
                    expr(arg, depth + 1);
                }
            }
            case IndexExpr i -> {
                line(depth, "IndexExpr");
                expr(i.getTarget(), depth + 1);
                expr(i.getIndex(), depth + 1);
            }
            case FieldAccess f -> {
                line(depth, "FieldAccess ." + f.getName());
                expr(f.getTarget(), depth + 1);
            }
            case TupleIndex t -> {
                line(depth, "TupleIndex ." + t.getIndex());
                expr(t.getTarget(), depth + 1);
            }
        }
    }
}
