package Lexer;

import java.util.*;

/** Scans Project D source text, preserving line breaks as tokens and skipping comments. */
public class Lexer {

    private final String input;
    private int position = 0;
    private int line = 1;
    private int column = 1;
    private Token.Type previousType = null;

    private static final Map<String, Token.Type> KEYWORDS = new HashMap<>();

    static {
        KEYWORDS.put("var", Token.Type.VAR);
        KEYWORDS.put("if", Token.Type.IF);
        KEYWORDS.put("then", Token.Type.THEN);
        KEYWORDS.put("else", Token.Type.ELSE);
        KEYWORDS.put("end", Token.Type.END);
        KEYWORDS.put("while", Token.Type.WHILE);
        KEYWORDS.put("for", Token.Type.FOR);
        KEYWORDS.put("in", Token.Type.IN);
        KEYWORDS.put("loop", Token.Type.LOOP);
        KEYWORDS.put("exit", Token.Type.EXIT);
        KEYWORDS.put("return", Token.Type.RETURN);
        KEYWORDS.put("print", Token.Type.PRINT);

        KEYWORDS.put("is", Token.Type.IS);
        KEYWORDS.put("not", Token.Type.NOT);
        KEYWORDS.put("and", Token.Type.AND);
        KEYWORDS.put("or", Token.Type.OR);
        KEYWORDS.put("xor", Token.Type.XOR);

        KEYWORDS.put("true", Token.Type.TRUE);
        KEYWORDS.put("false", Token.Type.FALSE);
        KEYWORDS.put("none", Token.Type.NONE);
        KEYWORDS.put("func", Token.Type.FUNC);
    }

    /**
     * Creates a lexer positioned at the start of the source.
     * @param input the source text to scan
     */
    public Lexer(String input) {
        this.input = input;
    }

    /**
     * Consumes the remaining input from the current scanner position.
     * @return the tokens in source order, followed by {@link Token.Type#EOF}
     * @throws RuntimeException if the input contains an unexpected character or an unterminated string
     */
    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (!isAtEnd()) {
            skipWhitespaceAndComments();

            if (isAtEnd()) {
                break;
            }

            Token token = nextToken();
            previousType = token.getType();
            tokens.add(token);
        }

        tokens.add(new Token(
                Token.Type.EOF,
                "",
                line,
                column
        ));

