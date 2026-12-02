package AST;

/** The types available in Project D and accepted by the {@code is} operator. */
public enum TypeKind {
    /** Integer values. */
    INT,
    /** Floating-point values. */
    REAL,
    /** Boolean values. */
    BOOL,
    /** String values. */
    STRING,
    /** The absence of a value. */
    NONE,
    /** Array values. */
    ARRAY,
    /** Tuple values. */
    TUPLE,
    /** Function values. */
    FUNC
}
