package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.model.node.helper.AbstractBlockNode;

public class ParagraphNode extends AbstractBlockNode {
    public ParagraphNode() {
        super(BlockType.PARAGRAPH);
    }
}
