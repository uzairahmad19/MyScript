package MyScript;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Updated input to test variables and printing
        String input = "var a = 10; var b = 5; print a + b * 2;";

        Scanner scanner = new Scanner(input);
        List<Token> tokens = scanner.scanTokens();

        Parser parser = new Parser(tokens);
        // CHANGE 1: Call parse() instead of expression()
        List<Stmt> statements = parser.parse();

        // CHANGE 2: Run the interpreter
        if (parser != null) { // Basic check
            Interpreter interpreter = new Interpreter();
            interpreter.interpret(statements);
        }
    }
}