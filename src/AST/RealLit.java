package AST;

/**
 * A real (floating-point) literal.
 */
public final class RealLit extends AbstractNode implements Expr {

    private final double value;

    /**
     * Creates a real literal.
     * @param value the floating-point value
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public RealLit(double value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    /** {@return the floating-point value} */
    public double getValue() {
        return value;
    }
}
