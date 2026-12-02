package Lexer;

/** A lexical token with a kind, text value, and one-based source position. */
public class Token {

    /** Kinds of lexical tokens recognized by {@link Lexer}. */
    public enum Type {
        // Keywords
        VAR,
        IF,
        THEN,
        ELSE,
        END,
        WHILE,
        FOR,
        IN,
        LOOP,
        EXIT,
        RETURN,
        PRINT,

        IS,
        NOT,
        AND,
        OR,
        XOR,

        TRUE,
        FALSE,
        NONE,
        FUNC,

        // Literals
        INTEGER,
        REAL,
        STRING,
        IDENTIFIER,

        // Operators
        PLUS,           // +
        MINUS,          // -
        MULTIPLY,       // *
        DIVIDE,         // /
        ASSIGN,         // :=
        EQUAL,          // =
        NOT_EQUAL,      // /=
        LESS,           // <
        LESS_EQUAL,     // <=
        GREATER,        // >
        GREATER_EQUAL,  // >=
        ARROW,          // =>
        RANGE,          // ..

        // Delimiters
        LPAREN,         // (
        RPAREN,         // )
        LBRACKET,       // [
        RBRACKET,       // ]
        LBRACE,         // {
        RBRACE,         // }
        COMMA,          // ,
        DOT,            // .
        SEMICOLON,      // ;
        NEWLINE,        // \n

        EOF
    }

    private final Type type;
    private final String value;
    private final int line;
    private final int column;

    public Token(Type type, String value, int line, int column) {
        this.type = type;
        this.value = value;
        this.line = line;
        this.column = column;
    }

    public Type getType() {
        return type;
    }

    /** {@return the token text, with delimiters removed for strings} */
    public String getValue() {
        return value;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public String toString() {
        return type + "('" + value + "') at "
                + line + ":" + column;
    }
}