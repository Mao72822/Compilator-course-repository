package AST;

/** An AST node with a one-based source line and column. */
public interface Node {

    int getLine();

    int getColumn();
}
