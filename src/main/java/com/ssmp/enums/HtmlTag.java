package com.ssmp.enums;

public enum HtmlTag {
    EM("em"),
    STRONG("strong"),
    CODE("code"),
    LINK("a"),

    PARAGRAPH("p"),
    HEADING1("h1"),
    HEADING2("h2"),
    HEADING3("h3"),
    HEADING4("h4"),
    HEADING5("h5"),
    HEADING6("h6"),
    CODE_BLOCK("code"),
    UNORDERED_LIST("ul"),
    LIST_ITEM("li"),
    QUOTE("blockquote"),
    IMAGE("img"),

    FIGURE("figure"),
    FIGCAPTION("figcaption"),
    SPAN("span"),
    LABEL("label"),
    INPUT("input"),
    SECTION("section"),
    PRE("pre"),
    EMPTY("");

    private final String tag;

    HtmlTag(String tag) {
        this.tag = tag;
    }

    public String getTagName() {
        return tag;
    }

    public boolean isSelfClosing() {
        return this==IMAGE;
    }

    public boolean isEmpty() {
        return this == EMPTY;
    }

//    public String open() {
//        if (tag == "code_block") {
//            return "<pre>" + "<code>";
//        }
//        if(this == EMPTY){
//            return "";
//        }
//        return "<" + tag + ">";
//    }
//
//    public String open(String urlLink){
//        if(this == LINK){
//            return "<a href=\"" + urlLink + "\">";
//        }
//        if(this == EMPTY){
//            return "";
//        }
//        return open();
//    }
//
//    public String close() {
//        if (tag.equals("code_block")) {
//            return "</code>" + "</pre>";
//        }
//        return "</" + tag + ">";
//    }
}
