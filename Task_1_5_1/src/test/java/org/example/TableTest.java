
package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TableTest {
    @Test
    void tableFormatsExampleCorrectly() {
        Table.Builder tableBuilder = new Table.Builder()
                .withAlignments(Table.Alignment.RIGHT, Table.Alignment.LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random");

        tableBuilder.addRow(1, 5);
        tableBuilder.addRow(2, 0);
        tableBuilder.addRow(3, new Text.Bold("8"));
        tableBuilder.addRow(4, 4);
        tableBuilder.addRow(5, 8);

        String expected = """
                | Index | Random |
                | -----:|:------ |
                |     1 | 5      |
                |     2 | 0      |
                |     3 | **8**  |
                |     4 | 4      |
                |     5 | 8      |""";

        assertEquals(expected, tableBuilder.build().toMarkdown());
    }

    @Test
    void tableFormatsSingleColumn() {
        Table table = new Table.Builder()
                .addRow("Name")
                .addRow("Alice")
                .addRow("Bob")
                .build();

        String expected = """
                | Name  |
                |:----- |
                | Alice |
                | Bob   |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableFormatsOnlyHeader() {
        Table table = new Table.Builder()
                .addRow("Name", "Age")
                .build();

        String expected = """
                | Name | Age |
                |:---- |:--- |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableUsesLeftAlignmentByDefault() {
        Table table = new Table.Builder()
                .addRow("Name", "Age")
                .addRow("Alice", 20)
                .build();

        String expected = """
                | Name  | Age |
                |:----- |:--- |
                | Alice | 20  |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableFormatsLeftAlignment() {
        Table table = new Table.Builder()
                .withAlignments(Table.Alignment.LEFT)
                .addRow("Value")
                .addRow("123")
                .addRow("4")
                .build();

        String expected = """
                | Value |
                |:----- |
                | 123   |
                | 4     |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableFormatsRightAlignment() {
        Table table = new Table.Builder()
                .withAlignments(Table.Alignment.RIGHT)
                .addRow("Value")
                .addRow("123")
                .addRow("4")
                .build();

        String expected = """
                | Value |
                | -----:|
                |   123 |
                |     4 |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableFormatsCenterAlignment() {
        Table table = new Table.Builder()
                .withAlignments(Table.Alignment.CENTER)
                .addRow("Value")
                .addRow("123")
                .addRow("4")
                .build();

        String expected = """
                | Value |
                |:-----:|
                |  123  |
                |   4   |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableFormatsDifferentAlignmentsTogether() {
        Table table = new Table.Builder()
                .withAlignments(
                        Table.Alignment.LEFT,
                        Table.Alignment.CENTER,
                        Table.Alignment.RIGHT
                )
                .addRow("Name", "Age", "Score")
                .addRow("Alice", 20, 100)
                .addRow("Bob", 5, 7)
                .build();

        String expected = """
                | Name  | Age | Score |
                |:----- |:---:| -----:|
                | Alice | 20  |   100 |
                | Bob   |  5  |     7 |""";

        assertEquals(3, table.getColumnCount());
        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tablePreservesInlineMarkdownElements() {
        Table table = new Table.Builder()
                .addRow("Text")
                .addRow(new Text.Bold("Bold"))
                .addRow(new Text.Italic("Italic"))
                .addRow(new Text.Code("Code"))
                .build();

        String expected = """
                | Text     |
                |:-------- |
                | **Bold** |
                | *Italic* |
                | `Code`   |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableConvertsDifferentObjectTypesToText() {
        Table table = new Table.Builder()
                .addRow("String", "Integer", "Boolean")
                .addRow("Hello", 42, true)
                .addRow("World", -10, false)
                .build();

        String expected = """
                | String | Integer | Boolean |
                |:------ |:------- |:------- |
                | Hello  | 42      | true    |
                | World  | -10     | false   |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableUsesMarkdownLengthForColumnWidth() {
        Table table = new Table.Builder()
                .addRow("Text")
                .addRow("A")
                .addRow(new Text.Bold("B"))
                .build();

        String expected = """
                | Text  |
                |:----- |
                | A     |
                | **B** |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableHandlesEmptyStrings() {
        Table table = new Table.Builder()
                .addRow("First", "Second")
                .addRow("", "")
                .build();

        String expected = """
                | First | Second |
                |:----- |:------ |
                |       |        |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableHandlesLongCellContent() {
        Table table = new Table.Builder()
                .addRow("Name")
                .addRow("A very long name")
                .addRow("Bob")
                .build();

        String expected = """
                | Name             |
                |:---------------- |
                | A very long name |
                | Bob              |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableHandlesNegativeNumbers() {
        Table table = new Table.Builder()
                .withAlignments(Table.Alignment.RIGHT)
                .addRow("Number")
                .addRow(-100)
                .addRow(-5)
                .build();

        String expected = """
                | Number |
                | ------:|
                |   -100 |
                |     -5 |""";

        assertEquals(expected, table.toMarkdown());
    }

    @Test
    void tableHandlesMultipleRows() {
        Table.Builder builder = new Table.Builder()
                .addRow("Number");

        for (int i = 1; i <= 100; i++) {
            builder.addRow(i);
        }

        Table table = builder.build();

        assertEquals(100, table.getRowCount());
        assertEquals(102, table.toMarkdown().split("\n").length);
    }

    @Test
    void tableToStringReturnsMarkdown() {
        Table table = new Table.Builder()
                .addRow("Name")
                .addRow("Alice")
                .build();

        assertEquals(table.toMarkdown(), table.toString());
    }

    @Test
    void tableBuilderCanBeReusedAfterBuild() {
        Table.Builder builder = new Table.Builder()
                .addRow("Name")
                .addRow("Alice");

        Table firstTable = builder.build();

        builder.addRow("Bob");

        Table secondTable = builder.build();

        assertNotEquals(firstTable.toMarkdown(), secondTable.toMarkdown());
        assertFalse(firstTable.toMarkdown().contains("Bob"));
        assertTrue(secondTable.toMarkdown().contains("Bob"));
    }

    @Test
    void previouslyBuiltTableDoesNotChangeWhenBuilderChanges() {
        Table.Builder builder = new Table.Builder()
                .addRow("Name")
                .addRow("Alice");

        Table table = builder.build();
        String original = table.toMarkdown();

        builder.addRow("Bob");

        assertEquals(original, table.toMarkdown());
    }

    @Test
    void tableBuilderCanAddRowsUsingDifferentTypes() {
        Table table = new Table.Builder()
                .addRow("Value")
                .addRow(10)
                .addRow(new Text("Twenty"))
                .addRow(true)
                .build();

        assertTrue(table.toMarkdown().contains("10"));
        assertTrue(table.toMarkdown().contains("Twenty"));
        assertTrue(table.toMarkdown().contains("true"));
    }

    @Test
    void tableBuilderWithRowLimitAcceptsExactLimit() {
        Table table = new Table.Builder()
                .withRowLimit(2)
                .addRow("Value")
                .addRow(1)
                .addRow(2)
                .build();

        assertTrue(table.toMarkdown().contains("2"));
    }

    @Test
    void tableBuilderAllowsChangingRowLimitBeforeAddingRows() {
        Table table = new Table.Builder()
                .withRowLimit(10)
                .withRowLimit(2)
                .addRow("Value")
                .addRow(1)
                .addRow(2)
                .build();

        assertTrue(table.toMarkdown().contains("2"));
    }

    @Test
    void tableBuilderAllowsChangingAlignmentsBeforeAddingHeader() {
        Table table = new Table.Builder()
                .withAlignments(
                        Table.Alignment.RIGHT,
                        Table.Alignment.CENTER
                )
                .addRow("A", "B")
                .addRow(1, 2)
                .build();

        assertTrue(table.toMarkdown().contains("| ---:|:---:|"));
    }

    @Test
    void tableBuilderAllowsChangingAlignmentsAfterAddingHeader() {
        Table table = new Table.Builder()
                .addRow("A", "B")
                .withAlignments(
                        Table.Alignment.RIGHT,
                        Table.Alignment.CENTER
                )
                .addRow(1, 2)
                .build();

        assertTrue(table.toMarkdown().contains("| ---:|:---:|"));
    }

    @Test
    void tableBuilderDoesNotChangePreviousAlignmentConfiguration() {
        Table.Builder builder = new Table.Builder()
                .withAlignments(Table.Alignment.RIGHT)
                .addRow("Value");

        Table firstTable = builder.build();

        builder.withAlignments(Table.Alignment.LEFT);

        Table secondTable = builder.build();

        assertNotEquals(firstTable.toMarkdown(), secondTable.toMarkdown());
    }

    @Test
    void tableBuilderThrowsWhenBuiltWithoutHeader() {
        Table.Builder builder = new Table.Builder();

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void tableBuilderThrowsWhenAddingTooManyRows() {
        Table.Builder builder = new Table.Builder()
                .withRowLimit(1)
                .addRow("Value")
                .addRow(1);

        assertThrows(
                IllegalStateException.class,
                () -> builder.addRow(2)
        );
    }

    @Test
    void tableBuilderThrowsWhenRowHasDifferentNumberOfColumns() {
        Table.Builder builder = new Table.Builder()
                .addRow("A", "B");

        assertThrows(
                IllegalArgumentException.class,
                () -> builder.addRow(1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> builder.addRow(1, 2, 3)
        );
    }

    @Test
    void tableBuilderThrowsWhenAddingEmptyRow() {
        Table.Builder builder = new Table.Builder();

        assertThrows(
                IllegalArgumentException.class,
                () -> builder.addRow()
        );
    }

    @Test
    void tableBuilderThrowsWhenAddingNullArray() {
        Table.Builder builder = new Table.Builder();

        assertThrows(
                NullPointerException.class,
                () -> builder.addRow((Object[]) null)
        );
    }

    @Test
    void tableBuilderThrowsWhenAddingNullCell() {
        Table.Builder builder = new Table.Builder()
                .addRow("A", "B");

        assertThrows(
                NullPointerException.class,
                () -> builder.addRow(1, null)
        );
    }

    @Test
    void tableBuilderThrowsWhenAddingNullAlignmentArray() {
        Table.Builder builder = new Table.Builder();

        assertThrows(
                NullPointerException.class,
                () -> builder.withAlignments((Table.Alignment[]) null)
        );
    }

    @Test
    void tableBuilderThrowsWhenAddingEmptyAlignmentArray() {
        Table.Builder builder = new Table.Builder();

        assertThrows(
                IllegalArgumentException.class,
                () -> builder.withAlignments()
        );
    }

    @Test
    void tableBuilderThrowsWhenAddingNullAlignment() {
        Table.Builder builder = new Table.Builder();

        assertThrows(
                NullPointerException.class,
                () -> builder.withAlignments((Table.Alignment) null)
        );
    }

    @Test
    void tableBuilderThrowsWhenAlignmentCountDoesNotMatchHeader() {
        Table.Builder builder = new Table.Builder()
                .addRow("A", "B");

        assertThrows(
                IllegalArgumentException.class,
                () -> builder.withAlignments(Table.Alignment.LEFT)
        );
    }

    @Test
    void tableBuilderThrowsWhenHeaderDoesNotMatchPreviouslyConfiguredAlignments() {
        Table.Builder builder = new Table.Builder()
                .withAlignments(Table.Alignment.LEFT);

        assertThrows(
                IllegalArgumentException.class,
                () -> builder.addRow("A", "B")
        );
    }

    @Test
    void tableBuilderThrowsWhenRowLimitIsZero() {
        Table.Builder builder = new Table.Builder();

        assertThrows(
                IllegalArgumentException.class,
                () -> builder.withRowLimit(0)
        );
    }

    @Test
    void tableBuilderThrowsWhenRowLimitIsNegative() {
        Table.Builder builder = new Table.Builder();

        assertThrows(
                IllegalArgumentException.class,
                () -> builder.withRowLimit(-1)
        );
    }

    @Test
    void tableBuilderThrowsWhenNewRowLimitIsSmallerThanCurrentRowCount() {
        Table.Builder builder = new Table.Builder()
                .withRowLimit(5)
                .addRow("Value")
                .addRow(1)
                .addRow(2);

        assertThrows(
                IllegalArgumentException.class,
                () -> builder.withRowLimit(1)
        );
    }

    @Test
    void tableBuilderAcceptsRowLimitEqualToCurrentRowCount() {
        Table table = new Table.Builder()
                .withRowLimit(2)
                .addRow("Value")
                .addRow(1)
                .addRow(2)
                .withRowLimit(2)
                .build();

        assertTrue(table.toMarkdown().contains("2"));
    }

    @Test
    void tableBuilderThrowsWhenAddingNullToAddAll() {
        Table.Builder builder = new Table.Builder();

        assertThrows(
                NullPointerException.class,
                () -> builder.addRow((Object) null)
        );
    }

    @Test
    void tableBuilderAddsAllRowsFromCollection() {
        Table.Builder builder = new Table.Builder()
                .addRow("Value");

        builder.addRow(new Text("First"))
                .addRow(new Text("Second"))
                .addRow(new Text("Third"));

        Table table = builder.build();

        assertTrue(table.toMarkdown().contains("First"));
        assertTrue(table.toMarkdown().contains("Second"));
        assertTrue(table.toMarkdown().contains("Third"));
    }

    @Test
    void tableBuilderThrowsWhenAddAllContainsNull() {
        Table.Builder builder = new Table.Builder();

        assertThrows(
                NullPointerException.class,
                () -> builder.addRow(new Text("First")).addRow((Object) null)
        );
    }
}
