package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.enums.HtmlTag;
import com.ssmp.interfaces.RenderableNode;
import com.ssmp.interfaces.TreeNode;
import com.ssmp.model.node.helper.AbstractBlockNode;
import com.ssmp.renderer.RendererContext;

import java.util.Collections;

public class CodeBlockNode extends AbstractBlockNode {
    public CodeBlockNode() {
        super(BlockType.CODE_BLOCK);
    }

    @Override
    public void render(RendererContext ctx) {
        ctx.openTag(HtmlTag.PRE, Collections.emptyMap());
        ctx.openTag(getHTMLTag(), Collections.emptyMap());
        for(TreeNode node: getChildren()) {
            ((RenderableNode)node).render(ctx);
        }
        ctx.closeTag(getHTMLTag());
        ctx.closeTag(HtmlTag.PRE);
    }
}
