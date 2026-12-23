package com.ssmp;

import com.ssmp.parser.MarkdownParser;
import com.ssmp.renderer.HTMLRenderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkdownParserTest {

    private String render(String markdown) {
        MarkdownParser parser = MarkdownParser.fromString(markdown);
        parser.generateParseTree();
        return new HTMLRenderer(parser.getBlockTrees()).renderHtml();
    }

    @Test
    void rendersCodeBlockWithLanguageAndRealNewlines() {
        String md = """
                ```java
                public static void main(String[] args) {
                    System.out.println("<hi>");
                }
                ```
                """;
        String html = render(md);
        assertEquals(
                "<section><pre class=\"language-java\"><code class=\"language-java\">"
                        + "public static void main(String[] args) {\n"
                        + "    System.out.println(\"&lt;hi&gt;\");\n"
                        + "}</code></pre></section>",
                html
        );
    }

    @Test
    void rendersCodeBlockWithoutLanguage() {
        String md = "```\nline 1\nline 2\n```";
        String html = render(md);
        assertEquals("<section><pre><code>line 1\nline 2</code></pre></section>", html);
    }

    @Test
    void handlesUnclosedInlineCodeAndLinks() {
        assertEquals("<section><p>`unclosed code</p></section>", render("`unclosed code"));
        assertEquals("<section><p>[unclosed link</p></section>", render("[unclosed link"));
        assertEquals("<section><p>[label](unclosed</p></section>", render("[label](unclosed"));
    }

    @Test
    void preservesLineImmediatelyAfterImage() {
        String md = "![Alt](pic.png)\nNext paragraph";
        String html = render(md);
        assertEquals(
                "<section><figure><img src=\"pic.png\" alt=\"Alt\" loading=\"lazy\" decoding=\"async\"/></figure>"
                        + "<p>Next paragraph</p></section>",
                html
        );
    }

    @Test
    void handlesEmptyAltTextImage() {
        String html = render("![](empty.png)");
        assertEquals(
                "<section><figure><img src=\"empty.png\" alt=\"\" loading=\"lazy\" decoding=\"async\"/></figure></section>",
                html
        );
    }

    @Test
    void capsDeepHeadingsAtH3ForTufteStyle() {
        String md = "# H1\n## H2\n### H3\n#### H4\n##### H5\n###### H6";
        String html = render(md);
        assertEquals(
                "<section><h1>H1</h1><h2>H2</h2><h3>H3</h3><h3>H4</h3><h3>H5</h3><h3>H6</h3></section>",
                html
        );
    }

    @Test
    void rendersDeterministicSequentialSidenoteIds() {
        String md = "First==note one== and second==note two==.";
        String html = render(md);
        assertTrue(html.contains("for=\"sn-1\""));
        assertTrue(html.contains("id=\"sn-1\""));
        assertTrue(html.contains("for=\"sn-2\""));
        assertTrue(html.contains("id=\"sn-2\""));
        assertFalse(html.contains("sn-" + "0"));
    }

    @Test
    void handlesQuotesContainingGreaterThanAndMultipleLines() {
        String md = "> First line with x > 0\n> Second line with **bold**";
        String html = render(md);
        assertEquals(
                "<section><blockquote><p>First line with x &gt; 0</p><p>Second line with <strong>bold</strong></p></blockquote></section>",
                html
        );
    }

    @Test
    void rendersUnorderedListsWithoutLeadingSpaces() {
        String md = "- Item 1\n- Item 2";
        String html = render(md);
        assertEquals("<section><ul><li>Item 1</li><li>Item 2</li></ul></section>", html);
    }

    @Test
    void joinsWrappedParagraphLinesWithSpaceAndSupportsExplicitBreak() {
        String md = "hello\nworld\n\nline one\\\nline two";
        String html = render(md);
        assertEquals("<section><p>hello world</p><p>line one<br>line two</p></section>", html);
    }

    @Test
    void escapesAttributeValuesAndBackslashEscapedChars() {
        String html = render("[a \"link\"](https://example.com/?a=1&b=2) and \\*not italic\\*");
        assertEquals(
                "<section><p><a href=\"https://example.com/?a=1&amp;b=2\">a \"link\"</a> and *not italic*</p></section>",
                html
        );
    }
}
