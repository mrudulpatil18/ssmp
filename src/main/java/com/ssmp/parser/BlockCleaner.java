package com.ssmp.parser;

import com.ssmp.model.Block;

public class BlockCleaner {
    Block cleanBlock(Block b) {

        String newContent = switch (b.type()) {
            case HEADING1, HEADING2, HEADING3, HEADING4, HEADING5, HEADING6 -> handleHeading(b);
            case QUOTE -> handleQuote(b);
            case IMAGE -> handleImage(b);
            case LIST_ITEM -> handleListItem(b);
            default -> b.content();
        };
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
        String[] lines = s.split(">");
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
            cleaned.append('‹');
        }
        return cleaned.toString();
    }

    String handleImage(Block b) {
        String trimmed = b.content().strip();
        return trimmed.substring(1);
    }

    String handleListItem(Block b) {
        String s = b.content().strip();
        return s.substring(1);
    }

}
