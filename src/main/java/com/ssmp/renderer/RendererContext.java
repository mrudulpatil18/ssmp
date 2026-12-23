package com.ssmp.renderer;

import com.ssmp.enums.HtmlTag;

import java.util.Map;

public class RendererContext {
    private final StringBuilder html = new StringBuilder();
    private final int[] sidenoteCounter;
    private final boolean preserveNewlines;
    private int preformattedDepth = 0;

    public RendererContext() {
        this(new int[]{0}, false);
    }

    private RendererContext(int[] sidenoteCounter, boolean preserveNewlines) {
        this.sidenoteCounter = sidenoteCounter;
        this.preserveNewlines = preserveNewlines;
    }

    public RendererContext createRawNewlineChild() {
        return new RendererContext(this.sidenoteCounter, true);
    }

    public String nextSidenoteId() {
        return "sn-" + (++sidenoteCounter[0]);
    }

    public void enterPreformatted() {
        preformattedDepth++;
    }

    public void exitPreformatted() {
        if (preformattedDepth > 0) {
            preformattedDepth--;
        }
    }

    public void openTag(HtmlTag tag, Map<String, String> attributes) {
        if (!tag.isEmpty()) {
            html.append("<").append(tag.getTagName());
            attributes.forEach((key, value) -> {
                html.append(" ").append(key).append("=\"").append(escapeAttribute(value)).append("\"");
            });
            if (tag.isSelfClosing()) {
                html.append("/>");
            } else {
                html.append(">");
            }
        }
    }

    public void closeTag(HtmlTag tag) {
        if (!tag.isEmpty() && !tag.isSelfClosing()) {
            html.append("</").append(tag.getTagName()).append(">");
        }
    }

    public void text(String value) {
        String escaped = escapeText(value);
        if (preformattedDepth == 0 && !preserveNewlines) {
            escaped = escaped.replace("\n", "<br>");
        }
        html.append(escaped);
    }

    public void appendHtml(String value) {
        html.append(value);
    }

    private String escapeText(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private String escapeAttribute(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public String getFormattedOutput() {
        return html.toString();
    }
}
