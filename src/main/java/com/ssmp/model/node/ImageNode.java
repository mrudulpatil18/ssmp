package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.enums.HtmlTag;
import com.ssmp.model.node.helper.AbstractBlockNode;
import com.ssmp.model.tree.InlineNode;
import com.ssmp.renderer.RendererContext;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ImageNode extends AbstractBlockNode {
    public ImageNode() {
        super(BlockType.IMAGE);
    }

    @Override
    public void render(RendererContext ctx){
        Map<String, String> attributes = new HashMap<>();
        InlineNode linkNode = ((InlineNode)this.getChildren().getFirst());
        String url = linkNode.getToken().value();
        String altText =((InlineNode) linkNode.getChildren().getFirst()).getToken().value();

        InlineNode textNode = null;
        if(this.getChildren().size() > 1){
            textNode = ((InlineNode) this.getChildren().get(1));
        }

        attributes.put("src", url);
        attributes.put("alt", altText);

        ctx.openTag(HtmlTag.FIGURE, Collections.emptyMap());
        ctx.openTag(getHTMLTag(), attributes);

        if(textNode != null) {
            String caption = textNode.getToken().value();
            ctx.openTag(HtmlTag.FIGCAPTION, Collections.emptyMap());
            ctx.openTag(HtmlTag.SPAN, Collections.emptyMap());
            ctx.text(caption);
            ctx.closeTag(HtmlTag.SPAN);
            ctx.closeTag(HtmlTag.FIGCAPTION);
        }
        ctx.closeTag(HtmlTag.FIGURE);
    }
}
