package com.ssmp.model.tree;

import com.ssmp.enums.BlockType;
import com.ssmp.interfaces.TreeNode;
import com.ssmp.mapper.BlockTypeToHtmlTagMapper;
import com.ssmp.enums.HtmlTag;

import java.util.ArrayList;
import java.util.List;

public class BlockNode implements TreeNode {

    private final BlockType blockType;
    private final List<TreeNode> childNodes = new ArrayList<>();

    public BlockNode(BlockType blockType) {
        this.blockType = blockType;
    }

    @Override
    public List<TreeNode> getChildren() {
        return this.childNodes;
    }

    @Override
    public void addChild(TreeNode child) {
        this.childNodes.add(child);
    }

    @Override
    public void print(int level) {
        for (int i = 0; i < level; i++) {
            System.out.print("\t");
        }
        System.out.println(blockType);
        for (TreeNode child : childNodes) {
            child.print(level + 1);
        }
    }

    @Override
    public HtmlTag getHTMLTag() {
        return BlockTypeToHtmlTagMapper.getHtmlTag(blockType);
    }

}
