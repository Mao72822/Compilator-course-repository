package AST;

/** Accesses a tuple element using a one-based numeric position. */
public final class TupleIndex extends AbstractNode implements Expr {

    private final Expr target;
    private final int index;

    public TupleIndex(Expr target, int index, int line, int column) {
        super(line, column);
        this.target = target;
        this.index = index;
    }

    public Expr getTarget() {
        return target;
    }

    public int getIndex() {
        return index;
    }
}
