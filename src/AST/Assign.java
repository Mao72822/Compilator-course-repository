package AST;

/** An assignment whose target must be a writable reference. */
public final class Assign extends AbstractNode implements Stmt {

    private final Expr target;
    private final Expr value;

    public Assign(Expr target, Expr value, int line, int column) {
        super(line, column);
        this.target = target;
        this.value = value;
    }

    public Expr getTarget() {
        return target;
    }

    public Expr getValue() {
        return value;
    }
}
