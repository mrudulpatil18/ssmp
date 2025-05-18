package com.ssmp.parser;

import com.ssmp.enums.TokenType;
import com.ssmp.interfaces.RenderableNode;
import com.ssmp.mapper.InlineNodeFactory;
import com.ssmp.model.node.CodeNode;
import com.ssmp.model.node.LinkNode;
import com.ssmp.model.node.ParagraphNode;
import com.ssmp.model.node.TextNode;
import com.ssmp.model.Token;
import com.ssmp.interfaces.TreeNode;

import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private RenderableNode Ast = new ParagraphNode();

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public void setAstRoot(RenderableNode ast) {
        Ast = ast;
    }

    public RenderableNode getAstRoot() {
        return Ast;
    }

    void generateParseTree() {
        parseLimits(this.Ast, 0, tokens.size() - 1);
        Ast.print(0);
    }

    void parseLimits(RenderableNode root, int start, int end) {
        if (end >= this.tokens.size() || start > end) {
            return;
        }
        Token startToken = this.tokens.get(start);

        switch (startToken.type()) {
            case INLINE_CODE:
                parseInlineCode(root, start, end, startToken);
                break;
            case BOLD:
            case ITALIC:
                parseBoldOrItalic(root, start, end, startToken);
                break;
            case LINK_TEXT_OPEN:
                parseLink(root, start, end, startToken);
                break;
            default:
                parseText(root, start, end, startToken);
                break;
        }
    }

    int findClosingTag(int start, int end, TokenType type) {
        if (start >= end) {
            return -1;
        }
        switch (type) {
            case INLINE_CODE:
            case ITALIC:
            case BOLD:
                for (int i = start; i <= end; i++) {
                    if (this.tokens.get(i).type() == type) {
                        return i;
                    }
                }
                break;
            case URL_OPEN:
            case LINK_TEXT_OPEN:
                TokenType closing = TokenType.valueOf(type.toString().replace("OPEN", "CLOSE"));
                for (int i = start; i <= end; i++) {
                    if (this.tokens.get(i).type() == closing) {
                        return i;
                    }
                }
            default:
                return -1;
        }
        for (int i = start; i <= end; i++) {
            if (this.tokens.get(i).type() == type) {
                return i;
            }
        }
        return -1;
    }

    void parseInlineCode(RenderableNode root, int start, int end, Token startToken) {
        int closingIndex = findClosingTag(start + 1, end, startToken.type());
        if (end == -1) {
            ((TreeNode)root).addChild(new TextNode(new Token(TokenType.TEXT, "`")));
            parseLimits(root, start + 1, end);
        } else {
            StringBuilder codeString = new StringBuilder();
            for (int i = start + 1; i < closingIndex; i++) {
                codeString.append(this.tokens.get(i).value());
            }
            RenderableNode codeTag = new CodeNode(startToken);
            ((TreeNode)codeTag).addChild(new TextNode(new Token(TokenType.TEXT, codeString.toString())));
            ((TreeNode)root).addChild((TreeNode) codeTag);
            parseLimits(root, closingIndex + 1, end);
        }
    }

    void parseBoldOrItalic(RenderableNode root, int start, int end, Token startToken) {
        int closingTag = findClosingTag(start + 1, end, startToken.type());
        if (closingTag == -1) {
            ((TreeNode)root).addChild(
                    new TextNode(new Token(TokenType.TEXT, startToken.type() == TokenType.ITALIC ? "*" : "**")));
            parseLimits(root, start + 1, end);
        } else {
            RenderableNode n = InlineNodeFactory.fromToken(startToken);
            parseLimits(n, start + 1, closingTag - 1);
            root.addChild(n);
            parseLimits(root, closingTag + 1, end);
        }
    }

    void parseText(RenderableNode root, int start, int end, Token startToken) {
        root.addChild(new TextNode(new Token(TokenType.TEXT, startToken.value())));
        parseLimits(root, start + 1, end);
    }

    void parseLink(RenderableNode root, int start, int end, Token startToken) {
        int linkClosing = findClosingTag(start + 1, end, startToken.type());

        if (linkClosing == -1 || linkClosing + 1 > end) {
            root.addChild(new TextNode(new Token(TokenType.TEXT, "[")));
            parseLimits(root, start + 1, end);
            return;
        }

        // 👇 NEW: Check if token IMMEDIATELY after ] is URL_OPEN (
        if (tokens.get(linkClosing + 1).type() != TokenType.URL_OPEN) {
            // Something else after ], not a (
            root.addChild(new TextNode(new Token(TokenType.TEXT, "[")));
            parseLimits(root, start + 1, end);
            return;
        }

        int urlEnd = parseUrl(linkClosing + 1, end);
        if (urlEnd == -1) {
            root.addChild(new TextNode(new Token(TokenType.TEXT, "[")));
            parseLimits(root, start + 1, end);
            return;
        }

        // Collect the URL text inside ()
        StringBuilder url = new StringBuilder();
        for (int i = linkClosing + 2; i < urlEnd; i++) {
            url.append(tokens.get(i).value());
        }

        RenderableNode linkNode = new LinkNode(new Token(TokenType.LINK_TEXT_OPEN, url.toString().strip()));

        // Parse link text inside [ ]
        parseLimits(linkNode, start + 1, linkClosing - 1);

        root.addChild(linkNode);

        // Continue parsing after the closing )
        parseLimits(root, urlEnd + 1, end);
    }

    int parseUrl(int start, int end) {
        if (tokens.get(start).type() != TokenType.URL_OPEN) {
            return -1;
        }
        int urlClosing = findClosingTag(start + 1, end, TokenType.URL_OPEN);
        if (urlClosing == -1) {
            return -1;
        }

        return urlClosing;

    }
}
