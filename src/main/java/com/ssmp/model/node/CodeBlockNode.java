package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.enums.HtmlTag;
import com.ssmp.interfaces.RenderableNode;
import com.ssmp.interfaces.TreeNode;
import com.ssmp.model.node.helper.AbstractBlockNode;
import com.ssmp.renderer.RendererContext;

import java.util.Collections;
import java.util.Map;

public class CodeBlockNode extends AbstractBlockNode {
    private final String language;

    public CodeBlockNode() {
        this(null);
    }

    public CodeBlockNode(String language) {
        super(BlockType.CODE_BLOCK);
        this.language = (language == null || language.isBlank()) ? null : language.strip();
    }

    public String getLanguage() {
        return language;
    }

    @Override
    public void render(RendererContext ctx) {
        Map<String, String> attrs = language != null
                ? Collections.singletonMap("class", "language-" + language)
                : Collections.emptyMap();

        ctx.openTag(HtmlTag.PRE, attrs);
        ctx.openTag(getHTMLTag(), attrs);
        ctx.enterPreformatted();
        for (TreeNode node : getChildren()) {
            ((RenderableNode) node).render(ctx);
        }
        ctx.exitPreformatted();
        ctx.closeTag(getHTMLTag());
        ctx.closeTag(HtmlTag.PRE);
    }
}
