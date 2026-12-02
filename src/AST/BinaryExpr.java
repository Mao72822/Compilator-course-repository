package AST;

/**
 * Binary operation. The parser collapses the precedence levels
 * {@code Expression}, {@code Relation}, {@code Factor} and {@code Term}
 * into this single node.
 */
public final class BinaryExpr extends AbstractNode implements Expr {

    private final BinaryOp op;
    private final Expr left;
    private final Expr right;

    /**
     * Creates a binary operation.
     * @param op the binary operator
     * @param left the left operand
     * @param right the right operand
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public BinaryExpr(BinaryOp op, Expr left, Expr right, int line, int column) {
        super(line, column);
        this.op = op;
        this.left = left;
        this.right = right;
    }

    /** {@return the binary operator} */
    public BinaryOp getOp() {
        return op;
    }

    /** {@return the left operand} */
    public Expr getLeft() {
        return left;
    }

    /** {@return the right operand} */
    public Expr getRight() {
        return right;
    }
}
