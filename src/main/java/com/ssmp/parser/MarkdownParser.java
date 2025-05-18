package com.ssmp.parser;

import com.ssmp.interfaces.RenderableNode;
import com.ssmp.model.Block;
import com.ssmp.model.node.BlockQuoteNode;
import com.ssmp.model.node.CodeBlockNode;
import com.ssmp.model.node.ImageNode;
import com.ssmp.model.node.ParagraphNode;

import java.util.ArrayList;
import java.util.List;

public class MarkdownParser {
    private final String fileName;
    private final List<Block> cleanBlocks = new ArrayList<>();
    private final BlockCleaner bc = new BlockCleaner();
    private final List<RenderableNode> blockTrees = new ArrayList<>();

    public MarkdownParser(String fileName) {
        this.fileName = fileName;
    }
    
    public List<RenderableNode> getBlockTrees() {
        return blockTrees;
    }

    private void generateCleanBlocks() {
        BlockSplitter bs = new BlockSplitter(fileName);
        bs.generateBlocks();
        // bs.debugBlocks();
        bs.getBlocks().stream()
                .map(bc::cleanBlock)
                .forEach(cleanBlocks::add);
    }

    public void generateParseTree(){
        generateCleanBlocks();
        for(Block b : cleanBlocks){
            Lexer lexer = new Lexer(b.content());
            lexer.tokenize();
//             lexer.debugTokens();

            Parser parser = new Parser(lexer.getTokens());
            RenderableNode root = switch (b.type()) {
                case PARAGRAPH -> new ParagraphNode();
                case QUOTE     -> new BlockQuoteNode();
                case CODE_BLOCK -> new CodeBlockNode();
                case IMAGE -> new ImageNode();
                default        -> throw new IllegalArgumentException("Unknown block type");
                // heading left
            };
            parser.setAstRoot(root);
            parser.generateParseTree();
            blockTrees.add(root);
        }
    }

}
