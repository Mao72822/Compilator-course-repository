package AST;

/**
 * A bare identifier, i.e. the base of a reference before any accessors.
 */
public final class Ident extends AbstractNode implements Expr {

    private final String name;

    /**
     * Creates an identifier reference.
     * @param name the identifier name
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public Ident(String name, int line, int column) {
        super(line, column);
        this.name = name;
    }

    /** {@return the identifier name} */
    public String getName() {
        return name;
    }
}
