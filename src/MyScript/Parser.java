package MyScript;

import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // --- Helper Methods ---
    // Peek at the current token without consuming it
    private Token peek() {
        return tokens.get(current);
    }

    // Return true if the current token is of the given type
    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().type == type;
    }

    // Consume the current token if it matches the type, otherwise return false
    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    // Consume the token and return it
    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().type == TokenType.EOF;
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    // The entry point for parsing an expression
    private Expr expression() {
        return term();
    }

    // Handles + and - (Left Associative)
    // Rule: term -> factor ( ( "-" | "+" ) factor )* ;
    private Expr term() {
        // 1. Parse the left side (higher precedence)
        Expr expr = factor();

        // 2. Look for + or -
        while (match(TokenType.MINUS, TokenType.PLUS)) {
            Token operator = previous(); // Capture the + or - token
            Expr right = factor(); // Parse the right side

            // 3. Build a Binary node
            expr = new Expr.Binary(expr, operator, right);
        }

        return expr;
    }

    // Handles * and /
    // Rule: factor -> primary ( ( "/" | "*" ) primary )* ;
    private Expr factor() {
        Expr expr = primary();

        while (match(TokenType.SLASH, TokenType.STAR)) {
            Token operator = previous();
            Expr right = primary();
            expr = new Expr.Binary(expr, operator, right);
        }

        return expr;
    }

    private Expr primary() {
        if (match(TokenType.NUMBER)) {
            return new Expr.Literal(previous().literal);
        }

        if (match(TokenType.IDENTIFIER)) {
            return new Expr.Variable(previous());
        }

        // Handle Parentheses: ( expression )
        if (match(TokenType.LEFT_PAREN)) {
            Expr expr = expression();
            // We expect a closing )
            consume(TokenType.RIGHT_PAREN, "Expect ')' after expression.");
            return new Expr.Grouping(expr);
        }

        // Error handling placeholder
        throw new RuntimeException("Expect expression.");
    }

    //error helper
    private Token consume(TokenType type, String message) {
        if (check(type)) return advance();
        throw new RuntimeException(message);
    }

    // New public API
    public List<Stmt> parse() {
        List<Stmt> statements = new ArrayList<>();
        while (!isAtEnd()) {
            statements.add(declaration());
        }
        return statements;
    }
    //statements
    private Stmt declaration() {
        try {
            if (match(TokenType.VAR)) return varDeclaration();
            return statement();
        } catch (RuntimeException e) {
            synchronize(); //basic error recovery
            return null;
        }
    }

    private Stmt varDeclaration() {
        Token name = consume(TokenType.IDENTIFIER, "Expect variable name.");

        Expr initializer = null;
        if (match(TokenType.EQUAL)) {
            initializer = expression();
        }

        consume(TokenType.SEMICOLON, "Expect ';' after variable declaration.");
        return new Stmt.Var(name, initializer);
    }

    private Stmt statement() {
        if (match(TokenType.PRINT)) return printStatement();
        return expressionStatement();
    }

    private Stmt printStatement() {
        Expr value = expression();
        consume(TokenType.SEMICOLON, "Expect ';' after value.");
        return new Stmt.Print(value);
    }

    private Stmt expressionStatement() {
        Expr expr = expression();
        consume(TokenType.SEMICOLON, "Expect ';' after expression.");
        return new Stmt.Expression(expr);
    }
    private void synchronize() {
        advance();

        while (!isAtEnd()) {
            if (previous().type == TokenType.SEMICOLON) return;

            switch (peek().type) {
                case VAR:
                case PRINT:
                    return;
            }

            advance();
        }
    }
}
