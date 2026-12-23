package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TaskTest {
    @Test
    void completedTaskReturnsCorrectMarkdown() {
        Task task = new Task(new Text("Learn Java"), true);
        assertEquals("[x] Learn Java", task.toMarkdown());
    }

    @Test
    void incompleteTaskReturnsCorrectMarkdown() {
        Task task = new Task(new Text("Learn Java"), false);
        assertEquals("[ ] Learn Java", task.toMarkdown());
    }

    @Test
    void taskSupportsFormattingElements() {
        assertEquals(
                "[x] **Important**",
                new Task(new Text.Bold("Important"), true).toMarkdown()
        );
        assertEquals(
                "[ ] *Important*",
                new Task(new Text.Italic("Important"), false).toMarkdown()
        );
        assertEquals(
                "[x] ~~Deleted~~",
                new Task(new Text.Strikethrough("Deleted"), true).toMarkdown()
        );
        assertEquals(
                "[x] `code`",
                new Task(new Text.Code("code"), true).toMarkdown()
        );
    }

    @Test
    void taskSupportsComposedElements() {
        Task task = new Task(
                new Text.Bold("Learn ") ,
                true
        );
        assertEquals("[x] **Learn **", task.toMarkdown());
    }

    @Test
    void taskSupportsEmptyContent() {
        Task task = new Task(new Text(""), false);
        assertEquals("[ ] ", task.toMarkdown());
    }

    @Test
    void constructorRejectsNullContent() {
        assertThrows(
                NullPointerException.class,
                () -> new Task(null, true)
        );
    }

    @Test
    void equalTasksAreEqualAndHaveSameHashCode() {
        Task first = new Task(new Text("Learn Java"), true);
        Task second = new Task(new Text("Learn Java"), true);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void tasksWithDifferentCompletionStatesAreNotEqual() {
        Task completed = new Task(new Text("Learn Java"), true);
        Task incomplete = new Task(new Text("Learn Java"), false);
        assertNotEquals(completed, incomplete);
    }

    @Test
    void tasksWithDifferentContentAreNotEqual() {
        Task first = new Task(new Text("Learn Java"), true);
        Task second = new Task(new Text("Write tests"), true);
        assertNotEquals(first, second);
    }

    @Test
    void tasksWithDifferentElementTypesAreNotEqual() {
        Task first = new Task(new Text("Important"), true);
        Task second = new Task(new Text.Bold("Important"), true);
        assertNotEquals(first, second);
    }

    @Test
    void taskIsNotEqualToNullOrAnotherType() {
        Task task = new Task(new Text("Learn Java"), true);
        assertNotEquals(null, task);
        assertNotEquals("Learn Java", task);
    }

    @Test
    void toStringReturnsMarkdownRepresentation() {
        Task task = new Task(new Text("Learn Java"), true);
        assertEquals(task.toMarkdown(), task.toString());
    }
}