package AST;

import java.util.List;

/**
 * Both {@code If} and {@code IfShort} are represented by this class.
 * {@code IfStmt(Expr cond, List<Stmt> thenBody, List<Stmt> elseBody)}.
 * {@code elseBody} is {@code null} when there is no {@code else} part.
 */
public final class IfStmt extends AbstractNode implements Stmt {

    private final Expr cond;
    private final List<Stmt> thenBody;
    private final List<Stmt> elseBody;

    /**
     * Creates a conditional statement.
     * @param cond the condition expression
     * @param thenBody the statements for a true condition
     * @param elseBody the statements for a false condition, or {@code null} if omitted
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public IfStmt(Expr cond, List<Stmt> thenBody, List<Stmt> elseBody, int line, int column) {
        super(line, column);
        this.cond = cond;
        this.thenBody = thenBody;
        this.elseBody = elseBody;
    }

    /** {@return the condition expression} */
    public Expr getCond() {
        return cond;
    }

    /** {@return the statements for a true condition} */
    public List<Stmt> getThenBody() {
        return thenBody;
    }

    /** {@return the statements for a false condition, or {@code null} if omitted} */
    public List<Stmt> getElseBody() {
        return elseBody;
    }
}
