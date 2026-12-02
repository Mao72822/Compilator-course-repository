package AST;

/**
 * A real (floating-point) literal.
 */
public final class RealLit extends AbstractNode implements Expr {

    private final double value;

    public RealLit(double value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    public double getValue() {
        return value;
    }
}
