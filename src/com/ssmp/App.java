package com.ssmp;
import java.io.File;
import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        // System.out.println("Hello, World!");
        // String s = "Wear `it` in *silence or I'll **honor** you* again.";
        // Lexer lexer = new Lexer(s);

        // lexer.tokenize();
        // lexer.debugTokens();
        // Parser parser = new Parser(lexer.getTokens());
        // parser.generateParseTree();

        // Scanner fileInp = new Scanner(new File("src/file.txt"));
        // while (fileInp.hasNext()) {
        //     String ln = fileInp.nextLine();
        //     // System.out.println(ln.charAt(0));
        // }

        // BlockSplitter bs = new BlockSplitter("src/file.txt");
        // bs.generateBlocks();
        // bs.debugBlocks();

        MarkdownParser blockParser = new MarkdownParser("src/file.txt");
        blockParser.generateParseTree();

        HTMLRenderer htmlRenderer = new HTMLRenderer(blockParser.getBlockTrees());
        htmlRenderer.renderHtml();
    }

}
