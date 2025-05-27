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
        ctx.openTag(getHTMLTag(), Collections.emptyMap()); // <blockquote>

        StringBuilder buffer = new StringBuilder();
        for (TreeNode node : getChildren()) {
            if (!(node instanceof RenderableNode renderable)) continue;

            RendererContext tempCtx = new RendererContext();
            renderable.render(tempCtx);
            buffer.append(tempCtx.getFormattedOutput());
        }

        String[] paragraphs = buffer.toString().split("‹");
        for (String para : paragraphs) {
            if (!para.isBlank()) {
                ctx.openTag(HtmlTag.PARAGRAPH, Collections.emptyMap());
                ctx.appendHtml(para.strip());
                ctx.closeTag(HtmlTag.PARAGRAPH);
            }
        }

        ctx.closeTag(getHTMLTag());
    }

}
