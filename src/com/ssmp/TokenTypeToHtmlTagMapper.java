package com.ssmp;

import java.util.EnumMap;
import java.util.Map;

public class TokenTypeToHtmlTagMapper {

    private static final Map<TokenType, HtmlTag> mapping = new EnumMap<>(TokenType.class);

    static {
        mapping.put(TokenType.BOLD, HtmlTag.STRONG);
        mapping.put(TokenType.ITALIC, HtmlTag.EM);
        mapping.put(TokenType.INLINE_CODE, HtmlTag.CODE);
    }

    public static HtmlTag getHtmlTag(TokenType tokenType) {
        return mapping.get(tokenType);
    }
}
