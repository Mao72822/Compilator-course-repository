package AST;

import java.util.List;

/**
 * {@code WhileLoop : WHILE Expression LoopBody}.
 */
public final class WhileStmt extends AbstractNode implements Stmt {

    private final Expr cond;
    private final List<Stmt> body;

    /**
     * Creates a loop that evaluates its condition before each iteration.
     * @param cond the loop condition
     * @param body the loop body statements
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public WhileStmt(Expr cond, List<Stmt> body, int line, int column) {
        super(line, column);
        this.cond = cond;
        this.body = body;
    }

    /** {@return the loop condition} */
    public Expr getCond() {
        return cond;
    }

    /** {@return the loop body statements} */
    public List<Stmt> getBody() {
        return body;
    }
}
