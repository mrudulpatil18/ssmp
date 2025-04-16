import java.util.ArrayList;
import java.util.List;



public class Node {
    private Token token;
    private HtmlTag htmlTag;
    private List<Node> childNodes = new ArrayList<>();

    public Node(Token token) {
        this.token = token;
    }

    public Node(Token token, List<Node> childNodes) {
        this.token = token;
        this.childNodes = childNodes;
    }

    public Node newChildNode(Token token) {
        this.childNodes.add(new Node(token));
        return this.childNodes.getLast();
    }

    public Node addChildNode(Node n) {
        this.childNodes.add(n);
        return n;
    }

    public List<Node> getChildNodes() {
        return childNodes;
    }

    public Token getToken() {
        return token;
    }

    public void print(int level) {
        for (int i = 0; i < level; i++) {
            System.out.print("\t");
        }
        System.out.println(token.value());
        for (Node child : childNodes) {
            child.print(level + 1);
        }
    }
}
