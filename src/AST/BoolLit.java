package AST;

/**
 * Boolean literal {@code true} / {@code false}.
 */
public final class BoolLit extends AbstractNode implements Expr {

    private final boolean value;

    public BoolLit(boolean value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    public boolean getValue() {
        return value;
    }
}
