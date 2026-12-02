package SyntaxAnalyzer;

import AST.*;
import Lexer.Token;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Recursive-descent parser for the Project D grammar in {@code docs/grammar.md}. */
public class SyntaxAnalyzer {

    private final List<Token> tokens;
    private int pos = 0;

    private static final Set<Token.Type> SEPARATORS = Set.of(
            Token.Type.SEMICOLON, Token.Type.NEWLINE
    );

    private static final Set<Token.Type> STATEMENT_STARTS = Set.of(
            Token.Type.VAR,
            Token.Type.IF,
            Token.Type.WHILE,
            Token.Type.FOR,
            Token.Type.LOOP,
            Token.Type.EXIT,
            Token.Type.RETURN,
            Token.Type.PRINT,
            Token.Type.IDENTIFIER
    );

    /**
     * Creates a parser positioned at the first token.
     * @param tokens the tokens in source order, terminated by {@link Token.Type#EOF}
     */
    public SyntaxAnalyzer(List<Token> tokens) {
        this.tokens = tokens;
    }

    /**
     * Parses a complete Project D program.
     * @return the root of the syntax tree
     * @throws SyntaxException if the tokens do not match the grammar
     */
    public Program parse() {
        List<Stmt> statements = parseBlock(Set.of(Token.Type.EOF));
        expect(Token.Type.EOF, "expected end of file");
        return new Program(statements, peek().getLine(), peek().getColumn());
    }

    // ------------------------------------------------------------------
    // 3.1 Program and blocks
    // ------------------------------------------------------------------

    /* Reads statements until the next token is a block terminator. */
    private List<Stmt> parseBlock(Set<Token.Type> terminators) {
        List<Stmt> stmts = new ArrayList<>();
        skipSeparators();
        while (!terminators.contains(peek().getType())) {
            stmts.add(parseStatement());
            if (terminators.contains(peek().getType())) {
                break;
            }
            expectSeparator();
            skipSeparators();
        }
        return stmts;
    }

    /* Parses a single line of statements separated by semicolons. */
    private List<Stmt> parseLineBody() {
        List<Stmt> stmts = new ArrayList<>();
        stmts.add(parseStatement());
        while (!isLineTerminator(peek().getType())) {
            expectSeparator();
            if (isLineTerminator(peek().getType())) {
                break;
            }
            stmts.add(parseStatement());
        }
        return stmts;
    }

    private void skipSeparators() {
        while (SEPARATORS.contains(peek().getType())) {
            advance();
        }
    }

    private void expectSeparator() {
        if (SEPARATORS.contains(peek().getType())) {
            advance();
            return;
        }
        Token token = peek();
        String message;
        if (token.getType() == Token.Type.EQUAL) {
            message = "statements are separated by ';' or a new line; "
                    + "note: assignment uses ':=' (a single '=' means equality)";
        } else if (token.getType() == Token.Type.IDENTIFIER) {
            message = "statements are separated by ';' or a new line; "
                    + "this one is missing its separator";
        } else {
            message = "expected ';' or a new line between statements";
        }
        throw error(token, message);
    }

    // ------------------------------------------------------------------
    // 3.2 Statements
    // ------------------------------------------------------------------

    private Stmt parseStatement() {
        return switch (peek().getType()) {
            case VAR -> parseDeclaration();
            case IF -> parseIf();
            case WHILE -> parseWhile();
            case FOR -> parseFor();
            case LOOP -> parseLoop();
            case EXIT -> parseExit();
            case RETURN -> parseReturn();
            case PRINT -> parsePrint();
            case IDENTIFIER -> parseIdentifierStmt();
            default -> throw error(peek(),
                    "expected a statement (var, if, while, for, loop, exit, return, print, or a call)");
        };
    }

    private VarDecl parseDeclaration() {
        Token varTok = expect(Token.Type.VAR, "expected 'var'");
        List<VarDef> defs = new ArrayList<>();
        defs.add(parseVarDef());
        while (match(Token.Type.COMMA)) {
            defs.add(parseVarDef());
        }
        return new VarDecl(defs, varTok.getLine(), varTok.getColumn());
    }

    private VarDef parseVarDef() {
        Token nameTok = expect(Token.Type.IDENTIFIER, "expected a variable name after 'var'");
        Expr init = null;
        if (match(Token.Type.ASSIGN)) {
            init = parseExpression();
        }
        return new VarDef(nameTok.getValue(), init,
                nameTok.getLine(), nameTok.getColumn());
    }

