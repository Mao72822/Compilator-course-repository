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

    /**
     * Creates a loop over an inclusive range or a collection.
     * @param varName the loop variable name, or {@code null} if omitted
     * @param start the lower range bound or the array or tuple expression
     * @param end the inclusive upper range bound, or {@code null} for collection iteration
     * @param body the loop body statements
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public ForStmt(String varName, Expr start, Expr end, List<Stmt> body, int line, int column) {
        super(line, column);
        this.varName = varName;
        this.start = start;
        this.end = end;
        this.body = body;
    }

    /** {@return the loop variable name, or {@code null} if omitted} */
    public String getVarName() {
        return varName;
    }

    /** {@return the lower range bound or the array or tuple expression} */
    public Expr getStart() {
        return start;
    }

    /** {@return the inclusive upper range bound, or {@code null} for collection iteration} */
    public Expr getEnd() {
        return end;
    }

    /** {@return the loop body statements} */
    public List<Stmt> getBody() {
        return body;
    }
}
