package com.ssmp;

public enum HtmlTag {
    EM("em"),
    STRONG("strong"),
    CODE("code");

    private final String tag;

    HtmlTag(String tag) {
        this.tag = tag;
    }

    public String open() {
        return "<" + tag + ">";
    }

    public String close() {
        return "</" + tag + ">";
    }
}
