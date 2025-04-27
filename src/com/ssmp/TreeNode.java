package com.ssmp;

import java.util.List;

public interface TreeNode {
    List<TreeNode> getChildren();
    void addChild(TreeNode child);
    public void print(int level);
    HtmlTag getHTMLTag();
}
