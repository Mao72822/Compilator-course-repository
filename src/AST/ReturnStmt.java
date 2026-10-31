package AST;

/**
 * {@code Return : RETURN [ Expression ]}.
 * {@code value} is {@code null} when no expression follows ({@code return}).
 */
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
