package com.ssmp;

public record Token(
        TokenType type,
        String value) {

            public static Token of(TokenType type) {
                String val = switch (type) {
                    case BOLD -> "**";
                    case ITALIC -> "*";
                    case INLINE_CODE -> "`";
                    default -> null;
                };
                return new Token(type, val);
            }

            @Override
            public final String toString() {
                return "{\n\ttype: " + type() + ",\n" + "\tvalue: \"" + value() + "\"\n}";   
            }
};
