package AST;

import java.util.List;

/**
 * Array literal: {@code [ e1, e2, ... ]}.
 */
public final class ArrayLit extends AbstractNode implements Expr {

    private final List<Expr> elements;

    /**
     * Creates an array literal.
     * @param elements the element expressions in source order
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public ArrayLit(List<Expr> elements, int line, int column) {
        super(line, column);
        this.elements = elements;
    }

    /** {@return the element expressions in source order} */
    public List<Expr> getElements() {
        return elements;
    }
}
