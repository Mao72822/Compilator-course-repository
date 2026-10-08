package AST;

/**
 * Result of a {@code is} type test (grammar.md section 6.2).
 */
public enum TypeKind {
    INT,
    REAL,
    BOOL,
    STRING,
    NONE,
    ARRAY,
    TUPLE,
    FUNC
}
