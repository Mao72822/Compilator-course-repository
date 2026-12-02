package Lexer;

/** A lexical token with a kind, text value, and one-based source position. */
public class Token {

    /** Kinds of lexical tokens recognized by {@link Lexer}. */
    public enum Type {
        // Keywords
        /** The {@code var} keyword. */
        VAR,
        /** The {@code if} keyword. */
        IF,
        /** The {@code then} keyword. */
        THEN,
        /** The {@code else} keyword. */
        ELSE,
        /** The {@code end} keyword. */
        END,
        /** The {@code while} keyword. */
        WHILE,
        /** The {@code for} keyword. */
        FOR,
        /** The {@code in} keyword. */
        IN,
        /** The {@code loop} keyword. */
        LOOP,
        /** The {@code exit} keyword. */
        EXIT,
        /** The {@code return} keyword. */
        RETURN,
        /** The {@code print} keyword. */
        PRINT,

        /** The {@code is} keyword. */
        IS,
        /** The {@code not} keyword. */
        NOT,
        /** The {@code and} keyword. */
        AND,
        /** The {@code or} keyword. */
        OR,
        /** The {@code xor} keyword. */
        XOR,

        /** The {@code true} keyword. */
        TRUE,
        /** The {@code false} keyword. */
        FALSE,
        /** The {@code none} keyword. */
        NONE,
        /** The {@code func} keyword. */
        FUNC,

        // Literals
        /** An integer literal. */
        INTEGER,
        /** A real literal. */
        REAL,
        /** A string literal. */
        STRING,
        /** An identifier. */
        IDENTIFIER,

        // Operators
        /** The {@code +} token. */
        PLUS,           // +
        /** The {@code -} token. */
        MINUS,          // -
        /** The {@code *} token. */
        MULTIPLY,       // *
        /** The {@code /} token. */
        DIVIDE,         // /
        /** The {@code :=} token. */
        ASSIGN,         // :=
        /** The {@code =} token. */
        EQUAL,          // =
        /** The {@code /=} token. */
        NOT_EQUAL,      // /=
        /** The {@code <} token. */
        LESS,           // <
        /** The {@code <=} token. */
        LESS_EQUAL,     // <=
        /** The {@code >} token. */
        GREATER,        // >
        /** The {@code >=} token. */
        GREATER_EQUAL,  // >=
        /** The {@code =>} token. */
        ARROW,          // =>
        /** The {@code ..} token. */
        RANGE,          // ..

        // Delimiters
        /** The {@code (} token. */
        LPAREN,         // (
        /** The {@code )} token. */
        RPAREN,         // )
        /** The {@code [} token. */
        LBRACKET,       // [
        /** The {@code ]} token. */
        RBRACKET,       // ]
        /** The opening brace. */
        LBRACE,         // {
        /** The closing brace. */
        RBRACE,         // }
        /** The {@code ,} token. */
        COMMA,          // ,
        /** The {@code .} token. */
        DOT,            // .
        /** The {@code ;} token. */
        SEMICOLON,      // ;
        /** A line break. */
        NEWLINE,        // \n

        /** Marks the end of the source. */
        EOF
    }

    private final Type type;
    private final String value;
    private final int line;
    private final int column;

    /**
     * Creates a token.
     * @param type the token kind
     * @param value the token text, with delimiters removed for strings
     * @param line the one-based source line
     * @param column the one-based source column
     */
    public Token(Type type, String value, int line, int column) {
        this.type = type;
        this.value = value;
        this.line = line;
        this.column = column;
    }

    /** {@return the token kind} */
    public Type getType() {
        return type;
    }

    /** {@return the token text, with delimiters removed for strings} */
    public String getValue() {
        return value;
    }

    /** {@return the one-based source line} */
    public int getLine() {
        return line;
    }

    /** {@return the one-based source column} */
    public int getColumn() {
        return column;
    }

    /**
     * Formats the kind, token text, and source position.
     * @return the token as diagnostic text
     */
    @Override
    public String toString() {
        return type + "('" + value + "') at "
                + line + ":" + column;
    }
}