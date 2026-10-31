package AST;

/**
 * Assignment statement: {@code Reference := Expression}.
 * The target must not end with a call (checked elsewhere).
 */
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
