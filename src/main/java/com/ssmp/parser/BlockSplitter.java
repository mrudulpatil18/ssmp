package com.ssmp.parser;

import com.ssmp.enums.BlockType;
import com.ssmp.model.Block;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BlockSplitter {
    private final Scanner scanner;
    private final List<Block> blocks = new ArrayList<>();

    // Constructor for file input
    public BlockSplitter(String fileName) {
        File file = new File(fileName);
        try {
            this.scanner = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("File not found: " + fileName, e);
        }
    }

    // Constructor for raw string input
    public BlockSplitter(String markdownText, boolean isRawText) {
        if (!isRawText) throw new IllegalArgumentException("Use this constructor only for raw string input");
        this.scanner = new Scanner(markdownText);
    }

    // Factory method for clarity
    public static BlockSplitter fromString(String markdownText) {
        return new BlockSplitter(markdownText, true);
    }

    public void generateBlocks() {
        StringBuilder block = new StringBuilder();
        BlockType currType = BlockType.PARAGRAPH;
        boolean isInCodeBlock = false;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            System.out.println("Parsing Line: " + line);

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
                    // Remove the special character concatenation
                    block.append(line.replace("```", ""));
                    isInCodeBlock = true;
                }
                continue;
            }
            if (isInCodeBlock) {
                block.append(line).append('\n');
                continue;
            }

            if (line.isBlank() || currType == BlockType.IMAGE) {
                if (!block.isEmpty()) {
                    blocks.add(new Block(currType, block.toString()));
                    block.setLength(0);
                    currType = BlockType.PARAGRAPH;
                }
                continue;
            }

            String trimmed = line.stripTrailing();
            if (!trimmed.isEmpty() && trimmed.charAt(trimmed.length() - 1) == '\\') {
                line = trimmed.substring(0, trimmed.length() - 1).concat("\n");
            }

            if (block.isEmpty()) {
                char c = line.stripLeading().charAt(0);
                if (c == '#') {
                    currType = getHeadingType(line);
                } else if (c == '>') {
                    currType = getQuoteType(line);
                } else if (c == '!') {
                    currType = getImageType(line);
                } else if (c == '-') {
                    currType = getListItemType(line);
                } else {
                    currType = BlockType.PARAGRAPH;
                }
            }

            block.append(line);
        }

        if (!block.isEmpty()) {
            BlockType type = isInCodeBlock ? BlockType.CODE_BLOCK : currType;
            blocks.add(new Block(type, block.toString()));
        }
    }

    private BlockType getHeadingType(String s) {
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

    private BlockType getQuoteType(String s) {
        String trimmed = s.stripLeading();
        return (trimmed.length() > 1 && trimmed.charAt(1) == ' ') ? BlockType.QUOTE : BlockType.PARAGRAPH;
    }

    private BlockType getImageType(String s) {
        String trimmed = s.strip();
        String regex = "!\\[(.*?)]\\((.*?)\\)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(trimmed);
        return matcher.matches() ? BlockType.IMAGE : BlockType.PARAGRAPH;
    }

    private BlockType getListItemType(String s) {
        String trimmed = s.strip();
        return trimmed.startsWith("- ") ? BlockType.LIST_ITEM : BlockType.PARAGRAPH;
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
