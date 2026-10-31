package AST;

/**
 * {@code Exit : EXIT}. Only allowed inside a loop (checked elsewhere).
 */
public final class ExitStmt extends AbstractNode implements Stmt {

    public ExitStmt(int line, int column) {
        super(line, column);
    }
}
