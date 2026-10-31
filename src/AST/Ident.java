package AST;

/**
 * A bare identifier, i.e. the base of a reference before any accessors.
 */
public final class Ident extends AbstractNode implements Expr {

    private final String name;

    public Ident(String name, int line, int column) {
        super(line, column);
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
