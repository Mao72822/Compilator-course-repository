package AST;

/**
 * A call used as a statement: {@code f(x)}.
 * {@code CallStatement : Reference} where the reference ends with a call.
 * The wrapped expression is always a {@link CallExpr}.
 */
public final class ExprStmt extends AbstractNode implements Stmt {

    private final Expr call;

    /**
     * Creates a call statement.
     * @param call the function call expression
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public ExprStmt(Expr call, int line, int column) {
        super(line, column);
        this.call = call;
    }

    /** {@return the function call expression} */
    public Expr getCall() {
        return call;
    }
}
