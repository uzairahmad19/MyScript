package MyScript;

public enum TokenType {
    // Single-character tokens
    PLUS, MINUS, STAR, SLASH, EQUAL, SEMICOLON,

    // Literals
    IDENTIFIER, NUMBER,


    //symbols
    LEFT_PAREN,RIGHT_PAREN,

    // Keywords
    VAR, PRINT,

    EOF // End of file
}
