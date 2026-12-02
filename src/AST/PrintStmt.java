package AST;

import java.util.List;

/**
 * {@code Print : PRINT Expression { COMMA Expression }}.
 */
public final class PrintStmt extends AbstractNode implements Stmt {

    private final List<Expr> values;

    public PrintStmt(List<Expr> values, int line, int column) {
        super(line, column);
        this.values = values;
    }

    public List<Expr> getValues() {
        return values;
    }
}
