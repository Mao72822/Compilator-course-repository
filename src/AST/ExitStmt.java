package AST;

/**
 * {@code Exit : EXIT}. Only allowed inside a loop (checked elsewhere).
 */
public final class ExitStmt extends AbstractNode implements Stmt {

    /**
     * Creates a statement that exits the enclosing loop.
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public ExitStmt(int line, int column) {
        super(line, column);
    }
}
