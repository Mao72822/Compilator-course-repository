package AST;

/**
 * One variable in a declaration.
 * {@code VariableDef : IDENTIFIER [ ASSIGN Expression ]}.
 * {@code init} is {@code null} when no initializer was given.
 */
public final class VarDef extends AbstractNode {

    private final String name;
    private final Expr init;

    /**
     * Creates one variable definition.
     * @param name the declared variable name
     * @param init the initializer expression, or {@code null} if omitted
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public VarDef(String name, Expr init, int line, int column) {
        super(line, column);
        this.name = name;
        this.init = init;
    }

    /** {@return the declared variable name} */
    public String getName() {
        return name;
    }

    /** {@return the initializer expression, or {@code null} if omitted} */
    public Expr getInit() {
        return init;
    }
}
