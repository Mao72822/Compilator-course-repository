package AST;

/**
 * Binary operators (grammar.md section 6.2).
 */
public enum BinaryOp {
    /** Logical disjunction. */
    OR,
    /** Logical conjunction. */
    AND,
    /** Logical exclusive or. */
    XOR,
    /** Less than. */
    LESS,
    /** Less than or equal to. */
    LESS_EQUAL,
    /** Greater than. */
    GREATER,
    /** Greater than or equal to. */
    GREATER_EQUAL,
    /** Equality. */
    EQUAL,
    /** Inequality. */
    NOT_EQUAL,
    /** Numeric addition or concatenation. */
    ADD,
    /** Numeric subtraction. */
    SUB,
    /** Numeric multiplication. */
    MUL,
    /** Numeric division. */
    DIV
}
