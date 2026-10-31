package AST;

import java.util.List;

/**
 * {@code WhileLoop : WHILE Expression LoopBody}.
 */
public final class WhileStmt extends AbstractNode implements Stmt {

    private final Expr cond;
    private final List<Stmt> body;

    public WhileStmt(Expr cond, List<Stmt> body, int line, int column) {
        super(line, column);
        this.cond = cond;
        this.body = body;
    }

    public Expr getCond() {
        return cond;
    }

    public List<Stmt> getBody() {
        return body;
    }
}
