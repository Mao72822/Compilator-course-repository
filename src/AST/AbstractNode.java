package AST;

/**
 * Abstract base implementation of {@link Node} that stores the source position.
 * <p>
 * Every concrete AST node extends this and calls {@code super(line, column)}
 * with the position of its first token.
 */
public abstract class AbstractNode implements Node {

    private final int line;
    private final int column;

    protected AbstractNode(int line, int column) {
        this.line = line;
        this.column = column;
    }

    @Override
    public int getLine() {
        return line;
    }

    @Override
    public int getColumn() {
        return column;
    }
}
