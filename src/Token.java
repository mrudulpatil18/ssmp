public record Token(
        TokenType type,
        String value) {

            public Token(TokenType type){
                this(type, null);
            }

            @Override
            public final String toString() {
                return "{\n\ttype: " + type() + ",\n" + "\tvalue: \"" + value() + "\"\n}";   
            }
};
