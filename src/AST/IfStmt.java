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

    public IfStmt(Expr cond, List<Stmt> thenBody, List<Stmt> elseBody, int line, int column) {
        super(line, column);
        this.cond = cond;
        this.thenBody = thenBody;
        this.elseBody = elseBody;
    }

    public Expr getCond() {
        return cond;
    }

    public List<Stmt> getThenBody() {
        return thenBody;
    }

    public List<Stmt> getElseBody() {
        return elseBody;
    }
}
