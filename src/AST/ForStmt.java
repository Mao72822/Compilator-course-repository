package AST;

import java.util.List;

/**
 * A loop over an inclusive range or over an array or tuple.
 * When {@code end} is {@code null}, {@code start} is the collection expression.
 * The loop variable may be omitted.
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
