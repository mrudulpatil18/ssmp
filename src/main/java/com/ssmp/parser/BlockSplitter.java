package com.ssmp.parser;

import com.ssmp.enums.BlockType;
import com.ssmp.model.Block;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BlockSplitter {
    private final Scanner fileScanner;
    private final List<Block> blocks = new ArrayList<>();

    public BlockSplitter(String fileName) {
        File file = new File(fileName);
        try {
            this.fileScanner = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("File not found: " + fileName, e);
        }
    }

    public void generateBlocks() {
        StringBuilder block = new StringBuilder();
        BlockType currType = BlockType.PARAGRAPH;
        boolean isInCodeBlock = false;

        while (fileScanner.hasNext()) {
            String line = fileScanner.nextLine();
            System.out.println("Parsing Line: " + line);

            // check if starts with ```
            if (line.strip().startsWith("```")) {
                if (isInCodeBlock) {
                    // end of code block
                    blocks.add(new Block(BlockType.CODE_BLOCK, block.toString()));
                    block.setLength(0);
                    isInCodeBlock = false;
                } else {
                    // new code block
                    if (!block.isEmpty()) {
                        blocks.add(new Block(currType, block.toString()));
                        block.setLength(0);
                    }
                    block.append(line.replace("```", "").concat("‹"));
                    isInCodeBlock = true;
                }
                continue;
            }

            if (isInCodeBlock) {
                block.append(line).append('\n');
                continue;
            }

            // code block & empty lines, image blocks are single lined so break them directly
            if (line.isBlank() || currType == BlockType.IMAGE) {
                if (!block.isEmpty()) {
                    this.blocks.add(new Block(currType, block.toString()));
                    block.setLength(0);
                    currType = BlockType.PARAGRAPH;
                }
                continue;
            }

            // handle new line if EOL
            String trimmed = line.stripTrailing();
            if (!trimmed.isEmpty() && trimmed.charAt(trimmed.length() - 1) == '\\') {
                line = trimmed.substring(0, trimmed.length() - 1).concat("\n");
            }

            // start of a new block
            if (block.isEmpty()) {
                char c = line.stripLeading().charAt(0);
                if (c == '#') {
                    currType = getHeadingType(line);
                } else if (c == '>') {
                    currType = getQuoteType(line);
                } else if( c == '!'){
                    currType = getImageType(line);
                }else if(c == '-'){
                    currType = getListItemType(line);
                }
                else {
                    currType = BlockType.PARAGRAPH;
                }
            }
            block.append(line);

        }

        // final block
        if (!block.isEmpty()) {
            BlockType type = isInCodeBlock ? BlockType.CODE_BLOCK : currType;
            this.blocks.add(new Block(type, block.toString()));
        }
    }

    // find better way
    BlockType getHeadingType(String s) {
        String trimmed = s.stripLeading();

        int hashCount = 0;
        while (hashCount < trimmed.length() && trimmed.charAt(hashCount) == '#') {
            hashCount++;
        }

        if (hashCount == 0 || hashCount > 6 ||
                (hashCount < trimmed.length() && trimmed.charAt(hashCount) != ' ')) {
            return BlockType.PARAGRAPH;
        }
        return BlockType.valueOf("HEADING" + hashCount);
    }

    BlockType getQuoteType(String s) {
        String trimmed = s.stripLeading();
        return (trimmed.length() > 1 && trimmed.charAt(1) == ' ') ? BlockType.QUOTE : BlockType.PARAGRAPH;
    }

    BlockType getImageType(String s){
        String trimmed = s.strip();
        String regex = "!\\[(.*?)]\\((.*?)\\)*";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(trimmed);
        if(matcher.matches()){
            return BlockType.IMAGE;
        }else{
            return BlockType.PARAGRAPH;
        }
    }

    BlockType getListItemType(String s){
        String trimmed = s.strip();
        if(trimmed.startsWith("- ")){
            return BlockType.LIST_ITEM;
        }else{
            return BlockType.PARAGRAPH;
        }
    }

    public void debugBlocks() {
        for (Block block : blocks) {
            System.out.println(block);
        }
    }

    public List<Block> getBlocks() {
        return blocks;
    }

}