package AST;

/**
 * Common root of all AST nodes.
 * <p>
 * Declares the source position ({@code line}/{@code column} of the first token)
 * required by grammar.md section 6. Concrete nodes obtain these from
 * {@link AbstractNode}, and statements/expressions expose them through this
 * interface so later passes can build precise error messages.
 */
public interface Node {

    int getLine();

    int getColumn();
}
