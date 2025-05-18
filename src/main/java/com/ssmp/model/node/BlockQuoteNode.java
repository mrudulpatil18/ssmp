package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.model.node.helper.AbstractBlockNode;

public class BlockQuoteNode extends AbstractBlockNode {
    public BlockQuoteNode() {
        super(BlockType.QUOTE);
    }
}
