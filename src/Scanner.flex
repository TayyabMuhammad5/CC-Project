/* =================== Scanner.flex =================== */
/* ----- IMPORTS ----- */
%%

%class Scanner
%public
%unicode
%line
%column
%type Token

%{
    /* ===== USER CODE ===== */
    private Token tok(TokenType type) {
        return new Token(type, yytext(), yyline + 1, yycolumn + 1);
    }

    /* Helper method to handle identifiers with lowercase & length checks */
    private Token handleIdentifier(String lexeme, int line, int col) {
        // Check 1: Must start with Uppercase
        if (!Character.isUpperCase(lexeme.charAt(0))) {
            ErrorHandler.report(ErrorType.INVALID_IDENTIFIER, lexeme, line, col,
                                "Identifier must start with uppercase");
            return new Token(TokenType.ERROR, lexeme, line, col);
        }
        // Check 2: Max length 31
        if (lexeme.length() > 31) {
            ErrorHandler.report(ErrorType.INVALID_IDENTIFIER, lexeme, line, col,
                                "Identifier exceeds 31 characters");
            return new Token(TokenType.ERROR, lexeme, line, col);
        }
        return new Token(TokenType.IDENTIFIER, lexeme, line, col);
    }
%}

/* ===== MACROS ===== */
/* NOTE: I broadened the definition so your Java helper can catch the errors */
DIGIT      = [0-9]
LETTER     = [a-zA-Z]
IDREST     = [a-zA-Z0-9_]
/* Match ANY potential identifier here, check validity in Java code */
IDENTIFIER = {LETTER}{IDREST}*
INTEGER    = [+-]?{DIGIT}+
FLOAT      = [+-]?{DIGIT}+\.{DIGIT}{1,6}([eE][+-]?{DIGIT}+)?
CHAR       = \'([^\'\\\n]|\\.)\'
BOOLEAN    = true|false
COMMENT    = "##"[^\n]*
WHITESPACE = [ \t\r\n]+

%%

/* ===== VALID TOKEN RULES ===== */

/* Boolean literals */
{BOOLEAN}     { return tok(TokenType.BOOLEAN); }

/* Floating-point literals */
{FLOAT}       { return tok(TokenType.FLOAT); }

/* Integer literals */
{INTEGER}     { return tok(TokenType.INTEGER); }

/* Identifier (Catches valid AND invalid ones to report errors) */
{IDENTIFIER}  { return handleIdentifier(yytext(), yyline+1, yycolumn+1); }

/* Character literals */
{CHAR}        { return tok(TokenType.CHAR); }

/* Single-line comments */
{COMMENT}     { /* skip */ }

/* Whitespace */
{WHITESPACE}  { /* skip */ }

/* ===== ERROR RULES ===== */

/* Malformed float: multiple dots */
[+-]?[0-9]*\.[0-9]*\.+[0-9]* {
    ErrorHandler.report(ErrorType.MALFORMED_LITERAL, yytext(), yyline+1, yycolumn+1,
                        "Multiple decimal points in float");
    return tok(TokenType.ERROR);
}

/* Unterminated character literal */
'([^'\n\\]|\\[ntr])* {
    ErrorHandler.report(ErrorType.MALFORMED_LITERAL, yytext(), yyline+1, yycolumn+1,
                        "Unterminated character literal");
    return tok(TokenType.ERROR);
}

/* Any other invalid character */
. {
    ErrorHandler.report(ErrorType.INVALID_CHARACTER, yytext(), yyline+1, yycolumn+1,
                        "Invalid symbol: " + yytext());
    return tok(TokenType.ERROR);
}