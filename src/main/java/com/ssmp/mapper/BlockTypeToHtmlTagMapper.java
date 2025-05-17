package com.ssmp.mapper;

import com.ssmp.enums.BlockType;
import com.ssmp.enums.HtmlTag;

import java.util.EnumMap;
import java.util.Map;

public class BlockTypeToHtmlTagMapper {

    private static final Map<BlockType, HtmlTag> mapping = new EnumMap<>(BlockType.class);

    static {
        mapping.put(BlockType.PARAGRAPH, HtmlTag.PARAGRAPH);
        mapping.put(BlockType.HEADING1, HtmlTag.HEADING1);
        mapping.put(BlockType.HEADING2, HtmlTag.HEADING2);
        mapping.put(BlockType.HEADING3, HtmlTag.HEADING3);
        mapping.put(BlockType.HEADING4, HtmlTag.HEADING4);
        mapping.put(BlockType.HEADING5, HtmlTag.HEADING5);
        mapping.put(BlockType.HEADING6, HtmlTag.HEADING6);
        mapping.put(BlockType.CODE_BLOCK, HtmlTag.CODE_BLOCK);
        mapping.put(BlockType.QUOTE, HtmlTag.QUOTE);
        mapping.put(BlockType.IMAGE, HtmlTag.IMAGE);
    }

    public static HtmlTag getHtmlTag(BlockType blockType) {
        return mapping.get(blockType);
    }
}