    private Stmt parseIf() {
        Token ifTok = expect(Token.Type.IF, "expected 'if'");
        Expr cond = parseExpression();

        if (match(Token.Type.THEN)) {
            return parseFullIf(cond, ifTok);
        }
        if (match(Token.Type.ARROW)) {
            List<Stmt> body = parseLineBody();
            return new IfStmt(cond, body, null, ifTok.getLine(), ifTok.getColumn());
        }
        throw error(peek(), "after the if condition, expected 'then' (full if) or '=>' (short if)");
    }

    private IfStmt parseFullIf(Expr cond, Token ifTok) {
        List<Stmt> thenBody = parseBlock(Set.of(Token.Type.ELSE, Token.Type.END));
        List<Stmt> elseBody = null;
        if (match(Token.Type.ELSE)) {
            elseBody = parseBlock(Set.of(Token.Type.END));
        }
        expect(Token.Type.END, "expected 'end'");
        return new IfStmt(cond, thenBody, elseBody,
                ifTok.getLine(), ifTok.getColumn());
    }

    private WhileStmt parseWhile() {
        Token whileTok = expect(Token.Type.WHILE, "expected 'while'");
        Expr cond = parseExpression();
        List<Stmt> body = parseLoopBody();
        return new WhileStmt(cond, body, whileTok.getLine(), whileTok.getColumn());
    }

    private ForStmt parseFor() {
        Token forTok = expect(Token.Type.FOR, "expected 'for'");
        String varName = null;
        if (check(Token.Type.IDENTIFIER) && checkNext(Token.Type.IN)) {
            varName = advance().getValue();
            advance(); // 'in'
        }
        Expr start = parseExpression();
        Expr end = null;
        if (match(Token.Type.RANGE)) {
            end = parseExpression();
        }
        List<Stmt> body = parseLoopBody();
        return new ForStmt(varName, start, end, body,
                forTok.getLine(), forTok.getColumn());
    }

    private LoopStmt parseLoop() {
        return new LoopStmt(parseLoopBody(), peek().getLine(), peek().getColumn());
    }

    private List<Stmt> parseLoopBody() {
        expect(Token.Type.LOOP, "expected 'loop'");
        List<Stmt> body = parseBlock(Set.of(Token.Type.END));
        expect(Token.Type.END, "expected 'end'");
        return body;
    }

    private ExitStmt parseExit() {
        Token exitTok = expect(Token.Type.EXIT, "expected 'exit'");
        return new ExitStmt(exitTok.getLine(), exitTok.getColumn());
    }

    private ReturnStmt parseReturn() {
        Token returnTok = expect(Token.Type.RETURN, "expected 'return'");
        Expr value = null;
        if (!isLineTerminator(peek().getType())) {
            value = parseExpression();
        }
        return new ReturnStmt(value, returnTok.getLine(), returnTok.getColumn());
    }

    private PrintStmt parsePrint() {
        Token printTok = expect(Token.Type.PRINT, "expected 'print'");
        List<Expr> values = new ArrayList<>();
        values.add(parseExpression());
        while (match(Token.Type.COMMA)) {
            values.add(parseExpression());
        }
        return new PrintStmt(values, printTok.getLine(), printTok.getColumn());
    }

    private Stmt parseIdentifierStmt() {
        Expr reference = parseReference();
        if (match(Token.Type.ASSIGN)) {
            if (reference instanceof CallExpr) {
                throw error(peek(), "cannot assign to the result of a call (e.g. f(1) := 2)");
            }
            Expr value = parseExpression();
            return new Assign(reference, value,
                    reference.getLine(), reference.getColumn());
        }
        // CallStatement : Reference must end with a call
        if (!(reference instanceof CallExpr)) {
            throw error(peek(),
                    "an expression statement must be a function call (e.g. f(x)); "
                            + "a bare name or comparison is not allowed as a statement");
        }
        return new ExprStmt(reference, reference.getLine(), reference.getColumn());
    }

    // ------------------------------------------------------------------
    // 3.3 Expressions
    // ------------------------------------------------------------------