        return tokens;
    }

    private Token nextToken() {
        char c = currentChar();

        int startLine = line;
        int startColumn = column;

        // Newline is an end-of-statement token
        if (c == '\n') {
            advance();

            return new Token(
                    Token.Type.NEWLINE,
                    "\\n",
                    startLine,
                    startColumn
            );
        }

        // Identifier or keyword
        if (Character.isLetter(c) || c == '_') {
            return identifier(startLine, startColumn);
        }

        // Number
        if (Character.isDigit(c)) {
            return number(startLine, startColumn);
        }

        // String
        if (c == '"' || c == '\'') {
            return string(startLine, startColumn);
        }

        // Two-character operators
        if (match(":=")) {
            return token(
                    Token.Type.ASSIGN,
                    ":=",
                    startLine,
                    startColumn
            );
        }

        if (match("=>")) {
            return token(
                    Token.Type.ARROW,
                    "=>",
                    startLine,
                    startColumn
            );
        }

        if (match("..")) {
            return token(
                    Token.Type.RANGE,
                    "..",
                    startLine,
                    startColumn
            );
        }

        if (match("<=")) {
            return token(
                    Token.Type.LESS_EQUAL,
                    "<=",
                    startLine,
                    startColumn
            );
        }

        if (match(">=")) {
            return token(
                    Token.Type.GREATER_EQUAL,
                    ">=",
                    startLine,
                    startColumn
            );
        }

        if (match("/=")) {
            return token(
                    Token.Type.NOT_EQUAL,
                    "/=",
                    startLine,
                    startColumn
            );
        }

        // One-character tokens
        advance();

        return switch (c) {
            case '+' -> new Token(
                    Token.Type.PLUS,
                    "+",
                    startLine,
                    startColumn
            );

            case '-' -> new Token(
                    Token.Type.MINUS,
                    "-",
                    startLine,
                    startColumn
            );

            case '*' -> new Token(
                    Token.Type.MULTIPLY,
                    "*",
                    startLine,
                    startColumn
            );

            case '/' -> new Token(
                    Token.Type.DIVIDE,
                    "/",
                    startLine,
                    startColumn
            );

            case '=' -> new Token(
                    Token.Type.EQUAL,
                    "=",
                    startLine,
                    startColumn
            );

            case '<' -> new Token(
                    Token.Type.LESS,
                    "<",
                    startLine,
                    startColumn
            );

            case '>' -> new Token(
                    Token.Type.GREATER,
                    ">",
                    startLine,
                    startColumn
            );

            case '(' -> new Token(
                    Token.Type.LPAREN,
                    "(",
                    startLine,
                    startColumn
            );

            case ')' -> new Token(
                    Token.Type.RPAREN,
                    ")",
                    startLine,
                    startColumn
            );

            case '[' -> new Token(
                    Token.Type.LBRACKET,
                    "[",
                    startLine,
                    startColumn
            );

            case ']' -> new Token(
                    Token.Type.RBRACKET,
                    "]",
                    startLine,
                    startColumn
            );

            case '{' -> new Token(
                    Token.Type.LBRACE,
                    "{",
                    startLine,
                    startColumn
            );

            case '}' -> new Token(
                    Token.Type.RBRACE,
                    "}",
                    startLine,
                    startColumn
            );

            case ',' -> new Token(
                    Token.Type.COMMA,
                    ",",
                    startLine,
                    startColumn
            );

            case '.' -> new Token(
                    Token.Type.DOT,
                    ".",
                    startLine,
                    startColumn
            );

            case ';' -> new Token(
                    Token.Type.SEMICOLON,
                    ";",
                    startLine,
                    startColumn
            );

            default -> throw error(
                    "Unexpected character: '" + c + "'"
            );
        };
    }

    private Token identifier(int startLine, int startColumn) {
        int start = position;

        while (!isAtEnd()
                && (Character.isLetterOrDigit(currentChar())
                || currentChar() == '_')) {
            advance();
        }

        String value = input.substring(start, position);

        Token.Type type = KEYWORDS.get(value);

        if (type == null) {
            type = Token.Type.IDENTIFIER;
        }

        return new Token(
                type,
                value,
                startLine,
                startColumn
        );
    }

    private Token number(int startLine, int startColumn) {
        int start = position;

        while (!isAtEnd() && Character.isDigit(currentChar())) {
            advance();
        }

        // Real number
        if (previousType != Token.Type.DOT
                && !isAtEnd()
                && currentChar() == '.'
                && position + 1 < input.length()
                && Character.isDigit(input.charAt(position + 1))) {

            advance();

            while (!isAtEnd() && Character.isDigit(currentChar())) {
                advance();
            }

            String value = input.substring(start, position);

            return new Token(
                    Token.Type.REAL,
                    value,
                    startLine,
                    startColumn
            );
        }

        String value = input.substring(start, position);

        return new Token(
                Token.Type.INTEGER,
                value,
                startLine,
                startColumn
        );
    }

    private Token string(int startLine, int startColumn) {
        char quote = currentChar();

        advance();

        StringBuilder value = new StringBuilder();

        while (!isAtEnd() && currentChar() != quote) {
            value.append(currentChar());
            advance();
        }

        if (isAtEnd()) {
            throw error("Unterminated string");
        }

        advance();

        return new Token(
                Token.Type.STRING,
                value.toString(),
                startLine,
                startColumn
        );
    }

    private void skipWhitespaceAndComments() {
        boolean changed;

        do {
            changed = false;

            // Spaces, tabs and carriage returns.
            while (!isAtEnd()) {
                char c = currentChar();

                if (c == ' ' || c == '\t' || c == '\r') {
                    advance();
                    changed = true;
                } else {
                    break;
                }
            }

            // Single-line comments
            if (!isAtEnd()
                    && currentChar() == '/'
                    && peek() == '/') {

                while (!isAtEnd() && currentChar() != '\n') {
                    advance();
                }

                changed = true;
            }

        } while (changed);
    }

    private boolean match(String expected) {
        if (position + expected.length() > input.length()) {
            return false;
        }

        if (!input.startsWith(expected, position)) {
            return false;
        }

        for (int i = 0; i < expected.length(); i++) {
            advance();
        }

        return true;
    }

    private Token token(
            Token.Type type,
            String value,
            int line,
            int column
    ) {
        return new Token(
                type,
                value,
                line,
                column
        );
    }

    private char currentChar() {
        return input.charAt(position);
    }

    private char peek() {
        if (position + 1 >= input.length()) {
            return '\0';
        }

        return input.charAt(position + 1);
    }

    private void advance() {
        if (currentChar() == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }

        position++;
    }

    private boolean isAtEnd() {
        return position >= input.length();
    }

    private RuntimeException error(String message) {
        return new RuntimeException(
                message + " at " + line + ":" + column
        );
    }
}