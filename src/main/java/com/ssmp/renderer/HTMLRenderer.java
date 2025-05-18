package com.ssmp.renderer;

import com.ssmp.enums.HtmlTag;
import com.ssmp.interfaces.RenderableNode;

import java.util.Collections;
import java.util.List;

public class HTMLRenderer {
    private final List<RenderableNode> blockTrees;

    public HTMLRenderer(List<RenderableNode> blockTrees) {
        this.blockTrees = blockTrees;
    }

    public void renderHtml() {
        RendererContext context = new RendererContext();
        context.openTag(HtmlTag.SECTION, Collections.emptyMap());

        for (RenderableNode node : blockTrees) {
             node.render(context);
        }
        context.closeTag(HtmlTag.SECTION);
        System.out.println(context.getOutput());
    }
}
