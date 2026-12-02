package AST;

import java.util.List;

/**
 * Function call: {@code callee( args... )}.
 */
public final class CallExpr extends AbstractNode implements Expr {

    private final Expr callee;
    private final List<Expr> args;

    /**
     * Creates a function call.
     * @param callee the expression that produces the function
     * @param args the argument expressions in call order
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public CallExpr(Expr callee, List<Expr> args, int line, int column) {
        super(line, column);
        this.callee = callee;
        this.args = args;
    }

    /** {@return the expression that produces the function} */
    public Expr getCallee() {
        return callee;
    }

    /** {@return the argument expressions in call order} */
    public List<Expr> getArgs() {
        return args;
    }
}
