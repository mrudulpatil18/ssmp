package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.enums.HtmlTag;
import com.ssmp.interfaces.TreeNode;
import com.ssmp.model.node.helper.AbstractBlockNode;
import com.ssmp.model.tree.InlineNode;
import com.ssmp.renderer.RendererContext;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ImageNode extends AbstractBlockNode {
    public ImageNode() {
        super(BlockType.IMAGE);
    }

    @Override
    public void render(RendererContext ctx) {
        if (this.getChildren().isEmpty() || !(this.getChildren().get(0) instanceof InlineNode linkNode)) {
            return;
        }

        String url = linkNode.getToken().value();
        String altText = collectText(linkNode).strip();

        String caption = null;
        if (this.getChildren().size() > 1 && this.getChildren().get(1) instanceof InlineNode textNode) {
            caption = textNode.getToken().value();
        }

        Map<String, String> attributes = new LinkedHashMap<>();
        attributes.put("src", url);
        attributes.put("alt", altText);
        attributes.put("loading", "lazy");
        attributes.put("decoding", "async");

        ctx.openTag(HtmlTag.FIGURE, Collections.emptyMap());
        ctx.openTag(getHTMLTag(), attributes);

        if (caption != null && !caption.isBlank()) {
            ctx.openTag(HtmlTag.FIGCAPTION, Collections.emptyMap());
            ctx.openTag(HtmlTag.SPAN, Collections.emptyMap());
            ctx.text(caption);
            ctx.closeTag(HtmlTag.SPAN);
            ctx.closeTag(HtmlTag.FIGCAPTION);
        }
        ctx.closeTag(HtmlTag.FIGURE);
    }

    private String collectText(TreeNode node) {
        StringBuilder sb = new StringBuilder();
        for (TreeNode child : node.getChildren()) {
            if (!child.getChildren().isEmpty()) {
                sb.append(collectText(child));
            } else if (child instanceof InlineNode inlineChild && inlineChild.getToken().value() != null) {
                sb.append(inlineChild.getToken().value());
            }
        }
        return sb.toString();
    }
}
