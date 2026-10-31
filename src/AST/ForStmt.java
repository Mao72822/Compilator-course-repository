package AST;

import java.util.List;

/**
 * A {@code ForLoop} with a header.
 * {@code ForStmt(String varName, Expr start, Expr end, List<Stmt> body)}.
 * {@code varName} may be {@code null} (no loop variable).
 * {@code end == null} means "iterate over the array/tuple {@code start}",
 * otherwise it is a range {@code start..end}.
 */
public final class ForStmt extends AbstractNode implements Stmt {

    private final String varName;
    private final Expr start;
    private final Expr end;
    private final List<Stmt> body;

    public ForStmt(String varName, Expr start, Expr end, List<Stmt> body, int line, int column) {
        super(line, column);
        this.varName = varName;
        this.start = start;
        this.end = end;
        this.body = body;
    }

    public String getVarName() {
        return varName;
    }

    public Expr getStart() {
        return start;
    }

    public Expr getEnd() {
        return end;
    }

    public List<Stmt> getBody() {
        return body;
    }
}
