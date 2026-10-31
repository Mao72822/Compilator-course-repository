package AST;

import java.util.List;

/**
 * Function call: {@code callee( args... )}.
 */
public final class CallExpr extends AbstractNode implements Expr {

    private final Expr callee;
    private final List<Expr> args;

    public CallExpr(Expr callee, List<Expr> args, int line, int column) {
        super(line, column);
        this.callee = callee;
        this.args = args;
    }

    public Expr getCallee() {
        return callee;
    }

    public List<Expr> getArgs() {
        return args;
    }
}
