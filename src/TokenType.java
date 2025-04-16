// combined with tags / functions for simplicity and less overhead
public enum TokenType {
    BOLD,
    ITALIC,
    INLINE_CODE,
    TEXT,
    EOL,
    PARAGRAPH,// required for parsing
    EMPTY
}