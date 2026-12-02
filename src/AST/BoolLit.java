package AST;

/**
 * Boolean literal {@code true} / {@code false}.
 */
public final class BoolLit extends AbstractNode implements Expr {

    private final boolean value;

    /**
     * Creates a Boolean literal.
     * @param value the Boolean value
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public BoolLit(boolean value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    /** {@return the Boolean value} */
    public boolean getValue() {
        return value;
    }
}
