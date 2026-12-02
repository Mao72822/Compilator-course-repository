package AST;

/**
 * Field access by name: {@code target . name}.
 */
public final class FieldAccess extends AbstractNode implements Expr {

    private final Expr target;
    private final String name;

    /**
     * Creates an access to a named tuple element.
     * @param target the tuple expression
     * @param name the tuple element name
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public FieldAccess(Expr target, String name, int line, int column) {
        super(line, column);
        this.target = target;
        this.name = name;
    }

    /** {@return the tuple expression} */
    public Expr getTarget() {
        return target;
    }

    /** {@return the tuple element name} */
    public String getName() {
        return name;
    }
}
