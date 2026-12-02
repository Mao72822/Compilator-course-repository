package AST;

/** A tuple element whose name is {@code null} for a positional element without a name. */
public final class TupleElem extends AbstractNode {

    private final String name;
    private final Expr value;

    public TupleElem(String name, Expr value, int line, int column) {
        super(line, column);
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public Expr getValue() {
        return value;
    }
}
