package com.ssmp.model.node.helper;

import com.ssmp.interfaces.RenderableNode;
import com.ssmp.interfaces.TreeNode;
import com.ssmp.model.Token;
import com.ssmp.model.tree.InlineNode;
import com.ssmp.renderer.RendererContext;

import java.util.Collections;

public class AbstractInlineNode extends InlineNode implements RenderableNode {

    public AbstractInlineNode(Token token) {
        super(token);
    }

    @Override
    public void render(RendererContext ctx) {
        ctx.openTag(getHTMLTag(), Collections.emptyMap());
        for (TreeNode child : getChildren()){
            ((RenderableNode) child).render(ctx);
        }
        ctx.closeTag(getHTMLTag());
    }
}
