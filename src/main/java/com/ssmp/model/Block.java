package com.ssmp.model;

import com.ssmp.enums.BlockType;

public record Block(BlockType type, String content, String language) {
    public Block(BlockType type, String content) {
        this(type, content, null);
    }

    @Override
    public String toString() {
        return "{\n\tBlockType: " + this.type
                + (this.language != null ? ",\n\tLanguage: " + this.language : "")
                + ",\n\tContent: " + this.content + " \n}";
    }
}