    private Expr parseExpression() {
        Expr expr = parseRelation();
        while (check(Token.Type.OR) || check(Token.Type.AND) || check(Token.Type.XOR)) {
            BinaryOp op = switch (advance().getType()) {
                case OR -> BinaryOp.OR;
                case AND -> BinaryOp.AND;
                default -> BinaryOp.XOR;
            };
            Expr right = parseRelation();
            expr = new BinaryExpr(op, expr, right, expr.getLine(), expr.getColumn());
        }
        return expr;
    }

    private Expr parseRelation() {
        Expr expr = parseFactor();
        if (isComparison(peek().getType())) {
            BinaryOp op = switch (advance().getType()) {
                case LESS -> BinaryOp.LESS;
                case LESS_EQUAL -> BinaryOp.LESS_EQUAL;
                case GREATER -> BinaryOp.GREATER;
                case GREATER_EQUAL -> BinaryOp.GREATER_EQUAL;
                case EQUAL -> BinaryOp.EQUAL;
                default -> BinaryOp.NOT_EQUAL;
            };
            Expr right = parseFactor();
            expr = new BinaryExpr(op, expr, right, expr.getLine(), expr.getColumn());
        }
        return expr;
    }

    private Expr parseFactor() {
        Expr expr = parseTerm();
        while (check(Token.Type.PLUS) || check(Token.Type.MINUS)) {
            BinaryOp op = advance().getType() == Token.Type.PLUS ? BinaryOp.ADD : BinaryOp.SUB;
            Expr right = parseTerm();
            expr = new BinaryExpr(op, expr, right, expr.getLine(), expr.getColumn());
        }
        return expr;
    }

    private Expr parseTerm() {
        Expr expr = parseUnary();
        while (check(Token.Type.MULTIPLY) || check(Token.Type.DIVIDE)) {
            BinaryOp op = advance().getType() == Token.Type.MULTIPLY ? BinaryOp.MUL : BinaryOp.DIV;
            Expr right = parseUnary();
            expr = new BinaryExpr(op, expr, right, expr.getLine(), expr.getColumn());
        }
        return expr;
    }

    private Expr parseUnary() {
        if (check(Token.Type.PLUS) || check(Token.Type.MINUS) || check(Token.Type.NOT)) {
            Token opTok = advance();
            UnaryOp op = switch (opTok.getType()) {
                case PLUS -> UnaryOp.PLUS;
                case MINUS -> UnaryOp.MINUS;
                default -> UnaryOp.NOT;
            };
            Expr operand = parseUnary();
            return new UnaryExpr(op, operand, opTok.getLine(), opTok.getColumn());
        }
        return parseTypeTest();
    }

    private Expr parseTypeTest() {
        Expr expr = parsePrimary();
        if (match(Token.Type.IS)) {
            TypeKind kind = parseTypeIndicator();
            expr = new IsExpr(expr, kind, expr.getLine(), expr.getColumn());
        }
        return expr;
    }

    private Expr parsePrimary() {
        Token.Type type = peek().getType();
        if (isLiteralStart(type)) {
            return parseLiteral();
        }
        if (type == Token.Type.FUNC) {
            return parseFuncLiteral();
        }
        if (type == Token.Type.LPAREN) {
            Token lparen = advance();
            Expr expr = parseExpression();
            expect(Token.Type.RPAREN, "expected ')'");
            return expr;
        }
        if (type == Token.Type.IDENTIFIER) {
            return parseReference();
        }
        throw error(peek(), "expected an expression");
    }

    private TypeKind parseTypeIndicator() {
        if (check(Token.Type.IDENTIFIER)) {
            return switch (advance().getValue()) {
                case "int" -> TypeKind.INT;
                case "real" -> TypeKind.REAL;
                case "bool" -> TypeKind.BOOL;
                case "string" -> TypeKind.STRING;
                default -> throw error(peek(),
                        "expected a type name after 'is': one of int, real, bool, string, none, func, [] or {}");
            };
        }
        if (match(Token.Type.NONE)) return TypeKind.NONE;
        if (match(Token.Type.FUNC)) return TypeKind.FUNC;
        if (match(Token.Type.LBRACKET)) {
            expect(Token.Type.RBRACKET, "expected ']'");
            return TypeKind.ARRAY;
        }
        if (match(Token.Type.LBRACE)) {
            expect(Token.Type.RBRACE, "expected '}'");
            return TypeKind.TUPLE;
        }
        throw error(peek(),
                "expected a type after 'is': one of int, real, bool, string, none, func, [] or {}");
    }

    // ------------------------------------------------------------------
    // 3.4 References
    // ------------------------------------------------------------------

