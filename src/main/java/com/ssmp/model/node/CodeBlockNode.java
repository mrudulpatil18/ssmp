package com.ssmp.model.node;

import com.ssmp.enums.BlockType;
import com.ssmp.model.node.helper.AbstractBlockNode;

public class CodeBlockNode extends AbstractBlockNode {
    public CodeBlockNode() {
        super(BlockType.CODE_BLOCK);
    }
}
