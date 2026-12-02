package AST;

/**
 * Abstract base implementation of {@link Node} that stores the source position.
 * <p>
 * Every concrete AST node extends this and calls {@code super(line, column)}
 * with its associated source position.
 */
public abstract class AbstractNode implements Node {

    private final int line;
    private final int column;

    /**
     * Stores the source position for a node.
     * @param line the one-based source line
     * @param column the one-based source column
     */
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
