package com.ssmp;

public class BlockCleaner {
    Block cleanBlock(Block b) {

        String newContent;

        switch (b.type()) {
            case HEADING1:
            case HEADING2:
            case HEADING3:
            case HEADING4:
            case HEADING5:
            case HEADING6:
                newContent = handleHeading(b);
                break;

            case QUOTE:
                newContent = handleQuote(b);
                break;

            case CODE_BLOCK:
            case PARAGRAPH:
            default:
                newContent = b.content();
                break;
        }

        return new Block(b.type(), newContent);
    }

    String handleHeading(Block b) {
        String s = b.content();
        String trimmed = s.stripLeading();
        int i = 0;
        while (i < trimmed.length() && trimmed.charAt(i) == '#') {
            i++;
        }

        if (i < trimmed.length() && trimmed.charAt(i) == ' ') {
            i++;
        }

        return trimmed.substring(i);
    }

    String handleQuote(Block b) {
        String s = b.content();
        String[] lines = s.split("\n");
        StringBuilder cleaned = new StringBuilder();
        for (String line : lines) {
            String trimmed = line.stripLeading();
            if (trimmed.startsWith("> ")) {
                cleaned.append(trimmed.substring(2));
            } else if (trimmed.startsWith(">")) {
                cleaned.append(trimmed.substring(1));
            } else {
                cleaned.append(trimmed);
            }
            cleaned.append('\n');
        }
        return cleaned.toString();
    }

}
