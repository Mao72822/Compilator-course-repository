import AST.AstPrinter;
import AST.Program;
import Lexer.Lexer;
import Lexer.Token;
import SemanticAnalyzer.Message;
import SemanticAnalyzer.Optimizer;
import SemanticAnalyzer.SemanticChecker;
import SyntaxAnalyzer.SyntaxAnalyzer;
import SyntaxAnalyzer.SyntaxException;

static final boolean PRINT_TOKENS = false;

void main() throws IOException {
    List<Path> files = new ArrayList<>();
    for (int i = 1; i < 20; i++) {
        files.add(Path.of("tests/" + i));
    }
    try (Stream<Path> semanticTests = Files.list(Path.of("tests/semantic"))) {
        semanticTests.sorted().forEach(files::add);
    }

    for (Path file : files) {
        run(file);
    }
}

/** Lexer -> parser -> semantic checker -> optimizer for one source file. */
void run(Path file) throws IOException {
    IO.println();
    IO.println("==================== " + file + " ====================");
    String source = Files.readString(file);

    Program program;
    try {
        List<Token> tokens = new Lexer(source).tokenize();
        if (PRINT_TOKENS) {
            tokens.forEach(IO::println);
        }
        program = new SyntaxAnalyzer(tokens).parse();
    } catch (SyntaxException e) {
        IO.println("Invalid syntax: " + e.getMessage());
        return;
    } catch (RuntimeException e) {
        IO.println("Lexical error: " + e.getMessage());
        return;
    }

    String tree = AstPrinter.print(program);
    IO.println("AST:");
    IO.print(tree);

    SemanticChecker checker = new SemanticChecker();
    checker.check(program);
    if (!checker.getMessages().isEmpty()) {
        IO.println("Semantic analysis:");
        for (Message message : checker.getMessages()) {
            IO.println("    " + message);
        }
    }
    if (checker.hasErrors()) {
        IO.println("The program has semantic errors and is not optimized.");
        return;
    }

    Program optimized = new Optimizer(checker.getUnusedVariables()).optimize(program);
    String optimizedTree = AstPrinter.print(optimized);
    if (optimizedTree.equals(tree)) {
        IO.println("Optimizer: nothing to change.");
    } else {
        IO.println("Optimized AST:");
        IO.print(optimizedTree);
    }
}
