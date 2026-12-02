package AST;

/**
 * Common root of all AST nodes.
 * <p>
 * Declares the source position associated with a node
 * required by grammar.md section 6. Concrete nodes obtain these from
 * {@link AbstractNode}, and statements/expressions expose them through this
 * interface so later passes can build precise error messages.
 */
public interface Node {

    /** {@return the one-based source line} */
    int getLine();

    /** {@return the one-based source column} */
    int getColumn();
}
