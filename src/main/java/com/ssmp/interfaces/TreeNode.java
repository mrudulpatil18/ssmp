package com.ssmp.interfaces;

import com.ssmp.enums.HtmlTag;

import java.util.List;

public interface TreeNode {
    List<TreeNode> getChildren();
    void addChild(TreeNode child);
    void print(int level);
    HtmlTag getHTMLTag();
}
