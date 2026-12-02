package AST;

import java.util.List;

/**
 * Root of the program: {@code Program : Block EOF}.
 * Holds the top-level statements in execution order.
 */
public final class Program extends AbstractNode {

    private final List<Stmt> statements;

    /**
     * Creates the root of a program.
     * @param statements the top-level statements in execution order
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public Program(List<Stmt> statements, int line, int column) {
        super(line, column);
        this.statements = statements;
    }

    /** {@return the top-level statements in execution order} */
    public List<Stmt> getStatements() {
        return statements;
    }
}
