import AST.*;
import Lexer.Lexer;
import Lexer.Token;
import SyntaxAnalyzer.SyntaxAnalyzer;
import SyntaxAnalyzer.SyntaxException;

void main() throws IOException {

    //String source = Files.readString(Path.of("tests/20 (extra)"));
    for (int i = 1; i < 20; i++) {
        String source = Files.readString(Path.of("tests/" + i));

        Lexer lexer = new Lexer(source);

        List<Token> tokens = lexer.tokenize();

        for (Token token : tokens) {
            IO.println(token);
        }

        try {
            SyntaxAnalyzer analyzer = new SyntaxAnalyzer(tokens);
            Program program = analyzer.parse();

            IO.println();
            IO.println("Parsed successfully:");
            print(program, 0);
        } catch (SyntaxException e) {
            IO.println();
            IO.println("Invalid syntax: " + e.getMessage());
        }
    }
}

private static void print(Object node, int depth) {
    String indent = "    ".repeat(depth);
    IO.println(indent + describe(node));
    if (node instanceof Program p) {
        p.getStatements().forEach(s -> print(s, depth + 1));
    } else if (node instanceof VarDecl v) {
        v.getDefs().forEach(d -> print(d, depth + 1));
    } else if (node instanceof VarDef d) {
        if (d.getInit() != null) print(d.getInit(), depth + 1);
    } else if (node instanceof Assign a) {
        print(a.getTarget(), depth + 1);
        print(a.getValue(), depth + 1);
    } else if (node instanceof IfStmt i) {
        print(i.getCond(), depth + 1);
        i.getThenBody().forEach(s -> print(s, depth + 1));
        if (i.getElseBody() != null) {
            IO.println(indent + "    [else]");
            i.getElseBody().forEach(s -> print(s, depth + 1));
        }
    } else if (node instanceof WhileStmt w) {
        print(w.getCond(), depth + 1);
        w.getBody().forEach(s -> print(s, depth + 1));
    } else if (node instanceof LoopStmt l) {
        l.getBody().forEach(s -> print(s, depth + 1));
    } else if (node instanceof ForStmt f) {
        print(f.getStart(), depth + 1);
        if (f.getEnd() != null) print(f.getEnd(), depth + 1);
        f.getBody().forEach(s -> print(s, depth + 1));
    } else if (node instanceof PrintStmt p) {
        p.getValues().forEach(x -> print(x, depth + 1));
    } else if (node instanceof ExprStmt es) {
        print(es.getCall(), depth + 1);
    } else if (node instanceof ReturnStmt r) {
        if (r.getValue() != null) print(r.getValue(), depth + 1);
    } else if (node instanceof BinaryExpr b) {
        print(b.getLeft(), depth + 1);
        print(b.getRight(), depth + 1);
    } else if (node instanceof UnaryExpr u) {
        print(u.getOperand(), depth + 1);
    } else if (node instanceof IsExpr is) {
        print(is.getOperand(), depth + 1);
    } else if (node instanceof IndexExpr ix) {
        print(ix.getTarget(), depth + 1);
        print(ix.getIndex(), depth + 1);
    } else if (node instanceof CallExpr c) {
        print(c.getCallee(), depth + 1);
        c.getArgs().forEach(x -> print(x, depth + 1));
    } else if (node instanceof FieldAccess fa) {
        print(fa.getTarget(), depth + 1);
    } else if (node instanceof TupleIndex ti) {
        print(ti.getTarget(), depth + 1);
    } else if (node instanceof ArrayLit al) {
        al.getElements().forEach(x -> print(x, depth + 1));
    } else if (node instanceof TupleLit tl) {
        tl.getElements().forEach(x -> print(x, depth + 1));
    } else if (node instanceof TupleElem te) {
        print(te.getValue(), depth + 1);
    } else if (node instanceof FuncLit fl) {
        fl.getBody().forEach(s -> print(s, depth + 1));
    }
}

private static String describe(Object node) {
    if (node instanceof Ident i) return "Ident " + i.getName();
    if (node instanceof IntLit l) return "Int " + l.getValue();
    if (node instanceof RealLit l) return "Real " + l.getValue();
    if (node instanceof StringLit l) return "String \"" + l.getValue() + "\"";
    if (node instanceof BoolLit l) return "Bool " + l.getValue();
    if (node instanceof NoneLit) return "None";
    if (node instanceof FuncLit f) return "Func " + f.getParams();
    if (node instanceof TupleElem e) return "Elem " + (e.getName() != null ? e.getName() : "");
    return node.getClass().getSimpleName();
}