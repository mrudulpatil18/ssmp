import java.util.ArrayList;
import java.util.List;

// first to paras
// then to line breaks
// then tokens ?
// reverse instead ?

public class Lexer {

    private final String input;
    private final List<Token> tokens = new ArrayList<>();

    public Lexer(String source) {
        this.input = source;
    }

    void tokenize() {
        String s = "";
        for (int i = 0; i < input.length();) {
            if (input.charAt(i) == '*') {
                tokens.add(new Token(TokenType.STRING, s));
                s = "";
                if (i + 1 < input.length() - 1 && input.charAt(i + 1) == '*') {
                    tokens.add(new Token(TokenType.BOLD, "**"));
                    i += 2;
                } else {
                    tokens.add(new Token(TokenType.ITALIC, "*"));
                    i++;
                }
            }
            else if(input.charAt(i) == '`'){
                tokens.add(new Token(TokenType.STRING, s));
                s = "";
                tokens.add(new Token(TokenType.INLINE_CODE, "`"));
                i++;
            } 
            else {
                s += input.charAt(i);
                i++;
            }
        }
        if(s != ""){
            tokens.add(new Token(TokenType.STRING,s));
        }
        tokens.add(new Token(TokenType.EOL, "\\"));

    }

    void debugTokens(){
        if(tokens.size() == 0){
            System.out.println("No Tokens :(");
        }
        for(Token t : tokens){
            System.out.println(t);
        }
    }

    // private int findClosingItalic(int index){
    // while(input.charAt(index) != '*'){
    // index++;
    // }
    // return index;
    // }

}