    private Expr parseReference() {
        Token nameTok = expect(Token.Type.IDENTIFIER, "expected identifier");
        Expr expr = new Ident(nameTok.getValue(), nameTok.getLine(), nameTok.getColumn());
        while (true) {
            Token.Type type = peek().getType();
            if (type == Token.Type.LBRACKET) {
                expr = parseIndex(expr);
            } else if (type == Token.Type.LPAREN) {
                expr = parseCall(expr);
            } else if (type == Token.Type.DOT) {
                expr = parseDotAccess(expr);
            } else {
                break;
            }
        }
        return expr;
    }

    private IndexExpr parseIndex(Expr target) {
        Token lbracket = expect(Token.Type.LBRACKET, "expected '['");
        skipNewlines();
        Expr index = parseExpression();
        skipNewlines();
        expect(Token.Type.RBRACKET, "expected ']'");
        return new IndexExpr(target, index, lbracket.getLine(), lbracket.getColumn());
    }

    private CallExpr parseCall(Expr callee) {
        Token lparen = expect(Token.Type.LPAREN, "expected '('");
        skipNewlines();
        List<Expr> args = new ArrayList<>();
        if (!check(Token.Type.RPAREN)) {
            args.add(parseExpression());
            while (match(Token.Type.COMMA)) {
                skipNewlines();
                args.add(parseExpression());
            }
        }
        skipNewlines();
        expect(Token.Type.RPAREN, "expected ')'");
        return new CallExpr(callee, args, lparen.getLine(), lparen.getColumn());
    }

    private Expr parseDotAccess(Expr target) {
        Token dot = advance(); // '.'
        Token next = advance();
        if (next.getType() == Token.Type.IDENTIFIER) {
            return new FieldAccess(target, next.getValue(), dot.getLine(), dot.getColumn());
        }
        if (next.getType() == Token.Type.INTEGER) {
            int index = (int) Long.parseLong(next.getValue());
            return new TupleIndex(target, index, dot.getLine(), dot.getColumn());
        }
        throw error(next, "after '.', expected a field name or a tuple index (a whole number)");
    }

    // ------------------------------------------------------------------
    // 3.5 Literals and functions
    // ------------------------------------------------------------------

    private Expr parseLiteral() {
        Token token = peek();
        return switch (token.getType()) {
            case INTEGER -> {
                long value = Long.parseLong(token.getValue());
                advance();
                yield new IntLit(value, token.getLine(), token.getColumn());
            }
            case REAL -> {
                double value = Double.parseDouble(token.getValue());
                advance();
                yield new RealLit(value, token.getLine(), token.getColumn());
            }
            case STRING -> {
                advance();
                yield new StringLit(token.getValue(), token.getLine(), token.getColumn());
            }
            case TRUE -> {
                advance();
                yield new BoolLit(true, token.getLine(), token.getColumn());
            }
            case FALSE -> {
                advance();
                yield new BoolLit(false, token.getLine(), token.getColumn());
            }
            case NONE -> {
                advance();
                yield new NoneLit(token.getLine(), token.getColumn());
            }
            case LBRACKET -> parseArray();
            case LBRACE -> parseTuple();
            default -> throw error(token, "expected a literal");
        };
    }

    private ArrayLit parseArray() {
        Token lbracket = expect(Token.Type.LBRACKET, "expected '['");
        skipNewlines();
        List<Expr> elements = new ArrayList<>();
        if (!check(Token.Type.RBRACKET)) {
            elements.add(parseExpression());
            while (match(Token.Type.COMMA)) {
                skipNewlines();
                elements.add(parseExpression());
            }
        }
        skipNewlines();
        expect(Token.Type.RBRACKET, "expected ']'");
        return new ArrayLit(elements, lbracket.getLine(), lbracket.getColumn());
    }

    private TupleLit parseTuple() {
        Token lbrace = expect(Token.Type.LBRACE, "expected '{'");
        skipNewlines();
        List<TupleElem> elements = new ArrayList<>();
        if (!check(Token.Type.RBRACE)) {
            elements.add(parseTupleElement());
            while (match(Token.Type.COMMA)) {
                skipNewlines();
                elements.add(parseTupleElement());
            }
        }
        skipNewlines();
        expect(Token.Type.RBRACE, "expected '}'");
        return new TupleLit(elements, lbrace.getLine(), lbrace.getColumn());
    }

