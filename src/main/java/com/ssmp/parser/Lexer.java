package com.ssmp.parser;

import com.ssmp.enums.TokenType;
import com.ssmp.model.Token;

import java.util.ArrayList;
import java.util.List;

public class Lexer {

    private final String input;
    private final List<Token> tokens = new ArrayList<>();

    public Lexer(String source) {
        this.input = source;
    }

    void tokenize() {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < input.length();) {
            char ch = input.charAt(i);
            if (ch == '\\' && i + 1 < input.length() && isEscapable(input.charAt(i + 1))) {
                s.append(input.charAt(i + 1));
                i += 2;
            } else if (ch == '*') {
                flushText(s);
                if (i + 1 < input.length() && input.charAt(i + 1) == '*') {
                    tokens.add(Token.of(TokenType.BOLD));
                    i += 2;
                } else {
                    tokens.add(Token.of(TokenType.ITALIC));
                    i++;
                }
            } else if (ch == '`') {
                flushText(s);
                tokens.add(Token.of(TokenType.INLINE_CODE));
                i++;
            } else if (ch == '[') {
                flushText(s);
                tokens.add(Token.of(TokenType.LINK_TEXT_OPEN));
                i++;
            } else if (ch == ']') {
                flushText(s);
                tokens.add(Token.of(TokenType.LINK_TEXT_CLOSE));
                i++;
            } else if (ch == '(') {
                flushText(s);
                tokens.add(Token.of(TokenType.URL_OPEN));
                i++;
            } else if (ch == ')') {
                flushText(s);
                tokens.add(Token.of(TokenType.URL_CLOSE));
                i++;
            } else if (ch == '=' && i + 1 < input.length() && input.charAt(i + 1) == '=') {
                flushText(s);
                tokens.add(Token.of(TokenType.SIDENOTE));
                i += 2;
            } else {
                s.append(ch);
                i++;
            }
        }
        flushText(s);
    }

    private void flushText(StringBuilder s) {
        if (!s.isEmpty()) {
            tokens.add(new Token(TokenType.TEXT, s.toString()));
            s.setLength(0);
        }
    }

    private boolean isEscapable(char c) {
        return c == '*' || c == '`' || c == '[' || c == ']' || c == '(' || c == ')' || c == '=' || c == '\\';
    }

    void debugTokens() {
        if (tokens.isEmpty()) {
            System.out.println("No Tokens :(");
        }
        for (Token t : tokens) {
            System.out.println(t);
        }
    }

    public List<Token> getTokens() {
        return tokens;
    }
}
