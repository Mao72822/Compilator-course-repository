package AST;

/**
 * Assignment statement: {@code Reference := Expression}.
 * The target must not end with a call (checked elsewhere).
 */
public final class Assign extends AbstractNode implements Stmt {

    private final Expr target;
    private final Expr value;

    /**
     * Creates an assignment statement.
     * @param target the reference to update
     * @param value the expression whose value is assigned
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public Assign(Expr target, Expr value, int line, int column) {
        super(line, column);
        this.target = target;
        this.value = value;
    }

    /** {@return the reference to update} */
    public Expr getTarget() {
        return target;
    }

    /** {@return the expression whose value is assigned} */
    public Expr getValue() {
        return value;
    }
}
