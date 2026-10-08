package AST;

/**
 * The {@code none} literal.
 */
public class NoneLit extends AbstractNode implements Expr {

    public NoneLit(int line, int column) {
        super(line, column);
    }
}
