package AST;

/**
 * The {@code none} literal.
 */
public final class NoneLit extends AbstractNode implements Expr {

    /**
     * Creates a {@code none} literal.
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public NoneLit(int line, int column) {
        super(line, column);
    }
}
