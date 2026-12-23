package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class QuoteTest {

    @Test
    void quoteReturnsCorrectMarkdownForSingleText() {
        Quote quote = new Quote(new Text("Hello world"));
        assertEquals("> Hello world", quote.toMarkdown());
    }

    @Test
    void quoteSupportsBoldText() {
        Quote quote = new Quote(new Text.Bold("Important"));
        assertEquals("> **Important**", quote.toMarkdown());
    }

    @Test
    void quoteSupportsItalicText() {
        Quote quote = new Quote(new Text.Italic("Important"));
        assertEquals("> *Important*", quote.toMarkdown());
    }

    @Test
    void quoteSupportsStrikethroughText() {
        Quote quote = new Quote(new Text.Strikethrough("Deleted"));
        assertEquals("> ~~Deleted~~", quote.toMarkdown());
    }

    @Test
    void quoteSupportsInlineCode() {
        Quote quote = new Quote(new Text.Code("System.out.println()"));
        assertEquals("> `System.out.println()`", quote.toMarkdown());
    }

    @Test
    void quoteSupportsMultipleElements() {
        Quote quote = new Quote(
                new Text("Hello "),
                new Text.Bold("world"),
                new Text("!")
        );
        assertEquals("> Hello \n> **world**\n> !", quote.toMarkdown());
    }

    @Test
    void quoteSupportsDifferentFormattingElements() {
        Quote quote = new Quote(
                new Text.Bold("Bold"),
                new Text(" "),
                new Text.Italic("italic"),
                new Text(" "),
                new Text.Strikethrough("strikethrough"),
                new Text(" "),
                new Text.Code("code")
        );
        assertEquals(
                "> **Bold**\n>  \n> *italic*\n>  \n> ~~strikethrough~~\n>  \n> `code`",
                quote.toMarkdown()
        );
    }

    @Test
    void quoteSupportsMultilineText() {
        Quote quote = new Quote(
                new Text("First line\nSecond line\nThird line")
        );
        assertEquals(
                "> First line\n> Second line\n> Third line",
                quote.toMarkdown()
        );
    }

    @Test
    void quoteSupportsMultilineTextBetweenElements() {
        Quote quote = new Quote(
                new Text("First line\nSecond line"),
                new Text.Bold("Third line")
        );
        assertEquals(
                "> First line\n> Second line\n> **Third line**",
                quote.toMarkdown()
        );
    }

    @Test
    void quotePreservesEmptyLines() {
        Quote quote = new Quote(
                new Text("First line\n\nThird line")
        );
        assertEquals(
                "> First line\n> \n> Third line",
                quote.toMarkdown()
        );
    }

    @Test
    void quoteSupportsEmptyText() {
        Quote quote = new Quote(new Text(""));
        assertEquals("> ", quote.toMarkdown());
    }

    @Test
    void emptyQuoteIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Quote()
        );
    }

    @Test
    void constructorRejectsNullArray() {
        assertThrows(
                NullPointerException.class,
                () -> new Quote((Element[]) null)
        );
    }

    @Test
    void constructorRejectsNullElement() {
        assertThrows(
                NullPointerException.class,
                () -> new Quote(
                        new Text("Hello"),
                        null
                )
        );
    }

    @Test
    void equalQuotesAreEqual() {
        Quote first = new Quote(
                new Text("Hello "),
                new Text.Bold("world")
        );
        Quote second = new Quote(
                new Text("Hello "),
                new Text.Bold("world")
        );
        assertEquals(first, second);
    }

    @Test
    void quotesWithDifferentElementsAreNotEqual() {
        Quote first = new Quote(new Text("Hello"));
        Quote second = new Quote(new Text("World"));
        assertNotEquals(first, second);
    }

    @Test
    void quotesWithDifferentElementTypesAreNotEqual() {
        Quote first = new Quote(new Text("Hello"));
        Quote second = new Quote(new Text.Bold("Hello"));
        assertNotEquals(first, second);
    }

    @Test
    void quotesWithDifferentElementOrderAreNotEqual() {
        Quote first = new Quote(
                new Text("Hello"),
                new Text.Bold("world")
        );
        Quote second = new Quote(
                new Text.Bold("world"),
                new Text("Hello")
        );
        assertNotEquals(first, second);
    }

    @Test
    void equalQuotesHaveSameHashCode() {
        Quote first = new Quote(
                new Text("Hello"),
                new Text.Bold("world")
        );
        Quote second = new Quote(
                new Text("Hello"),
                new Text.Bold("world")
        );
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void changesToOriginalArrayDoNotAffectQuote() {
        Element[] elements = {
                new Text("Original"),
                new Text.Bold("Text")
        };
        Quote quote = new Quote(elements);
        elements[0] = new Text("Changed");
        assertEquals(
                "> Original\n> **Text**",
                quote.toMarkdown()
        );
    }

    @Test
    void toStringReturnsMarkdown() {
        Quote quote = new Quote(new Text("Hello"));
        assertEquals("> Hello", quote.toString());
    }
}