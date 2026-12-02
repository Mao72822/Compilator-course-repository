package AST;

import java.util.List;

/**
 * Array literal: {@code [ e1, e2, ... ]}.
 */
public final class ArrayLit extends AbstractNode implements Expr {

    private final List<Expr> elements;

    public ArrayLit(List<Expr> elements, int line, int column) {
        super(line, column);
        this.elements = elements;
    }

    public List<Expr> getElements() {
        return elements;
    }
}
