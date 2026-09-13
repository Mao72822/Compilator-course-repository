import java.util.List;

public class Main {
    public static void main(String[] args) {

        String source = """
                var x := 10;
                var y := 20.5;

                if x < y then
                    print "x is smaller"
                else
                    print "x is greater"
                end
                """;

        Lexer lexer = new Lexer(source);

        List<Token> tokens = lexer.tokenize();

        for (Token token : tokens) {
            System.out.println(token);
        }
    }
}