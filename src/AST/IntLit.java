package AST;

/**
 * An integer literal.
 */
public final class IntLit extends AbstractNode implements Expr {

    private final long value;

    /**
     * Creates an integer literal.
     * @param value the integer value
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public IntLit(long value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    /** {@return the integer value} */
    public long getValue() {
        return value;
    }
}
