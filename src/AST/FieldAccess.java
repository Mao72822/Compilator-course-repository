package AST;

/**
 * Field access by name: {@code target . name}.
 */
public final class FieldAccess extends AbstractNode implements Expr {

    private final Expr target;
    private final String name;

    public FieldAccess(Expr target, String name, int line, int column) {
        super(line, column);
        this.target = target;
        this.name = name;
    }

    public Expr getTarget() {
        return target;
    }

    public String getName() {
        return name;
    }
}
