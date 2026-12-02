package AST;

import java.util.List;

/**
 * An infinite loop: {@code ForLoop} without a header, i.e. {@code loop ... end}.
 */
public final class LoopStmt extends AbstractNode implements Stmt {

    private final List<Stmt> body;

    public LoopStmt(List<Stmt> body, int line, int column) {
        super(line, column);
        this.body = body;
    }

    public List<Stmt> getBody() {
        return body;
    }
}
