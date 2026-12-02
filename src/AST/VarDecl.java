package AST;

import java.util.List;

/**
 * Declaration statement: {@code var a, b := 1, c}.
 * {@code Declaration : VAR VariableDef { COMMA VariableDef }}.
 */
public final class VarDecl extends AbstractNode implements Stmt {

    private final List<VarDef> defs;

    /**
     * Creates a variable declaration statement.
     * @param defs the variable definitions in declaration order
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public VarDecl(List<VarDef> defs, int line, int column) {
        super(line, column);
        this.defs = defs;
    }

    /** {@return the variable definitions in declaration order} */
    public List<VarDef> getDefs() {
        return defs;
    }
}
