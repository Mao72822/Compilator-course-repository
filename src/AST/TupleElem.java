package AST;

/**
 * A single tuple element. {@code name} is {@code null} for unnamed elements
 * (plain expression).
 */
public final class TupleElem extends AbstractNode {

    private final String name;
    private final Expr value;

    /**
     * Creates an element of a tuple literal.
     * @param name the tuple element name, or {@code null} for an unnamed element
     * @param value the element expression
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public TupleElem(String name, Expr value, int line, int column) {
        super(line, column);
        this.name = name;
        this.value = value;
    }

    /** {@return the tuple element name, or {@code null} for an unnamed element} */
    public String getName() {
        return name;
    }

    /** {@return the element expression} */
    public Expr getValue() {
        return value;
    }
}
