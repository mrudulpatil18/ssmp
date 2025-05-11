package com.ssmp.renderer;

import com.ssmp.enums.TokenType;
import com.ssmp.model.tree.InlineNode;
import com.ssmp.model.tree.TreeNode;

import java.util.List;
import java.util.Stack;

public class HTMLRenderer {
    private List<TreeNode> blockTrees;
    private StringBuilder stringBuilder = new StringBuilder();

    public HTMLRenderer(List<TreeNode> blockTrees) {
        this.blockTrees = blockTrees;
        stringBuilder.append("<section>");
    }

    public void renderHtml() {
        blockTrees.forEach(blockTree -> {
            Stack<Object> visited = new Stack<>();
            visited.add(blockTree);
            while (!visited.isEmpty()) {
                Object obj = visited.pop();
                if (obj instanceof CloseMarker toClose) {
                    stringBuilder.append(toClose.getNode().getHTMLTag().close());
                } else if (obj instanceof TreeNode) {
                    TreeNode curr = (TreeNode) obj;
                    if (curr instanceof InlineNode && ((InlineNode) curr).getToken().type() == TokenType.TEXT) {
                        stringBuilder.append(((InlineNode) curr).getToken().value());
                    } else if (curr instanceof InlineNode
                            && ((InlineNode) curr).getToken().type() == TokenType.LINK_TEXT_OPEN) {
                        stringBuilder.append(curr.getHTMLTag().open(((InlineNode) curr).getToken().value()));
                        visited.push(new CloseMarker(curr));
                        curr.getChildren().reversed().forEach(visited::push);
                    } else {
                        stringBuilder.append(curr.getHTMLTag().open());
                        visited.push(new CloseMarker(curr));

                        curr.getChildren().reversed().forEach(visited::push);
                    }

                }
            }
        });
        stringBuilder.append("</section>");
        System.out.println(stringBuilder);
    }
}

class CloseMarker {
    TreeNode node;

    CloseMarker(TreeNode node) {
        this.node = node;
    }

    public TreeNode getNode() {
        return node;
    }
}
