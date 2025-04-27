package com.ssmp;

public enum HtmlTag {
    EM("em"),
    STRONG("strong"),
    CODE("code"),
    EMPTY(""),

    PARAGRAPH("p"),
    HEADING1("h1"),
    HEADING2("h2"),
    HEADING3("h3"),
    HEADING4("h4"),
    HEADING5("h5"),
    HEADING6("h6"),
    CODE_BLOCK("code"),
    // IMAGE("h1"),
    QUOTE("blockquote");

    private final String tag;

    HtmlTag(String tag) {
        this.tag = tag;
    }

    public String open() {
        if (tag == "code") {
            return "<pre>" + "<" + tag + ">";
        }
        return "<" + tag + ">";
    }

    public String close() {
        if (tag.equals("code")) {
            return "</" + tag + ">" + "</pre>";
        }
        return "</" + tag + ">";
    }
}
