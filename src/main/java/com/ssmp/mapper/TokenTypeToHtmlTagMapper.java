package com.ssmp.mapper;

import com.ssmp.enums.HtmlTag;
import com.ssmp.enums.TokenType;

import java.util.EnumMap;
import java.util.Map;

public class TokenTypeToHtmlTagMapper {

    private static final Map<TokenType, HtmlTag> mapping = new EnumMap<>(TokenType.class);

    static {
        mapping.put(TokenType.BOLD, HtmlTag.STRONG);
        mapping.put(TokenType.ITALIC, HtmlTag.EM);
        mapping.put(TokenType.INLINE_CODE, HtmlTag.CODE);
        mapping.put(TokenType.LINK_TEXT_OPEN, HtmlTag.LINK);
        mapping.put(TokenType.LINK_TEXT_CLOSE, HtmlTag.LINK);
    }

    public static HtmlTag getHtmlTag(TokenType tokenType) {
        return mapping.getOrDefault(tokenType, null);    }
}
