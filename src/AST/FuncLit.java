package AST;

import java.util.List;

/**
 * Function literal: {@code func(...) is ... end} or {@code func(...) => expr}.
 * <p>
 * Both forms are normalized into the same node: for the {@code =>} form,
 * {@code body} is a single {@link ReturnStmt}. The interpreter only handles
 * this one representation (grammar.md section 6.4).
 */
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
