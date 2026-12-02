package AST;

/**
 * A string literal. The lexer strips the surrounding quotation marks.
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
