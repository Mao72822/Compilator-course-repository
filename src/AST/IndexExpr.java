package AST;

/**
 * Index access: {@code target[ index ]}.
 */
public final class IndexExpr extends AbstractNode implements Expr {

    private final Expr target;
    private final Expr index;

    /**
     * Creates an array element access.
     * @param target the array expression
     * @param index the expression for the one-based array index
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public IndexExpr(Expr target, Expr index, int line, int column) {
        super(line, column);
        this.target = target;
        this.index = index;
    }

    /** {@return the array expression} */
    public Expr getTarget() {
        return target;
    }

    /** {@return the expression for the one-based array index} */
    public Expr getIndex() {
        return index;
    }
}
