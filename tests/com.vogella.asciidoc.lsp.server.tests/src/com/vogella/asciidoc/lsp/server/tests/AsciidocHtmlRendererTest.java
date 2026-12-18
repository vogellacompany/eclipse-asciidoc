package com.vogella.asciidoc.lsp.server.tests;

import com.vogella.asciidoc.lsp.server.render.AsciidocHtmlRenderer;
import com.vogella.asciidoc.lsp.server.render.RenderOptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Path;
import java.nio.file.Files;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class AsciidocHtmlRendererTest {

    @TempDir
    Path tempDir;

    private static void writePng(Path target) throws Exception {
        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        img.setRGB(0, 0, 0xFF0000);
        ImageIO.write(img, "png", target.toFile());
    }

    @Test
    public void testHeadingsWithIds() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "== Hello World\n\n[[my-anchor]]\n== Heading 2";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<h2 id=\"_hello_world\">Hello World</h2>"));
        assertTrue(html.contains("<h2 id=\"my-anchor\">Heading 2</h2>"));
    }

    @Test
    public void testInlineFormatting() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "This is **bold**, __italic__, and `mono`.";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<strong>bold</strong>"));
        assertTrue(html.contains("<em>italic</em>"));
        assertTrue(html.contains("<code>mono</code>"));
    }

    @Test
    public void testLists() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "* Item 1\n* Item 2\n\n. One\n. Two";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<ul>\n<li>Item 1</li>\n<li>Item 2</li>\n</ul>"));
        assertTrue(html.contains("<ol>\n<li>One</li>\n<li>Two</li>\n</ol>"));
    }

    @Test
    public void testListWrapsContinuationLines() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "* Item 1\n* Item 2\nlong\nline\n* Item 3";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<ul>\n<li>Item 1</li>\n<li>Item 2 long line</li>\n<li>Item 3</li>\n</ul>"), html);
        assertEquals(1, countOccurrences(html, "<ul>"), html);
        assertFalse(html.contains("<p>long"), html);
    }

    @Test
    public void testListWrapsContinuationLinesInOrderedList() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = ". One\nwrapped part";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<ol>\n<li>One wrapped part</li>\n</ol>"), html);
    }

    @Test
    public void testListBreaksOnDifferentListKind() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "* Item 1\n. One";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<ul>\n<li>Item 1</li>\n</ul>"), html);
        assertTrue(html.contains("<ol>\n<li>One</li>\n</ol>"), html);
    }

    @Test
    public void testListContinuationAfterNestedList() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "* Item 1\n** Item 2\nwrapped";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<li>Item 1<ul>\n<li>Item 2 wrapped</li>\n</ul>\n</li>\n</ul>"), html);
    }

    @Test
    public void testParagraphKeepsListMarkerLiteral() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "long\nline\n* third long\nline";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<p>long\nline\n* third long\nline</p>"), html);
        assertFalse(html.contains("<ul>"), html);
    }

    @Test
    public void testListEndsAtEmptyLineThenParagraphKeepsMarker() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "* one long line\n* another\n\nlong\nline\n* third long\nline";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<ul>\n<li>one long line</li>\n<li>another</li>\n</ul>"), html);
        assertTrue(html.contains("<p>long\nline\n* third long\nline</p>"), html);
        assertEquals(1, countOccurrences(html, "<ul>"), html);
    }

    @Test
    public void testParagraphKeepsDescriptionListMarkerLiteral() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "intro\nterm:: definition";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<p>intro\nterm:: definition</p>"), html);
        assertFalse(html.contains("<dl>"), html);
    }

    @Test
    public void testBlockTitleEndsListInsteadOfWrapping() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "* Item 1\n.Title\nsome text";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<ul>\n<li>Item 1</li>\n</ul>"), html);
        assertFalse(html.contains("Item 1 .Title"), html);
    }

    @Test
    public void testBlockDelimiterEndsListInsteadOfWrapping() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "* Item 1\n----\ncode\n----";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<ul>\n<li>Item 1</li>\n</ul>"), html);
        assertFalse(html.contains("Item 1 ----"), html);
        assertTrue(html.contains("code"), html);
    }

    @Test
    public void testTableDelimiterEndsListInsteadOfWrapping() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "* Item 1\n|===\n|a|b\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<ul>\n<li>Item 1</li>\n</ul>"), html);
        assertTrue(html.contains("<table"), html);
    }

    private static int countOccurrences(String text, String needle) {
        int count = 0, idx = 0;
        while ((idx = text.indexOf(needle, idx)) >= 0) {
            count++;
            idx += needle.length();
        }
        return count;
    }

    @Test
    public void testPlantUmlBlockRendersSvg() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = ".Greeting\n[plantuml, greeting, svg]\n----\nAlice -> Bob: hello\n----";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<figure class=\"diagram\">"));
        assertTrue(html.contains("<svg"));
        assertFalse(html.contains("<?xml"));
        assertFalse(html.contains("Alice -&gt; Bob"));
        assertTrue(html.contains("<figcaption>Greeting</figcaption>"));
    }

    @Test
    public void testPlantUmlClassDiagramNeedsNoGraphviz() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[plantuml]\n----\n@startuml\nclass A\nclass B\nA --> B\n@enduml\n----";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<svg"));
        assertFalse(html.contains("Graphviz"));
    }

    @Test
    public void testMermaidBlockIsLeftForTheBrowser() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[mermaid]\n----\ngraph TD\n  A --> B\n----";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<pre class=\"mermaid\">graph TD\n  A --&gt; B</pre>"));
    }

    @Test
    public void testSourceBlock() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[source,java]\n----\nclass Test {}\n----";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<code class=\"language-java\">"));
        assertTrue(html.contains("class Test {}"));
    }

    @Test
    public void testAdmonitionParagraph() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "NOTE: some text";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<div class=\"admonition note\">"));
        assertTrue(html.contains("some text"));
    }

    @Test
    public void testTable() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[options=\"header\"]\n|===\n|Col 1|Col 2\n|Val 1|Val 2\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<th>Col 1</th>"));
        assertTrue(html.contains("<td>Val 1</td>"));
    }

    @Test
    public void testTableCellsOnSeparateLines() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[cols=\"1,3\"]\n|===\n|Step |Action\n\n|1\n|Open _Help_\n\n|2\n|Add site\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<tr><th>Step</th><th>Action</th></tr>"), html);
        assertTrue(html.contains("<tr><td>1</td><td>Open <em>Help</em></td></tr>"), html);
        assertTrue(html.contains("<tr><td>2</td><td>Add site</td></tr>"), html);
    }

    @Test
    public void testTableColumnCountFromFirstLine() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "|===\n|a |b |c\n|d\n|e\n|f\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<tr><td>a</td><td>b</td><td>c</td></tr>"), html);
        assertTrue(html.contains("<tr><td>d</td><td>e</td><td>f</td></tr>"), html);
    }

    @Test
    public void testTableKeepsTrailingEmptyCell() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[cols=\"3\"]\n|===\n|a |b |\n|c |d |e\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<tr><td>a</td><td>b</td><td></td></tr>"), html);
        assertTrue(html.contains("<tr><td>c</td><td>d</td><td>e</td></tr>"), html);
    }

    @Test
    public void testTableKeepsEmptyMiddleCell() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[cols=\"3\"]\n|===\n|a ||c\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<tr><td>a</td><td></td><td>c</td></tr>"), html);
    }

    @Test
    public void testTableKeepsEmptyFirstCell() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[cols=\"3\"]\n|===\n||b |c\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<tr><td></td><td>b</td><td>c</td></tr>"), html);
    }

    @Test
    public void testTableEmptyRowDoesNotShiftFollowingRow() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[cols=\"3\"]\n|===\n|a |b |c\n| | |\n|d |e |f\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<tr><td></td><td></td><td></td></tr>"), html);
        assertTrue(html.contains("<tr><td>d</td><td>e</td><td>f</td></tr>"), html);
    }

    @Test
    public void testTableLoneSeparatorLineIsEmptyCell() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[cols=\"1\"]\n|===\n|\n|a\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<tr><td></td></tr>"), html);
        assertTrue(html.contains("<tr><td>a</td></tr>"), html);
    }

    @Test
    public void testTableColsMultiplierAndNoHeader() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "[cols=\"2*\",options=\"noheader\"]\n|===\n|a\n\n|b\n|c |d\n|===";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertFalse(html.contains("<th>"), html);
        assertTrue(html.contains("<tr><td>a</td><td>b</td></tr>"), html);
        assertTrue(html.contains("<tr><td>c</td><td>d</td></tr>"), html);
    }

    @Test
    public void testImageInlined() throws Exception {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        img.setRGB(0, 0, 0xFF0000);
        Path imgPath = tempDir.resolve("test.png");
        ImageIO.write(img, "png", imgPath.toFile());

        String text = "image::test.png[]";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("data:image/png;base64,"));
    }

    @Test
    public void testImageFoundInImagesFolder() throws Exception {
        writePng(Files.createDirectories(tempDir.resolve("images")).resolve("test.png"));

        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String html = renderer.render("image::test.png[]", RenderOptions.simple(tempDir));
        assertTrue(html.contains("data:image/png;base64,"));
    }

    @Test
    public void testImageFoundInImgFolder() throws Exception {
        writePng(Files.createDirectories(tempDir.resolve("img")).resolve("test.png"));

        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String html = renderer.render("image::test.png[]", RenderOptions.simple(tempDir));
        assertTrue(html.contains("data:image/png;base64,"));
    }

    @Test
    public void testImagesdirWinsOverFallbackFolders() throws Exception {
        writePng(Files.createDirectories(tempDir.resolve("assets")).resolve("test.png"));
        Files.createDirectories(tempDir.resolve("images"));
        Files.writeString(tempDir.resolve("images/test.png"), "not a png");

        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String html = renderer.render(":imagesdir: assets\n\nimage::test.png[]", RenderOptions.simple(tempDir));
        assertTrue(html.contains("data:image/png;base64,"));
        assertFalse(html.contains("bm90IGE")); // base64 of "not a"
    }

    @Test
    public void testMissingImage() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "image::missing.png[]";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<span class=\"missing\">image not found: missing.png</span>"));
    }

    @Test
    public void testInclude() throws Exception {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        Path includePath = tempDir.resolve("included.adoc");
        Files.writeString(includePath, "Included text");

        String text = "include::included.adoc[]";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<p>Included text</p>"));
    }

    @Test
    public void testIncludeCycle() throws Exception {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        Path p1 = tempDir.resolve("cycle1.adoc");
        Path p2 = tempDir.resolve("cycle2.adoc");
        Files.writeString(p1, "include::cycle2.adoc[]");
        Files.writeString(p2, "include::cycle1.adoc[]");

        String text = "include::cycle1.adoc[]";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<p class=\"error\">include cycle or depth limit reached: cycle1.adoc</p>"));
    }

    @Test
    public void testXref() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "<<anchor>>";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<a href=\"#anchor\">anchor</a>"));
    }

    @Test
    public void testLink() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "link:target.adoc[text]";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<a href=\"file:///"));
        assertTrue(html.contains("text</a>"));
    }

    @Test
    public void testAttributeSubstitution() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = ":name: value\n\n{name}";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<p>value</p>"));
    }

    @Test
    public void testHtmlEscaping() {
        AsciidocHtmlRenderer renderer = new AsciidocHtmlRenderer();
        String text = "<script>alert('xss')</script>";
        String html = renderer.render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("&lt;script&gt;alert('xss')&lt;/script&gt;"));
    }

    @Test
    public void testTocAfterDocumentTitle() {
        String text = "= Doc\n:toc:\n\nIntro\n\n== First\n\n=== Nested\n\n==== Too deep\n\n== Second";
        String html = new AsciidocHtmlRenderer().render(text, RenderOptions.simple(tempDir));
        assertTrue(html.contains("<nav id=\"toc\" class=\"toc\">"), html);
        assertTrue(html.indexOf("<h1") < html.indexOf("<nav") && html.indexOf("<nav") < html.indexOf("<p>Intro"), html);
        assertTrue(html.contains("<ul>\n<li><a href=\"#_first\">First</a>\n<ul>\n<li><a href=\"#_nested\">Nested</a></li>\n</ul>\n</li>\n<li><a href=\"#_second\">Second</a></li>\n</ul>"), html);
        assertFalse(html.contains("href=\"#_too_deep\""), html);
        assertFalse(html.contains("<!--toc"), html);
    }

    @Test
    public void testNoTocWithoutAttribute() {
        String html = new AsciidocHtmlRenderer().render("= Doc\n\n== First", RenderOptions.simple(tempDir));
        assertFalse(html.contains("<nav"), html);
        assertFalse(html.contains("<!--toc"), html);
    }

    @Test
    public void testTocMacroTitleAndLevels() {
        String text = ":toc: macro\n:toc-title: Contents\n:toclevels: 3\n\n== First\n\ntoc::[]\n\n=== Nested\n\n==== Deep";
        String html = new AsciidocHtmlRenderer().render(text, RenderOptions.simple(tempDir));
        assertTrue(html.indexOf("<h2") < html.indexOf("<nav"), html);
        assertTrue(html.contains("<div id=\"toctitle\">Contents</div>"), html);
        assertTrue(html.contains("href=\"#_deep\""), html);
    }

    @Test
    public void testTocPreambleSkipsDiscreteAndBlockHeadings() {
        String text = "= Doc\n:toc: preamble\n\nIntro\n\n[discrete]\n== Floating\n\n== Real\n\n====\n== Inside\n====";
        String html = new AsciidocHtmlRenderer().render(text, RenderOptions.simple(tempDir));
        assertTrue(html.indexOf("<p>Intro") < html.indexOf("<nav"), html);
        assertTrue(html.contains("href=\"#_real\""), html);
        assertFalse(html.contains("href=\"#_floating\""), html);
        assertFalse(html.contains("href=\"#_inside\""), html);
    }

    @Test
    public void testUnsetToc() {
        String html = new AsciidocHtmlRenderer().render(":toc:\n:toc!:\n\n== First", RenderOptions.simple(tempDir));
        assertFalse(html.contains("<nav"), html);
        assertFalse(html.contains(":toc!:"), html);
    }
}
