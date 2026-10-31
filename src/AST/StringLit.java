package AST;

/**
 * A string literal. The quoted quotes are stripped by the lexer.
 */
public final class StringLit extends AbstractNode implements Expr {

    private final String value;

    public StringLit(String value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
