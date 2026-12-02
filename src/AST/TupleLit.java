package AST;

import java.util.List;

/**
 * Tuple literal: {@code { e1, e2, ... }}.
 */
public final class TupleLit extends AbstractNode implements Expr {

    private final List<TupleElem> elements;

    /**
     * Creates a tuple literal.
     * @param elements the tuple elements in source order
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public TupleLit(List<TupleElem> elements, int line, int column) {
        super(line, column);
        this.elements = elements;
    }

    /** {@return the tuple elements in source order} */
    public List<TupleElem> getElements() {
        return elements;
    }
}
