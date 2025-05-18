package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.model.node.helper.AbstractBlockNode;

public class ListItem extends AbstractBlockNode {
    public ListItem() {
        super(BlockType.LIST_ITEM);
    }
}
