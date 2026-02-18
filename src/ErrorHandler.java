public class ErrorHandler {

    private static int errorCount = 0;

    public static void report(ErrorType type, String lexeme,
                              int line, int column, String reason) {

        errorCount++;

        System.out.println(
            "ERROR [" + type + "] " +
            "Line: " + line +
            ", Col: " + column +
            ", Lexeme: \"" + lexeme + "\"" +
            ", Reason: " + reason
        );
    }

    public static int getErrorCount() {
        return errorCount;
    }
}
