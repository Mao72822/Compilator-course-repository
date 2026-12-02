package AST;

import java.util.List;

/**
 * {@code Print : PRINT Expression { COMMA Expression }}.
 */
public final class PrintStmt extends AbstractNode implements Stmt {

    private final List<Expr> values;

    /**
     * Creates a print statement.
     * @param values the expressions to print in order
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public PrintStmt(List<Expr> values, int line, int column) {
        super(line, column);
        this.values = values;
    }

    /** {@return the expressions to print in order} */
    public List<Expr> getValues() {
        return values;
    }
}
