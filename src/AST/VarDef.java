package AST;

/**
 * One variable in a declaration.
 * {@code VariableDef : IDENTIFIER [ ASSIGN Expression ]}.
 * {@code init} is {@code null} when no initializer was given.
 */
public final class VarDef extends AbstractNode {

    private final String name;
    private final Expr init;

    public VarDef(String name, Expr init, int line, int column) {
        super(line, column);
        this.name = name;
        this.init = init;
    }

    public String getName() {
        return name;
    }

    public Expr getInit() {
        return init;
    }
}
