package com.ssmp.model.node;

import com.ssmp.interfaces.RenderableNode;
import com.ssmp.interfaces.TreeNode;
import com.ssmp.model.Token;
import com.ssmp.model.tree.InlineNode;
import com.ssmp.renderer.RendererContext;

import java.util.HashMap;
import java.util.Map;

public class LinkNode extends InlineNode implements RenderableNode {

    public LinkNode(Token token) {
        super(token);
    }

    @Override
    public void render(RendererContext ctx) {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("href", this.getToken().value());
        ctx.openTag(getHTMLTag(), attributes);
        for (TreeNode child : getChildren()){
            ((RenderableNode) child).render(ctx);
        }
        ctx.closeTag(getHTMLTag());
    }
}
