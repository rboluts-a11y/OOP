package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class HeadingTest {

    @Test
    void headingReturnsCorrectMarkdownForAllLevels() {
        assertEquals("# Title", new Heading("Title", 1).toMarkdown());
        assertEquals("## Title", new Heading("Title", 2).toMarkdown());
        assertEquals("### Title", new Heading("Title", 3).toMarkdown());
        assertEquals("#### Title", new Heading("Title", 4).toMarkdown());
        assertEquals("##### Title", new Heading("Title", 5).toMarkdown());
        assertEquals("###### Title", new Heading("Title", 6).toMarkdown());
    }

    @Test
    void headingSupportsSingleElement() {
        Heading heading = new Heading(
                new Text.Bold("Important"),
                2
        );
        assertEquals("## **Important**", heading.toMarkdown());
    }

    @Test
    void headingSupportsMultipleElements() {
        Heading heading = new Heading(
                2,
                new Text("Hello "),
                new Text.Bold("world"),
                new Text("!")
        );
        assertEquals("## Hello **world**!", heading.toMarkdown());
    }

    @Test
    void headingSupportsDifferentFormattingElements() {
        Heading heading = new Heading(
                1,
                new Text.Bold("Bold"),
                new Text(" "),
                new Text.Italic("italic"),
                new Text(" "),
                new Text.Strikethrough("strikethrough"),
                new Text(" "),
                new Text.Code("code")
        );
        assertEquals(
                "# **Bold** *italic* ~~strikethrough~~ `code`",
                heading.toMarkdown()
        );
    }

    @Test
    void constructorRejectsNullString() {
        assertThrows(
                NullPointerException.class,
                () -> new Heading((String) null, 1)
        );
    }

    @Test
    void constructorRejectsNullElement() {
        assertThrows(
                NullPointerException.class,
                () -> new Heading((Element) null, 1)
        );
    }

    @Test
    void constructorRejectsNullElementsArray() {
        assertThrows(
                NullPointerException.class,
                () -> new Heading(1, (Element[]) null)
        );
    }

    @Test
    void constructorRejectsNullElementInsideArray() {
        assertThrows(
                NullPointerException.class,
                () -> new Heading(
                        1,
                        new Text("Title"),
                        null
                )
        );
    }

    @Test
    void constructorRejectsEmptyElementsArray() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Heading(1)
        );
    }

    @Test
    void constructorRejectsLevelBelowOne() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Heading("Title", 0)
        );
    }

    @Test
    void constructorRejectsLevelAboveSix() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Heading("Title", 7)
        );
    }

    @Test
    void equalHeadingsAreEqual() {
        Heading first = new Heading(
                2,
                new Text("Hello "),
                new Text.Bold("world")
        );
        Heading second = new Heading(
                2,
                new Text("Hello "),
                new Text.Bold("world")
        );
        assertEquals(first, second);
    }

    @Test
    void headingsWithDifferentLevelsAreNotEqual() {
        Heading first = new Heading("Title", 1);
        Heading second = new Heading("Title", 2);
        assertNotEquals(first, second);
    }

    @Test
    void headingsWithDifferentElementsAreNotEqual() {
        Heading first = new Heading("First", 1);
        Heading second = new Heading("Second", 1);
        assertNotEquals(first, second);
    }

    @Test
    void headingsWithDifferentElementTypesAreNotEqual() {
        Heading first = new Heading(new Text("Hello"), 1);
        Heading second = new Heading(new Text.Bold("Hello"), 1);
        assertNotEquals(first, second);
    }

    @Test
    void equalHeadingsHaveSameHashCode() {
        Heading first = new Heading("Title", 2);
        Heading second = new Heading("Title", 2);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void changesToOriginalArrayDoNotAffectHeading() {
        Element[] elements = {
                new Text("Original")
        };
        Heading heading = new Heading(1, elements);
        elements[0] = new Text("Changed");
        assertEquals("# Original", heading.toMarkdown());
    }

    @Test
    void toStringReturnsMarkdown() {
        Heading heading = new Heading("Title", 3);
        assertEquals("### Title", heading.toString());
    }
}