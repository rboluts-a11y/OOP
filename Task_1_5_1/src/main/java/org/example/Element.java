package org.example;

/**
 * Базовый класс для всех элементов Markdown.
 * Каждый конкретный элемент должен уметь преобразовывать
 * своё содержимое в строковое представление Markdown.
 */
public abstract class Element {
    /**
     * Преобразует элемент в строковое представление Markdown.
     *
     * @return строковое представление элемента
     */
    public abstract String toMarkdown();

    /**
     * Возвращает строковое представление элемента в формате Markdown.
     *
     * @return строковое представление элемента
     */
    @Override
    public final String toString() {
        return toMarkdown();
    }
}