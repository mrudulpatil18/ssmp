package com.ssmp.model.tree;

import com.ssmp.enums.HtmlTag;

import java.util.List;

public interface TreeNode {
    List<TreeNode> getChildren();
    void addChild(TreeNode child);
    public void print(int level);
    HtmlTag getHTMLTag();
}
