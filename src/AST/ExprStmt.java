package AST;

/** A function call whose result is discarded. The expression is a {@link CallExpr}. */
public final class ExprStmt extends AbstractNode implements Stmt {

    private final Expr call;

    public ExprStmt(Expr call, int line, int column) {
        super(line, column);
        this.call = call;
    }

    public Expr getCall() {
        return call;
    }
}
