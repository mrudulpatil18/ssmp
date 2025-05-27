package com.ssmp;

import com.ssmp.parser.MarkdownParser;
import com.ssmp.renderer.HTMLRenderer;

public class App {
    public static void main(String[] args) {
        MarkdownParser blockParser = new MarkdownParser("src/main/resources/examples/file.txt");
        blockParser.generateParseTree();

        HTMLRenderer htmlRenderer = new HTMLRenderer(blockParser.getBlockTrees());
        System.out.println(htmlRenderer.renderHtml());
    }
}
