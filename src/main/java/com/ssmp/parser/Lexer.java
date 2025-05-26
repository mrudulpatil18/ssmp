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
            if (input.charAt(i) == '*') {
                tokens.add(new Token(TokenType.TEXT, s.toString()));
                s.setLength(0);
                if (i + 1 <= input.length() - 1 && input.charAt(i + 1) == '*') {
                    tokens.add(Token.of(TokenType.BOLD));
                    i += 2;
                } else {
                    tokens.add(Token.of(TokenType.ITALIC));
                    i++;
                }
            } else if (input.charAt(i) == '`') {
                tokens.add(new Token(TokenType.TEXT, s.toString()));
                s.setLength(0);
                tokens.add(Token.of(TokenType.INLINE_CODE));
                i++;
            } else if (input.charAt(i) == '[') {
                if (!s.isEmpty()) {
                    tokens.add(new Token(TokenType.TEXT, s.toString()));
                }
                s.setLength(0);
                tokens.add(Token.of(TokenType.LINK_TEXT_OPEN));
                i++;
            } else if (input.charAt(i) == ']') {
                tokens.add(new Token(TokenType.TEXT, s.toString()));
                s.setLength(0);
                tokens.add(Token.of(TokenType.LINK_TEXT_CLOSE));
                i++;
            } else if (input.charAt(i) == '(') {
                if (!s.isEmpty()) {
                    tokens.add(new Token(TokenType.TEXT, s.toString()));
                }
                s.setLength(0);
                tokens.add(Token.of(TokenType.URL_OPEN));
                i++;
            } else if (input.charAt(i) == ')') {
                if (!s.isEmpty()) {
                    tokens.add(new Token(TokenType.TEXT, s.toString()));
                }
                s.setLength(0);
                tokens.add(Token.of(TokenType.URL_CLOSE));
                i++;
            } else if (input.charAt(i) == '=' && i + 1 <= input.length() - 1 && input.charAt(i + 1) == '=') {
                tokens.add(new Token(TokenType.TEXT, s.toString()));
                s.setLength(0);
                tokens.add(Token.of(TokenType.SIDENOTE));
                i += 2;
            }
            else {
                s.append(input.charAt(i));
                i++;
            }
        }
        if (!s.isEmpty()) {
            tokens.add(new Token(TokenType.TEXT, s.toString()));
        }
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
