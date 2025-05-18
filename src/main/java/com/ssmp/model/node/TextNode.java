package com.ssmp.model.node;

import com.ssmp.interfaces.RenderableNode;
import com.ssmp.model.Token;
import com.ssmp.model.tree.InlineNode;
import com.ssmp.renderer.RendererContext;

public class TextNode extends InlineNode implements RenderableNode {

    public TextNode(Token token) {
        super(token);
    }

    @Override
    public void render(RendererContext ctx) {
        ctx.text(getToken().value());
    }
}

