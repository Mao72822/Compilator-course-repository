package AST;

/** Exits the innermost loop. Valid only inside a loop. */
public final class ExitStmt extends AbstractNode implements Stmt {

    public ExitStmt(int line, int column) {
        super(line, column);
    }
}
