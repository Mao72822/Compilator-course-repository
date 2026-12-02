package SemanticAnalyzer;

import AST.Node;

/**
 * Information about one declared name: a variable, a function parameter
 * or a for-loop variable.
 */
public final class Symbol {

    /** Categories of declarations tracked by the semantic checker. */
    public enum Kind {
        VARIABLE,
        PARAMETER,
        LOOP_VARIABLE
    }

    private final String name;
    private final Kind kind;
    private final Node declaration;   // VarDef, FuncLit or ForStmt

    private boolean read = false;     // the value is used somewhere
    private boolean assigned = false; // appears on the left of ':='

    public Symbol(String name, Kind kind, Node declaration) {
        this.name = name;
        this.kind = kind;
        this.declaration = declaration;
    }

    public String getName() {
        return name;
    }

    public Kind getKind() {
        return kind;
    }

    public Node getDeclaration() {
        return declaration;
    }

    public boolean isRead() {
        return read;
    }

    public void markRead() {
        read = true;
    }

    public boolean isAssigned() {
        return assigned;
    }

    public void markAssigned() {
        assigned = true;
    }
}
