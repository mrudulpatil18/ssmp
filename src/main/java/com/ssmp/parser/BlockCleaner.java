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
        return new Block(b.type(), newContent, b.language());
    }

    String handleHeading(Block b) {
        String trimmed = b.content().stripLeading();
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
        String[] lines = b.content().split("\n", -1);
        StringBuilder cleaned = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            String trimmed = lines[i].stripLeading();
            if (trimmed.startsWith("> ")) {
                cleaned.append(trimmed.substring(2));
            } else if (trimmed.startsWith(">")) {
                cleaned.append(trimmed.substring(1));
            } else {
                cleaned.append(trimmed);
            }
            if (i < lines.length - 1) {
                cleaned.append('\n');
            }
        }
        return cleaned.toString();
    }

    String handleImage(Block b) {
        return b.content().strip().substring(1);
    }

    String handleListItem(Block b) {
        String s = b.content().strip();
        if (s.startsWith("- ")) {
            return s.substring(2);
        }
        return s.startsWith("-") ? s.substring(1).stripLeading() : s;
    }
}
