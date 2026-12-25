package org.example;

import java.util.Objects;

/**
 * Задача в списке задач Markdown.
 * Содержит элемент Markdown и состояние выполнения задачи.
 */
public class Task extends Element {
    private final Element content;
    private final boolean completed;

    /**
     * Создаёт задачу.
     *
     * @param content содержимое задачи
     * @param completed состояние выполнения задачи
     */
    public Task(Element content, boolean completed) {
        this.content = Objects.requireNonNull(
                content,
                "Содержимое задачи не должно быть null"
        );
        this.completed = completed;
    }

    /**
     * Преобразует задачу в Markdown.
     *
     * @return Markdown-представление задачи
     */
    @Override
    public String toMarkdown() {
        return "[" + (completed ? "x" : " ") + "] " + content.toMarkdown();
    }

    /**
     * Проверяет равенство задач.
     *
     * @param obj объект для сравнения
     * @return true, если задачи имеют одинаковое содержимое и состояние
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Task task = (Task) obj;
        return completed == task.completed && content.equals(task.content);
    }

    /**
     * Вычисляет хеш-код задачи.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), content, completed);
    }
}