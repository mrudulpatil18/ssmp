package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.enums.HtmlTag;
import com.ssmp.interfaces.RenderableNode;
import com.ssmp.interfaces.TreeNode;
import com.ssmp.model.node.helper.AbstractBlockNode;
import com.ssmp.renderer.RendererContext;

import java.util.Collections;

public class BlockQuoteNode extends AbstractBlockNode {
    public BlockQuoteNode() {
        super(BlockType.QUOTE);
    }

    @Override
    public void render(RendererContext ctx) {
        ctx.openTag(getHTMLTag(), Collections.emptyMap());
        ctx.openTag(HtmlTag.PARAGRAPH, Collections.emptyMap());
        for(TreeNode node: getChildren()) {
            ((RenderableNode)node).render(ctx);
        }
        ctx.closeTag(HtmlTag.PARAGRAPH);
        ctx.closeTag(getHTMLTag());
    }
}
