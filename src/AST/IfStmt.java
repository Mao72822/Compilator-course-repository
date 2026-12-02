package AST;

import java.util.List;

/** Represents both conditional forms. The else body is {@code null} when omitted. */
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
