package AST;

import java.util.List;

/**
 * Declaration statement: {@code var a, b := 1, c}.
 * {@code Declaration : VAR VariableDef { COMMA VariableDef }}.
 */
public final class VarDecl extends AbstractNode implements Stmt {

    private final List<VarDef> defs;

    public VarDecl(List<VarDef> defs, int line, int column) {
        super(line, column);
        this.defs = defs;
    }

    public List<VarDef> getDefs() {
        return defs;
    }
}
