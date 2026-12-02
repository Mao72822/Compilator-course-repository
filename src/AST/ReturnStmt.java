package AST;

/** A function return whose value expression is {@code null} for a bare {@code return}. */
public final class ReturnStmt extends AbstractNode implements Stmt {

    private final Expr value;

    public ReturnStmt(Expr value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    public Expr getValue() {
        return value;
    }
}
