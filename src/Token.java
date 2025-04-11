public record Token(
        TokenType type,
        String value) {

            @Override
            public final String toString() {
                return "{\n\ttype: " + type() + ",\n" + "\tvalue: \"" + value() + "\"\n}";   
            }
};
