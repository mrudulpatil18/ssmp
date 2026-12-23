package com.ssmp.parser;

import com.ssmp.enums.BlockType;
import com.ssmp.model.Block;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BlockSplitter {
    private static final Pattern IMAGE_PATTERN = Pattern.compile("!\\[(.*?)]\\((.*?)\\)");

    private final Scanner scanner;
    private final List<Block> blocks = new ArrayList<>();

    // Constructor for file input
    public BlockSplitter(String fileName) {
        File file = new File(fileName);
        try {
            this.scanner = new Scanner(file, StandardCharsets.UTF_8.name());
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
        String currLanguage = null;
        boolean isInCodeBlock = false;

        try {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                if (line.strip().startsWith("```")) {
                    if (isInCodeBlock) {
                        // end of code block
                        blocks.add(new Block(BlockType.CODE_BLOCK, stripSingleTrailingNewline(block.toString()), currLanguage));
                        block.setLength(0);
                        currType = BlockType.PARAGRAPH;
                        currLanguage = null;
                        isInCodeBlock = false;
                    } else {
                        // start of code block
                        flushBlock(block, currType, currLanguage);
                        String lang = line.strip().substring(3).strip();
                        currLanguage = lang.isEmpty() ? null : lang;
                        currType = BlockType.CODE_BLOCK;
                        isInCodeBlock = true;
                    }
                    continue;
                }

                if (isInCodeBlock) {
                    block.append(line).append('\n');
                    continue;
                }

                if (line.isBlank()) {
                    flushBlock(block, currType, currLanguage);
                    currType = BlockType.PARAGRAPH;
                    currLanguage = null;
                    continue;
                }

                String leadingStripped = line.stripLeading();
                if (leadingStripped.isEmpty()) {
                    continue;
                }

                BlockType lineType = detectLineType(line, leadingStripped.charAt(0));

                // Images are always standalone single-line blocks
                if (lineType == BlockType.IMAGE) {
                    flushBlock(block, currType, currLanguage);
                    blocks.add(new Block(BlockType.IMAGE, line.strip()));
                    currType = BlockType.PARAGRAPH;
                    currLanguage = null;
                    continue;
                }

                // Start a new block when a new list item, heading, or line after a heading begins
                if (!block.isEmpty() && (lineType == BlockType.LIST_ITEM || isHeading(lineType) || isHeading(currType))) {
                    flushBlock(block, currType, currLanguage);
                }

                String trailingTrimmed = line.stripTrailing();
                if (!trailingTrimmed.isEmpty() && trailingTrimmed.charAt(trailingTrimmed.length() - 1) == '\\') {
                    line = trailingTrimmed.substring(0, trailingTrimmed.length() - 1) + "\n";
                }

                if (block.isEmpty()) {
                    currType = lineType;
                } else if (currType == BlockType.QUOTE) {
                    if (block.charAt(block.length() - 1) != '\n') {
                        block.append('\n');
                    }
                } else if (block.charAt(block.length() - 1) != '\n') {
                    block.append(' ');
                }

                block.append(line);
            }

            if (!block.isEmpty()) {
                BlockType type = isInCodeBlock ? BlockType.CODE_BLOCK : currType;
                String content = isInCodeBlock ? stripSingleTrailingNewline(block.toString()) : block.toString();
                blocks.add(new Block(type, content, isInCodeBlock ? currLanguage : null));
            }
        } finally {
            scanner.close();
        }
    }

    private void flushBlock(StringBuilder block, BlockType type, String language) {
        if (!block.isEmpty()) {
            blocks.add(new Block(type, block.toString(), language));
            block.setLength(0);
        }
    }

    private String stripSingleTrailingNewline(String content) {
        if (content.endsWith("\n")) {
            return content.substring(0, content.length() - 1);
        }
        return content;
    }

    private BlockType detectLineType(String line, char firstChar) {
        return switch (firstChar) {
            case '#' -> getHeadingType(line);
            case '>' -> getQuoteType(line);
            case '!' -> getImageType(line);
            case '-' -> getListItemType(line);
            default -> BlockType.PARAGRAPH;
        };
    }

    private boolean isHeading(BlockType type) {
        return switch (type) {
            case HEADING1, HEADING2, HEADING3, HEADING4, HEADING5, HEADING6 -> true;
            default -> false;
        };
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
        Matcher matcher = IMAGE_PATTERN.matcher(s.strip());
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
