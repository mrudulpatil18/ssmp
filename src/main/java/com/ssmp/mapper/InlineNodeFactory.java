package com.ssmp.mapper;

import com.ssmp.interfaces.RenderableNode;
import com.ssmp.model.Token;
import com.ssmp.model.node.BoldNode;
import com.ssmp.model.node.CodeNode;
import com.ssmp.model.node.ItalicNode;
import com.ssmp.model.node.TextNode;

public class InlineNodeFactory {
    public static RenderableNode fromToken(Token token) {
        return switch (token.type()) {
            case BOLD -> new BoldNode(token);
            case ITALIC -> new ItalicNode(token);
            case INLINE_CODE -> new CodeNode(token);
            case TEXT -> new TextNode(token);
            default -> throw new IllegalArgumentException("Unsupported token: " + token.type());
        };
    }
}
