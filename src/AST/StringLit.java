package AST;

/**
 * A string literal. The lexer strips the surrounding quotation marks.
 */
public final class StringLit extends AbstractNode implements Expr {

    private final String value;

    /**
     * Creates a string literal.
     * @param value the string contents with delimiters removed
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public StringLit(String value, int line, int column) {
        super(line, column);
        this.value = value;
    }

    /** {@return the string contents with delimiters removed} */
    public String getValue() {
        return value;
    }
}
