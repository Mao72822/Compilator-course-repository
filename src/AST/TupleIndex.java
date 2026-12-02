package AST;

/**
 * Tuple access by numeric index: {@code target . 2}.
 */
public final class TupleIndex extends AbstractNode implements Expr {

    private final Expr target;
    private final int index;

    /**
     * Creates a positional tuple element access.
     * @param target the tuple expression
     * @param index the one-based tuple position
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public TupleIndex(Expr target, int index, int line, int column) {
        super(line, column);
        this.target = target;
        this.index = index;
    }

    /** {@return the tuple expression} */
    public Expr getTarget() {
        return target;
    }

    /** {@return the one-based tuple position} */
    public int getIndex() {
        return index;
    }
}
