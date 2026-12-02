package AST;

/** One variable in a declaration. Its initializer is {@code null} when omitted. */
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
