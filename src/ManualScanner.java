import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ManualScanner {
    // --- Source State ---
    private String source;
    private int pos = 0;
    private int line = 1;
    private int col = 1;
    
    // --- Statistics ---
    private int totalTokens = 0;
    private int commentsRemoved = 0;
    private Map<TokenType, Integer> tokenCounts = new HashMap<>();
    
    private SymbolTable symbolTable = new SymbolTable();

    public ManualScanner(String filePath) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        this.source = sb.toString();
        // Initialize counts for your specific types
        for (TokenType t : TokenType.values()) tokenCounts.put(t, 0);
    }

    // --- Core Helper Methods ---
    private char peek() { return (pos >= source.length()) ? '\0' : source.charAt(pos); }
    private char peekNext() { return (pos + 1 >= source.length()) ? '\0' : source.charAt(pos + 1); }
    private char advance() {
        char c = source.charAt(pos++);
        if (c == '\n') { line++; col = 1; } else { col++; }
        return c;
    }
    private boolean isDigit(char c) { return c >= '0' && c <= '9'; }

    // --- MAIN TOKEN LOOP ---
    public Token nextToken() {
        while (pos < source.length()) {
            char c = peek();
            int startLine = line;
            int startCol = col;

            // 1. Whitespace (Regex 3.11)
            if (Character.isWhitespace(c)) {
                advance();
                continue; 
            }

            // 2. Comments (Regex 3.10)
            if (c == '#') {
                if (peekNext() == '#') { // Single-line
                    commentsRemoved++;
                    while (peek() != '\n' && peek() != '\0') advance();
                    continue;
                } else if (peekNext() == '*') { // Multi-line
                    commentsRemoved++;
                    advance(); advance(); // Consume #*
                    while (true) {
                        if (peek() == '\0') {
                            // INTEGRATION: Unclosed Comment Error
                            ErrorHandler.report(ErrorType.UNCLOSED_COMMENT, "EOF", line, col, 
                                                "Reached end of file inside comment");
                            return makeToken(TokenType.ERROR, "EOF", line, col);
                        }
                        if (peek() == '*' && peekNext() == '#') {
                            advance(); advance(); // Consume *#
                            break;
                        }
                        advance();
                    }
                    continue;
                }
            }

            // 3. Numbers (Integer 3.3 & Float 3.4)
            if (isDigit(c) || ((c == '+' || c == '-') && isDigit(peekNext()))) {
                return scanNumber();
            }

            // 4. Identifiers (Regex 3.2: Must start Uppercase)
            if (Character.isUpperCase(c)) {
                return scanIdentifier();
            }

            // 5. Booleans (Regex 3.7: true|false)
            if (c == 't' || c == 'f') {
                Token boolToken = tryScanBoolean();
                if (boolToken != null) return boolToken;
                // If not boolean, fall through to error check below
            }

            // 6. Character Literals (Regex 3.6)
            if (c == '\'') return scanCharLiteral();

            // --- ERROR HANDLING & INVALID INPUT ---
            
            // Check for invalid identifiers (lowercase start)
            if (Character.isLowerCase(c)) {
                String invalidLexeme = readUntilWhitespace();
                // INTEGRATION: Invalid Identifier Error
                ErrorHandler.report(ErrorType.INVALID_IDENTIFIER, invalidLexeme, startLine, startCol, 
                                    "Identifiers must start with Uppercase");
                return makeToken(TokenType.ERROR, invalidLexeme, startLine, startCol);
            }

            // Check for Invalid Characters (Symbols not allowed)
            String unknown = String.valueOf(advance());
            // INTEGRATION: Invalid Character Error
            ErrorHandler.report(ErrorType.INVALID_CHARACTER, unknown, startLine, startCol, 
                                "Unexpected symbol");
            return makeToken(TokenType.ERROR, unknown, startLine, startCol);
        }
        return new Token(TokenType.EOF, "EOF", line, col);
    }

    // --- Sub-Scanner Methods ---

   private Token scanIdentifier() {
        int startLine = line;
        int startCol = col;
        StringBuilder sb = new StringBuilder();
        sb.append(advance()); // Consume the first Uppercase letter

        while (pos < source.length()) {
            char next = peek();
            
            // FIX: Removed "|| next == ' '" so scanning STOPS at a space
            if ((next >= 'a' && next <= 'z') || isDigit(next) || next == '_') { 
                sb.append(advance());
            } else {
                break; // Stop scanning when we hit a space or symbol
            }
        }

        String text = sb.toString();
        
        // Error Check: Length
        if (text.length() > 31) {
            ErrorHandler.report(ErrorType.INVALID_IDENTIFIER, text, startLine, startCol, 
                                "Identifier exceeds 31 characters");
            return makeToken(TokenType.ERROR, text, startLine, startCol);
        }
        
        // We trim just in case, though strictly not needed now that we stop at space
        symbolTable.addOrUpdate(text.trim(), "IDENTIFIER", startLine, startCol);
        return makeToken(TokenType.IDENTIFIER, text, startLine, startCol);
    }

    private Token scanNumber() {
        int startLine = line;
        int startCol = col;
        StringBuilder sb = new StringBuilder();
        boolean isFloat = false;

        if (peek() == '+' || peek() == '-') sb.append(advance());
        while (isDigit(peek())) sb.append(advance());

        // Float Logic
        if (peek() == '.') {
            isFloat = true;
            sb.append(advance());
            int count = 0;
            while (isDigit(peek())) { sb.append(advance()); count++; }
            
            // INTEGRATION: Malformed Literal (Float rules)
            if (count == 0) {
                ErrorHandler.report(ErrorType.MALFORMED_LITERAL, sb.toString(), startLine, startCol, 
                                    "Float missing digits after decimal");
                return makeToken(TokenType.ERROR, sb.toString(), startLine, startCol);
            }
            if (count > 6) {
                ErrorHandler.report(ErrorType.MALFORMED_LITERAL, sb.toString(), startLine, startCol, 
                                    "Float exceeds 6 decimal places");
                return makeToken(TokenType.ERROR, sb.toString(), startLine, startCol);
            }
        }

        // Exponent Logic
        if (peek() == 'e' || peek() == 'E') {
            isFloat = true;
            sb.append(advance());
            if (peek() == '+' || peek() == '-') sb.append(advance());
            
            if (!isDigit(peek())) {
                ErrorHandler.report(ErrorType.MALFORMED_LITERAL, sb.toString(), startLine, startCol, 
                                    "Exponent missing digits");
                return makeToken(TokenType.ERROR, sb.toString(), startLine, startCol);
            }
            while (isDigit(peek())) sb.append(advance());
        }

        return makeToken(isFloat ? TokenType.FLOAT : TokenType.INTEGER, sb.toString(), startLine, startCol);
    }

    private Token scanCharLiteral() {
        int startLine = line;
        int startCol = col;
        StringBuilder sb = new StringBuilder();
        sb.append(advance()); // '

        if (peek() == '\\') {
            sb.append(advance());
            if ("ntr'".indexOf(peek()) != -1) sb.append(advance());
            else {
                // INTEGRATION: Malformed Literal (Bad escape)
                ErrorHandler.report(ErrorType.MALFORMED_LITERAL, sb.toString(), startLine, startCol, 
                                    "Invalid escape sequence");
                return makeToken(TokenType.ERROR, sb.toString(), startLine, startCol);
            }
        } else if (peek() != '\'' && peek() != '\n') {
            sb.append(advance());
        } else {
            ErrorHandler.report(ErrorType.MALFORMED_LITERAL, "empty", startLine, startCol, "Empty char");
            return makeToken(TokenType.ERROR, "error", startLine, startCol);
        }

        if (peek() == '\'') {
            sb.append(advance());
            return makeToken(TokenType.CHAR, sb.toString(), startLine, startCol);
        }
        
        ErrorHandler.report(ErrorType.MALFORMED_LITERAL, sb.toString(), startLine, startCol, "Unclosed char literal");
        return makeToken(TokenType.ERROR, sb.toString(), startLine, startCol);
    }

    private Token tryScanBoolean() {
        int startLine = line;
        int startCol = col;
        if (source.startsWith("true", pos)) {
            pos += 4; col += 4;
            return makeToken(TokenType.BOOLEAN, "true", startLine, startCol);
        }
        if (source.startsWith("false", pos)) {
            pos += 5; col += 5;
            return makeToken(TokenType.BOOLEAN, "false", startLine, startCol);
        }
        return null; 
    }

    private String readUntilWhitespace() {
        int tempPos = pos;
        while (tempPos < source.length() && !Character.isWhitespace(source.charAt(tempPos))) {
            tempPos++;
        }
        String s = source.substring(pos, tempPos);
        pos = tempPos; col += s.length();
        return s;
    }

    private Token makeToken(TokenType type, String lexeme, int l, int c) {
        totalTokens++;
        tokenCounts.put(type, tokenCounts.getOrDefault(type, 0) + 1);
        return new Token(type, lexeme, l, c);
    }

    public void printStatistics() {
        System.out.println("\n=== Scanner Statistics ===");
        System.out.println("Total Tokens: " + totalTokens);
        System.out.println("Comments Removed: " + commentsRemoved);
        System.out.println("Counts: " + tokenCounts);
        symbolTable.printTable();
        // INTEGRATION: Check Error Count
        if (ErrorHandler.getErrorCount() > 0) {
             System.out.println("\n[!] Compilation Failed with " + ErrorHandler.getErrorCount() + " errors.");
        }
    }
    
    public static void main(String[] args) throws IOException {
        String inputFile = args[0];
        long start = System.nanoTime();
        ManualScanner ms = new ManualScanner(  "D:\\Semeter 6\\CC\\CompilerA1\\CompilerA1\\" + inputFile);
        long end = System.nanoTime();
        Token t;
        while ((t = ms.nextToken()).type != TokenType.EOF) {
            System.out.println(t);
        }

        ms.printStatistics();
        double timeMs = (end - start) / 1_000_000.0;
        System.out.println("Execution Time: " + timeMs + " ms");
    }
}