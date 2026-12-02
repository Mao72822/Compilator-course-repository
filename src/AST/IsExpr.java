package AST;

/**
 * A type test: {@code Primary IS TypeIndicator}.
 */
public final class IsExpr extends AbstractNode implements Expr {

    private final Expr operand;
    private final TypeKind type;

    /**
     * Creates a runtime type test.
     * @param operand the expression whose type is tested
     * @param type the type to test against
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public IsExpr(Expr operand, TypeKind type, int line, int column) {
        super(line, column);
        this.operand = operand;
        this.type = type;
    }

    /** {@return the expression whose type is tested} */
    public Expr getOperand() {
        return operand;
    }

    /** {@return the type to test against} */
    public TypeKind getType() {
        return type;
    }
}
