package AST;

/**
 * An integer literal.
 */
public class IntLit extends AbstractNode implements Expr {

    private final long value;

    public IntLit(long value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    public long getValue() {
        return value;
    }
}
