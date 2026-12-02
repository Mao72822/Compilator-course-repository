package AST;

/**
 * A prefix unary operation: {@code +x}, {@code -x} or {@code not x}.
 */
public final class UnaryExpr extends AbstractNode implements Expr {

    private final UnaryOp op;
    private final Expr operand;

    /**
     * Creates a unary operation.
     * @param op the unary operator
     * @param operand the operand expression
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public UnaryExpr(UnaryOp op, Expr operand, int line, int column) {
        super(line, column);
        this.op = op;
        this.operand = operand;
    }

    /** {@return the unary operator} */
    public UnaryOp getOp() {
        return op;
    }

    /** {@return the operand expression} */
    public Expr getOperand() {
        return operand;
    }
}
