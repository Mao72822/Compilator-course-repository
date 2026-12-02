package AST;

import java.util.List;

/**
 * An infinite loop: {@code ForLoop} without a header, i.e. {@code loop ... end}.
 */
public final class LoopStmt extends AbstractNode implements Stmt {

    private final List<Stmt> body;

    /**
     * Creates an unconditional loop.
     * @param body the loop body statements
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public LoopStmt(List<Stmt> body, int line, int column) {
        super(line, column);
        this.body = body;
    }

    /** {@return the loop body statements} */
    public List<Stmt> getBody() {
        return body;
    }
}
