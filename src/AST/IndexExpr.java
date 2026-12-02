package AST;

/** Accesses an array using a one-based index expression. */
public final class IndexExpr extends AbstractNode implements Expr {

    private final Expr target;
    private final Expr index;

    public IndexExpr(Expr target, Expr index, int line, int column) {
        super(line, column);
        this.target = target;
        this.index = index;
    }

    public Expr getTarget() {
        return target;
    }

    public Expr getIndex() {
        return index;
    }
}
