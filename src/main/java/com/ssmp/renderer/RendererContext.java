package com.ssmp.renderer;

import com.ssmp.enums.HtmlTag;

import java.util.Map;

public class RendererContext {
    private final StringBuilder html = new StringBuilder();

    public void openTag(HtmlTag tag, Map<String, String> attributes) {
        if (!tag.isEmpty()) {
            html.append("<").append(tag.getTagName());
            attributes.forEach((key, value) -> {
                html.append(" ").append(key).append("=\"").append(value).append("\"");
            });
            if(tag.isSelfClosing()) {
                html.append("/>");
            }else {
                html.append(">");
            }
        }
    }

    public void closeTag(HtmlTag tag) {
        if( !tag.isEmpty() && !tag.isSelfClosing()) {
            html.append("</").append(tag.getTagName()).append(">");
        }
    }

    public void text(String value) {
        html.append(escape(value));
    }

    public void appendHtml(String value) {
        html.append(value);
    }

    private String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public String getFormattedOutput() {
        return html.toString().replace("\n","<br>");
    }

}
