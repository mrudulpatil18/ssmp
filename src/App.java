public class App {
    public static void main(String[] args) throws Exception {
        System.out.println("Hello, World!");
        String s = "Wear `it` in *silence or I'll **honor** you* again.";
        Lexer lexer = new Lexer(s);

        lexer.tokenize();
        lexer.debugTokens();
        Parser parser = new Parser(lexer.getTokens());
        parser.generateParseTree();
    }
}
