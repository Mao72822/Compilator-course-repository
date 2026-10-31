package AST;

import java.util.List;

/**
 * Tuple literal: {@code { e1, e2, ... }}.
 */
public final class TupleLit extends AbstractNode implements Expr {

    private final List<TupleElem> elements;

    public TupleLit(List<TupleElem> elements, int line, int column) {
        super(line, column);
        this.elements = elements;
    }

    public List<TupleElem> getElements() {
        return elements;
    }
}
