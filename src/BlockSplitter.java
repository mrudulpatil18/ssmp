import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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
        String block = "";
        BlockType type = BlockType.PARAGRAPH;
        while (fileScanner.hasNext()) {
            String line = fileScanner.nextLine();
            System.out.println("Parsing Line: " + line);
            if (line.isBlank()) {
                if (block.length() > 0) {
                    this.blocks.add(new Block(type, block));
                    block = "";
                    type = BlockType.PARAGRAPH;
                }
                continue;
            }

            char c = getFirstNonEmpty(line);
            if (c == '#') {
                type = getHeadingType(line);
                block += handleHeading(line);
            }
            else {
                block += line;
            }
        }
        if (block.length() > 0) {
            this.blocks.add(new Block(type, block));
        }
    }

    char getFirstNonEmpty(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == ' ') {
                continue;
            } else {
                return s.charAt(i);
            }
        }
        return 's';
    }

    // find better way
    BlockType getHeadingType(String s) {
        String trimmed = s.stripLeading();

        int hashCount = 0;
        while (hashCount < trimmed.length() && trimmed.charAt(hashCount) == '#') {
            hashCount++;
        }

        if (hashCount == 0)
            return BlockType.PARAGRAPH;
        if (hashCount > 6)
            return BlockType.PARAGRAPH;
        if (hashCount < trimmed.length() && trimmed.charAt(hashCount) != ' ') {
            return BlockType.PARAGRAPH;
        }
        return BlockType.valueOf("HEADING" + hashCount);
    }

    String handleHeading(String s) {
        String trimmed = s.stripLeading();
        int i = 0;
        while (i < trimmed.length() && trimmed.charAt(i) == '#') {
            i++;
        }

        if (i < trimmed.length() && trimmed.charAt(i) == ' ') {
            i++;
        } else {
            i = 0;
        }

        return trimmed.substring(i);
    }

    public void debugBlocks() {
        for (Block block : blocks) {
            System.out.println(block);
        }
    }

}