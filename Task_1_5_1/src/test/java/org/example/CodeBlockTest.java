package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CodeBlockTest {

    @Test
    void codeBlockWithLanguage() {
        CodeBlock codeBlock = new CodeBlock(
                "System.out.println(\"Hello\");",
                "java"
        );
        assertEquals(
                "```java\nSystem.out.println(\"Hello\");\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithoutLanguage() {
        CodeBlock codeBlock = new CodeBlock("some code", "");
        assertEquals(
                "```\nsome code\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithMultilineContent() {
        String content = "int x = 10;\nint y = 20;\nSystem.out.println(x + y);";
        CodeBlock codeBlock = new CodeBlock(content, "java");
        assertEquals(
                "```java\n"
                        + "int x = 10;\n"
                        + "int y = 20;\n"
                        + "System.out.println(x + y);\n"
                        + "```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithoutTrailingNewlineAddsOne() {
        CodeBlock codeBlock = new CodeBlock("code", "java");
        assertEquals(
                "```java\ncode\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithOneTrailingNewlineDoesNotAddAnother() {
        CodeBlock codeBlock = new CodeBlock("code\n", "java");
        assertEquals(
                "```java\ncode\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithTwoTrailingNewlinesPreservesBoth() {
        CodeBlock codeBlock = new CodeBlock("code\n\n", "java");
        assertEquals(
                "```java\ncode\n\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithSeveralTrailingNewlinesPreservesAll() {
        CodeBlock codeBlock = new CodeBlock("code\n\n\n\n\n", "java");
        assertEquals(
                "```java\ncode\n\n\n\n\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithOnlyNewlinesPreservesAll() {
        CodeBlock codeBlock = new CodeBlock("\n\n\n", "java");
        assertEquals(
                "```java\n\n\n\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void emptyCodeBlockIsAllowed() {
        CodeBlock codeBlock = new CodeBlock("", "java");
        assertEquals(
                "```java\n\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void emptyCodeBlockWithoutLanguageIsAllowed() {
        CodeBlock codeBlock = new CodeBlock("", "");
        assertEquals(
                "```\n\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithoutBackticksUsesThreeBackticks() {
        CodeBlock codeBlock = new CodeBlock("some code", "java");
        assertEquals(
                "```java\nsome code\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithOneBacktickUsesThreeBackticks() {
        CodeBlock codeBlock = new CodeBlock("String s = `;", "java");
        assertEquals(
                "```java\nString s = `;\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithTwoConsecutiveBackticksUsesThreeBackticks() {
        CodeBlock codeBlock = new CodeBlock("String s = ``;", "java");
        assertEquals(
                "```java\nString s = ``;\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithThreeConsecutiveBackticksUsesFourBackticks() {
        CodeBlock codeBlock = new CodeBlock("String s = ```;", "java");
        assertEquals(
                "````java\nString s = ```;\n````",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithFourConsecutiveBackticksUsesFiveBackticks() {
        CodeBlock codeBlock = new CodeBlock("String s = ````;", "java");
        assertEquals(
                "`````java\nString s = ````;\n`````",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithFiveConsecutiveBackticksUsesSixBackticks() {
        CodeBlock codeBlock = new CodeBlock("String s = `````;", "java");
        assertEquals(
                "``````java\nString s = `````;\n``````",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithLongSequenceOfBackticksUsesLongerFence() {
        CodeBlock codeBlock = new CodeBlock("``````````", "text");
        assertEquals(
                "```````````text\n``````````\n```````````",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithSeveralSeparateBacktickSequencesUsesLongestSequence() {
        CodeBlock codeBlock = new CodeBlock("` first `` second ```` third ```", "text");
        assertEquals(
                "`````text\n` first `` second ```` third ```\n`````",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithBackticksOnDifferentLinesUsesLongestSequence() {
        String content = "first ```\nsecond ````\nthird ``";
        CodeBlock codeBlock = new CodeBlock(content, "text");
        assertEquals(
                "`````text\nfirst ```\nsecond ````\nthird ``\n`````",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithBackticksAtBeginningOfContentUsesLongerFence() {
        CodeBlock codeBlock = new CodeBlock("````some code", "text");
        assertEquals(
                "`````text\n````some code\n`````",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockWithBackticksAtEndOfContentUsesLongerFence() {
        CodeBlock codeBlock = new CodeBlock("some code````", "text");
        assertEquals(
                "`````text\nsome code````\n`````",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockPreservesLeadingNewlines() {
        CodeBlock codeBlock = new CodeBlock("\n\ncode", "java");
        assertEquals(
                "```java\n\n\ncode\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockPreservesSpacesAndTabs() {
        String content = "    indented\n\tTabbed\n";
        CodeBlock codeBlock = new CodeBlock(content, "text");
        assertEquals(
                "```text\n    indented\n\tTabbed\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockPreservesCarriageReturnAndLineFeed() {
        String content = "first line\r\nsecond line\r\n";
        CodeBlock codeBlock = new CodeBlock(content, "text");
        assertEquals(
                "```text\nfirst line\r\nsecond line\r\n```",
                codeBlock.toMarkdown()
        );
    }

    @Test
    void codeBlockPreservesContentWithoutModifications() {
        String content = "  int x = 10;  \n    int y = 20;\n";
        CodeBlock codeBlock = new CodeBlock(content, "java");
        assertTrue(codeBlock.toMarkdown().contains(content));
    }

    @Test
    void nullContentIsRejected() {
        assertThrows(
                NullPointerException.class,
                () -> new CodeBlock(null, "java")
        );
    }

    @Test
    void nullLanguageIsRejected() {
        assertThrows(
                NullPointerException.class,
                () -> new CodeBlock("code", null)
        );
    }

    @Test
    void equalCodeBlocksAreEqual() {
        CodeBlock first = new CodeBlock("code", "java");
        CodeBlock second = new CodeBlock("code", "java");
        assertEquals(first, second);
    }

    @Test
    void equalCodeBlocksHaveSameHashCode() {
        CodeBlock first = new CodeBlock("code", "java");
        CodeBlock second = new CodeBlock("code", "java");
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void codeBlocksWithDifferentContentAreNotEqual() {
        CodeBlock first = new CodeBlock("code", "java");
        CodeBlock second = new CodeBlock("different code", "java");
        assertNotEquals(first, second);
    }

    @Test
    void codeBlocksWithDifferentLanguagesAreNotEqual() {
        CodeBlock first = new CodeBlock("code", "java");
        CodeBlock second = new CodeBlock("code", "python");
        assertNotEquals(first, second);
    }

    @Test
    void codeBlockIsNotEqualToNull() {
        CodeBlock codeBlock = new CodeBlock("code", "java");
        assertNotEquals(null, codeBlock);
    }

    @Test
    void codeBlockIsNotEqualToObjectOfAnotherClass() {
        CodeBlock codeBlock = new CodeBlock("code", "java");
        assertNotEquals("code", codeBlock);
    }

    @Test
    void toStringReturnsMarkdownRepresentation() {
        CodeBlock codeBlock = new CodeBlock("code", "java");
        assertEquals(codeBlock.toMarkdown(), codeBlock.toString());
    }
}