package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TextTest {
    @Test
    void plainTextReturnsOriginalContent() {
        Text text = new Text("Hello");
        assertEquals("Hello", text.toMarkdown());
    }

    @Test
    void formattingClassesReturnCorrectMarkdown() {
        assertEquals("**Hello**", new Text.Bold("Hello").toMarkdown());
        assertEquals("*Hello*", new Text.Italic("Hello").toMarkdown());
        assertEquals("~~Hello~~", new Text.Strikethrough("Hello").toMarkdown());
        assertEquals("`Hello`", new Text.Code("Hello").toMarkdown());
    }

    @Test
    void toStringReturnsMarkdown() {
        Element text = new Text.Bold("Hello");
        assertEquals("**Hello**", text.toString());
    }

    @Test
    void equalTextsAreEqual() {
        assertEquals(new Text("Hello"), new Text("Hello"));
        assertEquals(new Text.Bold("Hello"), new Text.Bold("Hello"));
    }

    @Test
    void differentTextsAreNotEqual() {
        assertNotEquals(new Text("Hello"), new Text("World"));
        assertNotEquals(new Text.Bold("Hello"), new Text.Italic("Hello"));
        assertNotEquals(new Text.Bold("Hello"), new Text("Hello"));
    }

    @Test
    void equalTextsHaveSameHashCode() {
        Text first = new Text.Bold("Hello");
        Text second = new Text.Bold("Hello");
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void constructorRejectsNull() {
        assertThrows(NullPointerException.class, () -> new Text(null));
        assertThrows(NullPointerException.class, () -> new Text.Bold(null));
    }

    @Test
    void plainTextWithMarkdownSyntaxIsNotEqualToFormattedText() {
        Text plainText = new Text("**Hello**");
        Text boldText = new Text.Bold("Hello");
        assertEquals(plainText.toMarkdown(), boldText.toMarkdown());
        assertNotEquals(plainText, boldText);
    }
}