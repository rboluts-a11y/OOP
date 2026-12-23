package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class MarkdownListTest {
    @Test
    void orderedListCanBeCreatedWithoutElements() {
        MarkdownList.Ordered list = new MarkdownList.Ordered();
        assertEquals("", list.toMarkdown());
    }

    @Test
    void orderedListCanContainOneElement() {
        MarkdownList.Ordered list = new MarkdownList.Ordered(
                new Text("First item")
        );
        assertEquals("1. First item", list.toMarkdown());
    }

    @Test
    void orderedListCanContainSeveralElements() {
        MarkdownList.Ordered list = new MarkdownList.Ordered(
                new Text("First"),
                new Text("Second"),
                new Text("Third")
        );
        assertEquals(
                "1. First\n2. Second\n3. Third",
                list.toMarkdown()
        );
    }

    @Test
    void orderedListNumbersElementsStartingFromOne() {
        MarkdownList.Ordered list = new MarkdownList.Ordered(
                new Text("A"),
                new Text("B"),
                new Text("C")
        );
        assertEquals(
                "1. A\n2. B\n3. C",
                list.toMarkdown()
        );
    }

    @Test
    void orderedListSupportsNumbersWithMultipleDigits() {
        Element[] elements = new Element[12];
        for (int i = 0; i < elements.length; i++) {
            elements[i] = new Text("Item " + (i + 1));
        }
        MarkdownList.Ordered list = new MarkdownList.Ordered(elements);
        assertEquals(
                "1. Item 1\n"
                        + "2. Item 2\n"
                        + "3. Item 3\n"
                        + "4. Item 4\n"
                        + "5. Item 5\n"
                        + "6. Item 6\n"
                        + "7. Item 7\n"
                        + "8. Item 8\n"
                        + "9. Item 9\n"
                        + "10. Item 10\n"
                        + "11. Item 11\n"
                        + "12. Item 12",
                list.toMarkdown()
        );
    }

    @Test
    void orderedListSupportsDifferentElementTypes() {
        MarkdownList.Ordered list = new MarkdownList.Ordered(
                new Text("Plain text"),
                new Text.Bold("Bold text"),
                new Text.Italic("Italic text"),
                new Text.Code("code")
        );
        assertEquals(
                "1. Plain text\n"
                        + "2. **Bold text**\n"
                        + "3. *Italic text*\n"
                        + "4. `code`",
                list.toMarkdown()
        );
    }

    @Test
    void unorderedListCanBeCreatedWithoutElements() {
        MarkdownList.Unordered list = new MarkdownList.Unordered();
        assertEquals("", list.toMarkdown());
    }

    @Test
    void unorderedListCanContainOneElement() {
        MarkdownList.Unordered list = new MarkdownList.Unordered(
                new Text("First item")
        );
        assertEquals("- First item", list.toMarkdown());
    }

    @Test
    void unorderedListCanContainSeveralElements() {
        MarkdownList.Unordered list = new MarkdownList.Unordered(
                new Text("First"),
                new Text("Second"),
                new Text("Third")
        );
        assertEquals(
                "- First\n- Second\n- Third",
                list.toMarkdown()
        );
    }

    @Test
    void unorderedListUsesSameMarkerForEveryElement() {
        MarkdownList.Unordered list = new MarkdownList.Unordered(
                new Text("A"),
                new Text("B"),
                new Text("C")
        );
        assertEquals("- A\n- B\n- C", list.toMarkdown());
    }

    @Test
    void unorderedListSupportsDifferentElementTypes() {
        MarkdownList.Unordered list = new MarkdownList.Unordered(
                new Text("Plain text"),
                new Text.Bold("Bold text"),
                new Text.Italic("Italic text")
        );
        assertEquals(
                "- Plain text\n"
                        + "- **Bold text**\n"
                        + "- *Italic text*",
                list.toMarkdown()
        );
    }

    @Test
    void constructorCreatesDefensiveCopyOfElements() {
        Element[] elements = {
                new Text("First"),
                new Text("Second")
        };
        MarkdownList.Ordered list = new MarkdownList.Ordered(elements);
        elements[0] = new Text("Changed");
        assertEquals(
                "1. First\n2. Second",
                list.toMarkdown()
        );
    }

    @Test
    void orderedListRejectsNullArray() {
        assertThrows(
                NullPointerException.class,
                () -> new MarkdownList.Ordered((Element[]) null)
        );
    }

    @Test
    void unorderedListRejectsNullArray() {
        assertThrows(
                NullPointerException.class,
                () -> new MarkdownList.Unordered((Element[]) null)
        );
    }

    @Test
    void orderedListRejectsNullElement() {
        assertThrows(
                NullPointerException.class,
                () -> new MarkdownList.Ordered(
                        new Text("First"),
                        (Element) null
                )
        );
    }

    @Test
    void unorderedListRejectsNullElement() {
        assertThrows(
                NullPointerException.class,
                () -> new MarkdownList.Unordered(
                        new Text("First"),
                        (Element) null
                )
        );
    }

    @Test
    void orderedBuilderCanCreateEmptyList() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        MarkdownList.Ordered list = builder.build();
        assertEquals("", list.toMarkdown());
    }

    @Test
    void unorderedBuilderCanCreateEmptyList() {
        MarkdownList.Unordered.Builder builder = new MarkdownList.Unordered.Builder();
        MarkdownList.Unordered list = builder.build();
        assertEquals("", list.toMarkdown());
    }

    @Test
    void orderedBuilderCanAddOneElement() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        builder.add(new Text("First"));
        MarkdownList.Ordered list = builder.build();
        assertEquals("1. First", list.toMarkdown());
    }

    @Test
    void unorderedBuilderCanAddOneElement() {
        MarkdownList.Unordered.Builder builder = new MarkdownList.Unordered.Builder();
        builder.add(new Text("First"));
        MarkdownList.Unordered list = builder.build();
        assertEquals("- First", list.toMarkdown());
    }

    @Test
    void orderedBuilderCanAddSeveralElements() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        builder.add(new Text("First"));
        builder.add(new Text("Second"));
        builder.add(new Text("Third"));
        MarkdownList.Ordered list = builder.build();
        assertEquals(
                "1. First\n2. Second\n3. Third",
                list.toMarkdown()
        );
    }

    @Test
    void unorderedBuilderCanAddSeveralElements() {
        MarkdownList.Unordered.Builder builder = new MarkdownList.Unordered.Builder();
        builder.add(new Text("First"));
        builder.add(new Text("Second"));
        builder.add(new Text("Third"));
        MarkdownList.Unordered list = builder.build();
        assertEquals(
                "- First\n- Second\n- Third",
                list.toMarkdown()
        );
    }

    @Test
    void builderPreservesOrderOfAddedElements() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        builder.add(new Text("Third"));
        builder.add(new Text("First"));
        builder.add(new Text("Second"));
        assertEquals(
                "1. Third\n2. First\n3. Second",
                builder.build().toMarkdown()
        );
    }

    @Test
    void builderSupportsAddingDifferentElementTypes() {
        MarkdownList.Unordered.Builder builder = new MarkdownList.Unordered.Builder();
        builder.add(new Text("Plain"));
        builder.add(new Text.Bold("Bold"));
        builder.add(new Text.Italic("Italic"));
        assertEquals(
                "- Plain\n- **Bold**\n- *Italic*",
                builder.build().toMarkdown()
        );
    }

    @Test
    void builderAddReturnsSameBuilder() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        assertSame(builder, builder.add(new Text("First")));
    }

    @Test
    void builderAddAllReturnsSameBuilder() {
        MarkdownList.Unordered.Builder builder = new MarkdownList.Unordered.Builder();
        assertSame(
                builder,
                builder.addAll(List.of(new Text("First")))
        );
    }

    @Test
    void builderSupportsChainedAddCalls() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        MarkdownList list = builder
                .add(new Text("First"))
                .add(new Text("Second"))
                .add(new Text("Third"))
                .build();
        assertEquals(
                "1. First\n2. Second\n3. Third",
                list.toMarkdown()
        );
    }

    @Test
    void builderCanAddAllElementsFromCollection() {
        List<Element> elements = List.of(
                new Text("First"),
                new Text("Second"),
                new Text("Third")
        );
        MarkdownList.Ordered.Builder builder =
                new MarkdownList.Ordered.Builder();
        builder.addAll(elements);
        assertEquals(
                "1. First\n2. Second\n3. Third",
                builder.build().toMarkdown()
        );
    }

    @Test
    void builderCanCombineAddAndAddAll() {
        List<Element> elements = List.of(
                new Text("Second"),
                new Text("Third")
        );
        MarkdownList.Unordered.Builder builder =
                new MarkdownList.Unordered.Builder();
        builder.add(new Text("First"));
        builder.addAll(elements);
        builder.add(new Text("Fourth"));
        assertEquals(
                "- First\n- Second\n- Third\n- Fourth",
                builder.build().toMarkdown()
        );
    }

    @Test
    void builderCanAddEmptyCollection() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        builder.addAll(List.of());
        assertEquals("", builder.build().toMarkdown());
    }

    @Test
    void builderDoesNotDependOnOriginalCollectionAfterAddAll() {
        List<Element> elements = new ArrayList<>(
                List.of(new Text("First"), new Text("Second"))
        );
        MarkdownList.Ordered.Builder builder =
                new MarkdownList.Ordered.Builder();
        builder.addAll(elements);
        elements.clear();
        assertEquals(
                "1. First\n2. Second",
                builder.build().toMarkdown()
        );
    }

    @Test
    void builderCanBeUsedAfterBuild() {
        MarkdownList.Unordered.Builder builder = new MarkdownList.Unordered.Builder();
        builder.add(new Text("First"));
        MarkdownList.Unordered first = builder.build();
        builder.add(new Text("Second"));
        MarkdownList.Unordered second = builder.build();
        assertEquals("- First", first.toMarkdown());
        assertEquals("- First\n- Second", second.toMarkdown());
    }

    @Test
    void buildingTwiceCreatesIndependentLists() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        builder.add(new Text("First"));
        MarkdownList.Ordered first = builder.build();
        MarkdownList.Ordered second = builder.build();
        assertNotSame(first, second);
        assertEquals("1. First", first.toMarkdown());
        assertEquals("1. First", second.toMarkdown());
    }

    @Test
    void differentBuildersDoNotShareElements() {
        MarkdownList.Ordered.Builder firstBuilder = new MarkdownList.Ordered.Builder();
        MarkdownList.Ordered.Builder secondBuilder = new MarkdownList.Ordered.Builder();
        firstBuilder.add(new Text("First"));
        secondBuilder.add(new Text("Second"));
        assertEquals("1. First", firstBuilder.build().toMarkdown());
        assertEquals("1. Second", secondBuilder.build().toMarkdown());
    }

    @Test
    void builderRejectsNullElement() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        assertThrows(
                NullPointerException.class,
                () -> builder.add(null)
        );
    }

    @Test
    void builderRejectsNullCollection() {
        MarkdownList.Unordered.Builder builder = new MarkdownList.Unordered.Builder();
        assertThrows(
                NullPointerException.class,
                () -> builder.addAll(null)
        );
    }

    @Test
    void builderRejectsCollectionContainingNull() {
        MarkdownList.Ordered.Builder builder = new MarkdownList.Ordered.Builder();
        List<Element> elements = Arrays.asList(
                new Text("First"),
                null,
                new Text("Third")
        );
        assertThrows(
                NullPointerException.class,
                () -> builder.addAll(elements)
        );
    }

    @Test
    void unorderedBuilderSupportsTaskElements() {
        MarkdownList.Unordered list =
                new MarkdownList.Unordered.Builder()
                        .add(new Task(new Text("Learn Java"), true))
                        .add(new Task(new Text("Write tests"), false))
                        .build();
        assertEquals(
                "- [x] Learn Java\n- [ ] Write tests",
                list.toMarkdown()
        );
    }

    @Test
    void orderedListsWithSameElementsAreEqual() {
        MarkdownList.Ordered first = new MarkdownList.Ordered(
                new Text("First"),
                new Text("Second")
        );
        MarkdownList.Ordered second = new MarkdownList.Ordered(
                new Text("First"),
                new Text("Second")
        );
        assertEquals(first, second);
    }

    @Test
    void unorderedListsWithSameElementsAreEqual() {
        MarkdownList.Unordered first = new MarkdownList.Unordered(
                new Text("First"),
                new Text("Second")
        );
        MarkdownList.Unordered second = new MarkdownList.Unordered(
                new Text("First"),
                new Text("Second")
        );
        assertEquals(first, second);
    }

    @Test
    void equalListsHaveSameHashCode() {
        MarkdownList.Ordered first = new MarkdownList.Ordered(
                new Text("First"),
                new Text("Second")
        );
        MarkdownList.Ordered second = new MarkdownList.Ordered(
                new Text("First"),
                new Text("Second")
        );
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void listsWithDifferentElementsAreNotEqual() {
        MarkdownList.Ordered first = new MarkdownList.Ordered(
                new Text("First")
        );
        MarkdownList.Ordered second = new MarkdownList.Ordered(
                new Text("Second")
        );
        assertNotEquals(first, second);
    }

    @Test
    void listsWithDifferentNumberOfElementsAreNotEqual() {
        MarkdownList.Ordered first = new MarkdownList.Ordered(
                new Text("First")
        );
        MarkdownList.Ordered second = new MarkdownList.Ordered(
                new Text("First"),
                new Text("Second")
        );
        assertNotEquals(first, second);
    }

    @Test
    void orderedAndUnorderedListsAreNotEqual() {
        MarkdownList.Ordered ordered = new MarkdownList.Ordered(
                new Text("First")
        );
        MarkdownList.Unordered unordered = new MarkdownList.Unordered(
                new Text("First")
        );
        assertNotEquals(ordered, unordered);
    }

    @Test
    void listsAreNotEqualToNull() {
        MarkdownList.Ordered list = new MarkdownList.Ordered(
                new Text("First")
        );
        assertNotEquals(null, list);
    }

    @Test
    void listsAreNotEqualToObjectsOfAnotherClass() {
        MarkdownList.Ordered list = new MarkdownList.Ordered(
                new Text("First")
        );
        assertNotEquals("First", list);
    }

    @Test
    void orderedListToStringReturnsMarkdownRepresentation() {
        MarkdownList.Ordered list = new MarkdownList.Ordered(
                new Text("First"),
                new Text("Second")
        );
        assertEquals(list.toMarkdown(), list.toString());
    }

    @Test
    void unorderedListToStringReturnsMarkdownRepresentation() {
        MarkdownList.Unordered list = new MarkdownList.Unordered(
                new Text("First"),
                new Text("Second")
        );
        assertEquals(list.toMarkdown(), list.toString());
    }
}