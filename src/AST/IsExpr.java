package AST;

/**
 * A type test: {@code Primary IS TypeIndicator}.
 */
public final class IsExpr extends AbstractNode implements Expr {

    private final Expr operand;
    private final TypeKind type;

    public IsExpr(Expr operand, TypeKind type, int line, int column) {
        super(line, column);
        this.operand = operand;
        this.type = type;
    }

    public Expr getOperand() {
        return operand;
    }

    public TypeKind getType() {
        return type;
    }
}
