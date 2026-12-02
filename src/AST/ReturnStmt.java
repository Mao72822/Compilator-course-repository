package AST;

/**
 * {@code Return : RETURN [ Expression ]}.
 * {@code value} is {@code null} when no expression follows ({@code return}).
 */
public final class ReturnStmt extends AbstractNode implements Stmt {

    private final Expr value;

    /**
     * Creates a function return statement.
     * @param value the result expression, or {@code null} for a bare return
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public ReturnStmt(Expr value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    /** {@return the result expression, or {@code null} for a bare return} */
    public Expr getValue() {
        return value;
    }
}