    private TupleElem parseTupleElement() {
        if (check(Token.Type.IDENTIFIER) && checkNext(Token.Type.ASSIGN)) {
            Token nameTok = advance();
            advance(); // ':='
            Expr value = parseExpression();
            return new TupleElem(nameTok.getValue(), value,
                    nameTok.getLine(), nameTok.getColumn());
        }
        Expr value = parseExpression();
        return new TupleElem(null, value, value.getLine(), value.getColumn());
    }

    private FuncLit parseFuncLiteral() {
        Token funcTok = expect(Token.Type.FUNC, "expected 'func'");
        List<String> params = new ArrayList<>();
        if (match(Token.Type.LPAREN)) {
            skipNewlines();
            if (!check(Token.Type.RPAREN)) {
                params.add(expect(Token.Type.IDENTIFIER, "expected parameter name").getValue());
                while (match(Token.Type.COMMA)) {
                    skipNewlines();
                    params.add(expect(Token.Type.IDENTIFIER, "expected parameter name").getValue());
                }
            }
            skipNewlines();
            expect(Token.Type.RPAREN, "expected ')'");
        }
        List<Stmt> body = parseFunBody();
        return new FuncLit(params, body, funcTok.getLine(), funcTok.getColumn());
    }

    private List<Stmt> parseFunBody() {
        if (match(Token.Type.IS)) {
            List<Stmt> body = parseBlock(Set.of(Token.Type.END));
            expect(Token.Type.END, "expected 'end'");
            return body;
        }
        if (match(Token.Type.ARROW)) {
            Expr value = parseExpression();
            return List.of(new ReturnStmt(value, value.getLine(), value.getColumn()));
        }
        throw error(peek(), "after 'func' parameters, expected 'is' to start the body or '=>' for a short body");
    }

    // ------------------------------------------------------------------
    // Token helpers
    // ------------------------------------------------------------------

    private boolean isLiteralStart(Token.Type type) {
        return type == Token.Type.INTEGER
                || type == Token.Type.REAL
                || type == Token.Type.STRING
                || type == Token.Type.TRUE
                || type == Token.Type.FALSE
                || type == Token.Type.NONE
                || type == Token.Type.LBRACKET
                || type == Token.Type.LBRACE;
    }

    private boolean isComparison(Token.Type type) {
        return type == Token.Type.LESS
                || type == Token.Type.LESS_EQUAL
                || type == Token.Type.GREATER
                || type == Token.Type.GREATER_EQUAL
                || type == Token.Type.EQUAL
                || type == Token.Type.NOT_EQUAL;
    }

    private boolean isLineTerminator(Token.Type type) {
        return type == Token.Type.NEWLINE
                || type == Token.Type.END
                || type == Token.Type.ELSE
                || type == Token.Type.EOF;
    }

    /* Skips newline tokens inside brackets. Semicolons remain significant. */
    private void skipNewlines() {
        while (check(Token.Type.NEWLINE)) {
            advance();
        }
    }

    private Token peek() {
        return tokens.get(pos);
    }

    private Token peekNext() {
        if (pos + 1 < tokens.size()) {
            return tokens.get(pos + 1);
        }
        return tokens.get(tokens.size() - 1);
    }

    private Token previous() {
        return tokens.get(Math.max(0, pos - 1));
    }

    private Token advance() {
        if (!check(Token.Type.EOF)) {
            pos++;
        }
        return previous();
    }

    private boolean check(Token.Type type) {
        return peek().getType() == type;
    }

    private boolean checkNext(Token.Type type) {
        return peekNext().getType() == type;
    }

    private boolean match(Token.Type type) {
        if (check(type)) {
            advance();
            return true;
        }
        return false;
    }

    private Token expect(Token.Type type, String message) {
        if (check(type)) {
            return advance();
        }
        throw error(peek(), message);
    }

    private SyntaxException error(Token token, String message) {
        String where = "line " + token.getLine() + " symbol " + token.getColumn()
                + (token.getType() == Token.Type.EOF ? " (end of file)" : "");
        return new SyntaxException(
                "[" + where + "] " + message + ", found " + tokenString(token)
        );
    }

    private String tokenString(Token token) {
        String value = token.getValue();
        if (token.getType() == Token.Type.EOF) {
            return "end of file";
        }
        if (value.isEmpty()) {
            return token.getType().name();
        }
        return "'" + value + "'";
    }
}
