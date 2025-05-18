package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.model.node.helper.AbstractBlockNode;

public class UnorderedListNode extends AbstractBlockNode {
    public UnorderedListNode() {
        super(BlockType.UNORDERED_LIST);
    }
}
