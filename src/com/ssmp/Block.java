package com.ssmp;

public record Block(BlockType type, String content) {
    @Override
    public final String toString() {
        return "{\n\tBlockType: " + this.type + ",\n\tContent: " + this.content + " \n}";
    }
}
