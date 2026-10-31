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

    public BinaryExpr(BinaryOp op, Expr left, Expr right, int line, int column) {
        super(line, column);
        this.op = op;
        this.left = left;
        this.right = right;
    }

    public BinaryOp getOp() {
        return op;
    }

    public Expr getLeft() {
        return left;
    }

    public Expr getRight() {
        return right;
    }
}
