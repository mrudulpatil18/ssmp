package com.ssmp;

import com.ssmp.parser.MarkdownParser;
import com.ssmp.renderer.HTMLRenderer;

public class App {
    public static void main(String[] args) {
        MarkdownParser parser = MarkdownParser.fromString("# Hello\nThis is **bold**\n- Item 1\n- Item 2");
        parser.generateParseTree();

        HTMLRenderer htmlRenderer = new HTMLRenderer(parser.getBlockTrees());
        System.out.println(htmlRenderer.renderHtml());
    }
}
