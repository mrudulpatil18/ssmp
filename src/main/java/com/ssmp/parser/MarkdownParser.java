package com.ssmp.parser;

import com.ssmp.model.Block;
import com.ssmp.model.tree.BlockNode;
import com.ssmp.model.tree.TreeNode;

import java.util.ArrayList;
import java.util.List;

public class MarkdownParser {
    private final String fileName;
    private final List<Block> cleanBlocks = new ArrayList<>();
    private BlockCleaner bc = new BlockCleaner();
    private List<TreeNode> blockTrees = new ArrayList<>();

    public MarkdownParser(String fileName) {
        this.fileName = fileName;
    }
    
    public List<TreeNode> getBlockTrees() {
        return blockTrees;
    }

    private void generateCleanBlocks() {
        BlockSplitter bs = new BlockSplitter(fileName);
        bs.generateBlocks();
        // bs.debugBlocks();
        bs.getBlocks().stream()
                .map(block -> bc.cleanBlock(block))
                .forEach(cleanBlocks::add);
    }

    public void generateParseTree(){
        generateCleanBlocks();
        for(Block b : cleanBlocks){
            Lexer lexer = new Lexer(b.content());
            lexer.tokenize();
            // lexer.debugTokens();

            Parser parser = new Parser(lexer.getTokens());
            parser.setAstRoot(new BlockNode(b.type()));
            parser.generateParseTree();

            blockTrees.add(parser.getAstRoot());
        }
    }

}
