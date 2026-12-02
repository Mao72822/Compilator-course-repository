package AST;

/**
 * A prefix unary operation: {@code +x}, {@code -x} or {@code not x}.
 */
public final class UnaryExpr extends AbstractNode implements Expr {

    private final UnaryOp op;
    private final Expr operand;

    public UnaryExpr(UnaryOp op, Expr operand, int line, int column) {
        super(line, column);
        this.op = op;
        this.operand = operand;
    }

    public UnaryOp getOp() {
        return op;
    }

    public Expr getOperand() {
        return operand;
    }
}
