package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.model.node.helper.AbstractBlockNode;
import com.ssmp.model.tree.InlineNode;
import com.ssmp.renderer.RendererContext;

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

        attributes.put("src", url);
        attributes.put("alt", altText);
        ctx.openTag(getHTMLTag(), attributes);
    }
}
