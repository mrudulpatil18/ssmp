package com.ssmp.model;

import com.ssmp.enums.TokenType;

public record Token(
        TokenType type,
        String value) {

            public static Token of(TokenType type) {
                String val = switch (type) {
                    case BOLD -> "**";
                    case ITALIC -> "*";
                    case INLINE_CODE -> "`";
                    case LINK_TEXT_CLOSE -> "]";
                    case LINK_TEXT_OPEN -> "[";
                    case URL_OPEN -> "(";
                    case URL_CLOSE -> ")";
                    case SIDENOTE -> "==";
                    default -> null;
                };
                return new Token(type, val);
            }

            @Override
            public String toString() {
                return "{\n\ttype: " + type() + ",\n" + "\tvalue: \"" + value() + "\"\n}";   
            }
}
