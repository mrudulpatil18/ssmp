package com.ssmp.parser;

import com.ssmp.enums.BlockType;
import com.ssmp.interfaces.RenderableNode;
import com.ssmp.model.Block;
import com.ssmp.model.node.*;

import java.util.ArrayList;
import java.util.List;

public class MarkdownParser {
    private final String fileName;
    private final String markdownText;
    private final List<Block> cleanBlocks = new ArrayList<>();
    private final BlockCleaner bc = new BlockCleaner();
    private final List<RenderableNode> blockTrees = new ArrayList<>();

    // Constructor for file-based input
    public MarkdownParser(String fileName) {
        this.fileName = fileName;
        this.markdownText = null;
    }

    // Constructor for string-based input
    public MarkdownParser(String fileName, String markdownText) {
        this.fileName = fileName;
        this.markdownText = markdownText;
    }

    public static MarkdownParser fromString(String markdownText) {
        return new MarkdownParser(null, markdownText);
    }

    public List<RenderableNode> getBlockTrees() {
        return blockTrees;
    }

    private void generateCleanBlocks() {
        BlockSplitter bs;
        if (markdownText != null) {
            bs = BlockSplitter.fromString(markdownText);
        } else {
            bs = new BlockSplitter(fileName);
        }

        bs.generateBlocks();
        // bs.debugBlocks();

        bs.getBlocks().stream()
                .map(bc::cleanBlock)
                .forEach(cleanBlocks::add);
    }

    public void generateParseTree() {
        generateCleanBlocks();
        int i = 0;
        while (i < cleanBlocks.size()) {
            Block b = cleanBlocks.get(i);

            if (b.type() == BlockType.LIST_ITEM) {
                UnorderedListNode list = new UnorderedListNode();

                while (i < cleanBlocks.size() && cleanBlocks.get(i).type() == BlockType.LIST_ITEM) {
                    Block itemBlock = cleanBlocks.get(i++);
                    Lexer lexer = new Lexer(itemBlock.content());
                    lexer.tokenize();

                    Parser parser = new Parser(lexer.getTokens());
                    ListItem item = new ListItem();
                    parser.setAstRoot(item);
                    parser.generateParseTree();

                    list.addChild(item);
                }

                blockTrees.add(list);
            } else {
                Lexer lexer = new Lexer(b.content());
                lexer.tokenize();

                Parser parser = new Parser(lexer.getTokens());
                RenderableNode root = switch (b.type()) {
                    case PARAGRAPH -> new ParagraphNode();
                    case QUOTE     -> new BlockQuoteNode();
                    case CODE_BLOCK -> new CodeBlockNode();
                    case IMAGE -> new ImageNode();
                    case HEADING1, HEADING2, HEADING3, HEADING4, HEADING5, HEADING6 -> new HeadingNode(b.type());
                    default        -> throw new IllegalArgumentException("Unknown block type");
                };

                parser.setAstRoot(root);
                parser.generateParseTree();
                blockTrees.add(root);
                i++;
            }
        }
    }
}
