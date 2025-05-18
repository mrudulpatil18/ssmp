package com.ssmp.model.node.helper;

import com.ssmp.enums.BlockType;
import com.ssmp.interfaces.RenderableNode;
import com.ssmp.interfaces.TreeNode;
import com.ssmp.model.tree.BlockNode;
import com.ssmp.renderer.RendererContext;

import java.util.Collections;

public class AbstractBlockNode extends BlockNode implements RenderableNode {

    public AbstractBlockNode(BlockType blockType) {
        super(blockType);
    }

    @Override
    public void render(RendererContext ctx) {
        ctx.openTag(getHTMLTag(), Collections.emptyMap());
        for(TreeNode node: getChildren()) {
            ((RenderableNode)node).render(ctx);
        }
        ctx.closeTag(getHTMLTag());
    }
}
