package AST;

import java.util.List;

/**
 * Root of the program: {@code Program : Block EOF}.
 * Holds the top-level statements in execution order.
 */
public final class Program extends AbstractNode {

    private final List<Stmt> statements;

    public Program(List<Stmt> statements, int line, int column) {
        super(line, column);
        this.statements = statements;
    }

    public List<Stmt> getStatements() {
        return statements;
    }
}
