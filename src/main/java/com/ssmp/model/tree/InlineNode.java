package com.ssmp.model.tree;

import com.ssmp.interfaces.TreeNode;
import com.ssmp.mapper.TokenTypeToHtmlTagMapper;
import com.ssmp.enums.HtmlTag;
import com.ssmp.model.Token;

import java.util.ArrayList;
import java.util.List;


public class InlineNode implements TreeNode {
    private final Token token;
    private List<TreeNode> childNodes = new ArrayList<>();

    public InlineNode(Token token) {
        this.token = token;
    }

    public InlineNode(Token token, List<TreeNode> childNodes) {
        this.token = token;
        this.childNodes = childNodes;
    }

    public Token getToken() {
        return token;
    }

    @Override
    public void print(int level) {
        for (int i = 0; i < level; i++) {
            System.out.print("\t");
        }
        System.out.println(token.value() + "\t- " + token.type());
        for (TreeNode child : childNodes) {
            child.print(level + 1);
        }
    }


    @Override
    public List<TreeNode> getChildren() {
        return childNodes;
    }

    @Override
    public void addChild(TreeNode child) {
        this.childNodes.add(child);
    }

    @Override
    public HtmlTag getHTMLTag() {
        return TokenTypeToHtmlTagMapper.getHtmlTag(token.type());
    }
}
