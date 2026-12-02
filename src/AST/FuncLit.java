package AST;

import java.util.List;

/** For {@code func(...) => expr}, the body contains a single {@link ReturnStmt}. */
public final class FuncLit extends AbstractNode implements Expr {

    private final List<String> params;
    private final List<Stmt> body;

    public FuncLit(List<String> params, List<Stmt> body, int line, int column) {
        super(line, column);
        this.params = params;
        this.body = body;
    }

    public List<String> getParams() {
        return params;
    }

    public List<Stmt> getBody() {
        return body;
    }
}
