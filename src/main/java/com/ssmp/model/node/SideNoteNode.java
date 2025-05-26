package com.ssmp.model.node;

import com.ssmp.enums.HtmlTag;
import com.ssmp.interfaces.RenderableNode;
import com.ssmp.interfaces.TreeNode;
import com.ssmp.model.Token;
import com.ssmp.model.node.helper.AbstractInlineNode;
import com.ssmp.renderer.RendererContext;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SideNoteNode extends AbstractInlineNode {

    public SideNoteNode(Token token) {
        super(token);
    }

    @Override
    public void render(RendererContext ctx) {
        Map<String, String> labelAttributes = new HashMap<>();
        labelAttributes.put("class", "margin-toggle sidenote-number");
        String id = "sn-" + UUID.randomUUID();
        labelAttributes.put("for", id);
        ctx.openTag(HtmlTag.LABEL, labelAttributes);
        ctx.closeTag(HtmlTag.LABEL);

        Map<String, String> inputAttributes = new HashMap<>();
        inputAttributes.put("class", "margin-toggle");
        inputAttributes.put("id", id);
        inputAttributes.put("type", "checkbox");
        ctx.openTag(HtmlTag.INPUT, inputAttributes);

        ctx.openTag(HtmlTag.SPAN, Collections.singletonMap("class", "sidenote"));
        for (TreeNode child : getChildren()) {
            ((RenderableNode) child).render(ctx);
        }
        ctx.closeTag(HtmlTag.SPAN);
    }
}
