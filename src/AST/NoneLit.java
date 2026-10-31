package AST;

/**
 * The {@code none} literal.
 */
public final class NoneLit extends AbstractNode implements Expr {

    public NoneLit(int line, int column) {
        super(line, column);
    }
}
