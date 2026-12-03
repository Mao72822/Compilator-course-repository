import AST.AstPrinter;
import AST.Program;
import Interpreter.Interpreter;
import Interpreter.RuntimeError;
import Lexer.Lexer;
import Lexer.Token;
import SemanticAnalyzer.Message;
import SemanticAnalyzer.Optimizer;
import SemanticAnalyzer.SemanticChecker;
import SyntaxAnalyzer.SyntaxAnalyzer;
import SyntaxAnalyzer.SyntaxException;

static final boolean PRINT_TOKENS = false;
static final boolean PRINT_AST = true;

// Comment or uncomment individual lines to select tests. Arguments override this list.
// An empty selection runs the full suite.
static final String[] TESTS = {
        //"tests/13",
        //"tests/interpreter/03_functions",
        "tests/3",
        "tests/semantic/11_dead_code",
        "tests/interpreter/12_error_recursion",
};

void main(String[] args) throws IOException {
    List<String> chosen = args.length > 0 ? List.of(args) : List.of(TESTS);
    List<Path> files = new ArrayList<>();
    if (!chosen.isEmpty()) {
        for (String test : chosen) {
            files.add(Path.of(test));
        }
    } else {
        for (int i = 1; i < 20; i++) {
            files.add(Path.of("tests/" + i));
        }
        try (Stream<Path> semanticTests = Files.list(Path.of("tests/semantic"))) {
            semanticTests.sorted().forEach(files::add);
        }
        try (Stream<Path> interpreterTests = Files.list(Path.of("tests/interpreter"))) {
            interpreterTests.sorted().forEach(files::add);
        }
    }

    for (Path file : files) {
        run(file);
    }
}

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
    if (PRINT_AST) {
        IO.println("AST:");
        IO.print(tree);
    }

    SemanticChecker checker = new SemanticChecker();
    checker.check(program);
    if (!checker.getMessages().isEmpty()) {
        IO.println("Semantic analysis:");
        for (Message message : checker.getMessages()) {
            IO.println("    " + message);
        }
    }
    if (checker.hasErrors()) {
        IO.println("The program has semantic errors and is not run.");
        return;
    }

    Program optimized = new Optimizer(checker.getUnusedVariables()).optimize(program);
    if (PRINT_AST) {
        String optimizedTree = AstPrinter.print(optimized);
        if (optimizedTree.equals(tree)) {
            IO.println("Optimizer: nothing to change.");
        } else {
            IO.println("Optimized AST:");
            IO.print(optimizedTree);
        }
    }

    IO.println("Output:");
    try {
        new Interpreter().run(optimized);
    } catch (RuntimeError e) {
        IO.println(e.getMessage());
    }
}
