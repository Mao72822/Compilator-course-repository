package SemanticAnalyzer;

import AST.Node;

/**
 * Information about one declared name: a variable, a function parameter
 * or a for-loop variable.
 */
public final class Symbol {

    /** Categories of declarations tracked by the semantic checker. */
    public enum Kind {
        /** A variable declaration. */
        VARIABLE,
        /** A function parameter. */
        PARAMETER,
        /** A variable introduced by a for-loop header. */
        LOOP_VARIABLE
    }

    private final String name;
    private final Kind kind;
    private final Node declaration;   // VarDef, FuncLit or ForStmt

    private boolean read = false;     // the value is used somewhere
    private boolean assigned = false; // appears on the left of ':='

    /**
     * Creates a symbol with no recorded reads or assignments.
     * @param name the declared name
     * @param kind the declaration category
     * @param declaration the AST node that introduces the name
     */
    public Symbol(String name, Kind kind, Node declaration) {
        this.name = name;
        this.kind = kind;
        this.declaration = declaration;
    }

    /** {@return the declared name} */
    public String getName() {
        return name;
    }

    /** {@return the declaration category} */
    public Kind getKind() {
        return kind;
    }

    /** {@return the AST node that introduces the name} */
    public Node getDeclaration() {
        return declaration;
    }

    /** {@return whether the name has been read} */
    public boolean isRead() {
        return read;
    }

    /** Records that the name has been read. */
    public void markRead() {
        read = true;
    }

    /** {@return whether the name has been assigned after declaration} */
    public boolean isAssigned() {
        return assigned;
    }

    /** Records that the name has been assigned after declaration. */
    public void markAssigned() {
        assigned = true;
    }
}
