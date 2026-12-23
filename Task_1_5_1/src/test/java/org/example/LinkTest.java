package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LinkTest {
    @Test
    void linkReturnsCorrectMarkdownForSimpleText() {
        Link link = new Link("https://google.com", "Google");
        assertEquals(
                "[Google](https://google.com)",
                link.toMarkdown()
        );
    }

    @Test
    void linkSupportsEmptyText() {
        Link link = new Link("https://example.com", "");
        assertEquals(
                "[](https://example.com)",
                link.toMarkdown()
        );
    }

    @Test
    void linkSupportsTextWithSpaces() {
        Link link = new Link(
                "https://example.com",
                "Visit Example"
        );
        assertEquals(
                "[Visit Example](https://example.com)",
                link.toMarkdown()
        );
    }

    @Test
    void linkSupportsDifferentFormattingElements() {
        assertEquals(
                "[**Important**](https://example.com)",
                new Link(
                        "https://example.com",
                        new Text.Bold("Important")
                ).toMarkdown()
        );
        assertEquals(
                "[*Important*](https://example.com)",
                new Link(
                        "https://example.com",
                        new Text.Italic("Important")
                ).toMarkdown()
        );
        assertEquals(
                "[~~Deleted~~](https://example.com)",
                new Link(
                        "https://example.com",
                        new Text.Strikethrough("Deleted")
                ).toMarkdown()
        );
    }

    @Test
    void linkSupportsInlineCode() {
        Link link = new Link(
                "https://example.com",
                new Text.Code("System.out.println()")
        );

        assertEquals(
                "[`System.out.println()`](https://example.com)",
                link.toMarkdown()
        );
    }

    @Test
    void linkSupportsMultipleElements() {
        Link link = new Link(
                "https://example.com",
                new Text("Visit "),
                new Text.Bold("Example"),
                new Text("!")
        );
        assertEquals(
                "[Visit **Example**!](https://example.com)",
                link.toMarkdown()
        );
    }

    @Test
    void linkSupportsMultilineText() {
        Link link = new Link(
                "https://example.com",
                new Text("First line\nSecond line")
        );
        assertEquals(
                "[First line\nSecond line](https://example.com)",
                link.toMarkdown()
        );
    }

    @Test
    void linkSupportsUrlWithPathAndQueryParameters() {
        Link link = new Link(
                "https://example.com/search?q=java&page=2",
                "Search"
        );
        assertEquals(
                "[Search](https://example.com/search?q=java&page=2)",
                link.toMarkdown()
        );
    }

    @Test
    void linkSupportsRelativeUrl() {
        Link link = new Link(
                "/docs/guide",
                "Documentation"
        );
        assertEquals(
                "[Documentation](/docs/guide)",
                link.toMarkdown()
        );
    }

    @Test
    void linkSupportsUrlWithFragment() {
        Link link = new Link(
                "https://example.com/docs#installation",
                "Installation"
        );
        assertEquals(
                "[Installation](https://example.com/docs#installation)",
                link.toMarkdown()
        );
    }

    @Test
    void constructorRejectsNullUrlInStringConstructor() {
        assertThrows(
                NullPointerException.class,
                () -> new Link(null, "Google")
        );
    }

    @Test
    void constructorRejectsNullText() {
        assertThrows(
                NullPointerException.class,
                () -> new Link("https://example.com", (String) null)
        );
    }

    @Test
    void constructorRejectsEmptyUrl() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Link("", "Google")
        );
    }

    @Test
    void constructorRejectsNullUrlInElementsConstructor() {
        assertThrows(
                NullPointerException.class,
                () -> new Link(null, new Text("Google"))
        );
    }

    @Test
    void constructorRejectsNullElementsArray() {
        assertThrows(
                NullPointerException.class,
                () -> new Link(
                        "https://example.com",
                        (Element[]) null
                )
        );
    }

    @Test
    void constructorRejectsEmptyElementsArray() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Link("https://example.com")
        );
    }

    @Test
    void constructorRejectsNullElementInsideArray() {
        assertThrows(
                NullPointerException.class,
                () -> new Link(
                        "https://example.com",
                        new Text("Google"),
                        null
                )
        );
    }

    @Test
    void constructorAcceptsEmptyTextElement() {
        Link link = new Link(
                "https://example.com",
                new Text("")
        );
        assertEquals(
                "[](https://example.com)",
                link.toMarkdown()
        );
    }

    @Test
    void equalLinksAreEqual() {
        Link first = new Link(
                "https://example.com",
                new Text("Visit "),
                new Text.Bold("Example")
        );
        Link second = new Link(
                "https://example.com",
                new Text("Visit "),
                new Text.Bold("Example")
        );
        assertEquals(first, second);
    }

    @Test
    void linksWithDifferentUrlsAreNotEqual() {
        Link first = new Link("https://google.com", "Search");
        Link second = new Link("https://example.com", "Search");
        assertNotEquals(first, second);
    }

    @Test
    void linksWithDifferentTextsAreNotEqual() {
        Link first = new Link("https://example.com", "First");
        Link second = new Link("https://example.com", "Second");
        assertNotEquals(first, second);
    }

    @Test
    void linksWithDifferentElementTypesAreNotEqual() {
        Link first = new Link(
                "https://example.com",
                new Text("Example")
        );
        Link second = new Link(
                "https://example.com",
                new Text.Bold("Example")
        );
        assertNotEquals(first, second);
    }

    @Test
    void linksWithDifferentElementOrdersAreNotEqual() {
        Link first = new Link(
                "https://example.com",
                new Text("Hello"),
                new Text.Bold("World")
        );
        Link second = new Link(
                "https://example.com",
                new Text.Bold("World"),
                new Text("Hello")
        );
        assertNotEquals(first, second);
    }

    @Test
    void linkIsNotEqualToNull() {
        Link link = new Link("https://example.com", "Example");
        assertNotEquals(null, link);
    }

    @Test
    void linkIsNotEqualToObjectOfAnotherType() {
        Link link = new Link("https://example.com", "Example");
        assertNotEquals("Example", link);
    }

    @Test
    void equalLinksHaveSameHashCode() {
        Link first = new Link("https://example.com", "Example");
        Link second = new Link("https://example.com", "Example");
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void changesToOriginalArrayDoNotAffectLink() {
        Element[] elements = {
                new Text("Original"),
                new Text.Bold("Text")
        };
        Link link = new Link("https://example.com", elements);
        elements[0] = new Text("Changed");
        assertEquals(
                "[Original**Text**](https://example.com)",
                link.toMarkdown()
        );
    }

    @Test
    void toStringReturnsMarkdown() {
        Link link = new Link("https://example.com", "Example");
        assertEquals(
                "[Example](https://example.com)",
                link.toString()
        );
    }
}