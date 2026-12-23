package org.example;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Цитата Markdown.
 *
 * <p>Содержит произвольные элементы Markdown.
 * Каждая строка содержимого оформляется как строка цитаты.</p>
 */
public class Quote extends Element {
    private final List<Element> elements;

    /**
     * Создаёт цитату из переданных элементов.
     *
     * @param elements элементы содержимого цитаты
     */
    public Quote(Element... elements) {
        Objects.requireNonNull(
                elements,
                "Элементы цитаты не должны быть null"
        );
        this.elements = List.copyOf(Arrays.asList(elements));
        if (this.elements.isEmpty()) {
            throw new IllegalArgumentException(
                    "Цитата не должна быть пустой"
            );
        }
    }

    /**
     * Преобразует цитату в Markdown.
     *
     * @return Markdown-представление цитаты
     */
    @Override
    public String toMarkdown() {
        StringBuilder result = new StringBuilder();
        for (Element element : elements) {
            String content = element.toMarkdown();
            String[] lines = content.split("\n", -1);
            for (String line : lines) {
                if (!result.isEmpty()) {
                    result.append('\n');
                }
                result.append("> ").append(line);
            }
        }
        return result.toString();
    }

    /**
     * Проверяет равенство цитат.
     *
     * @param obj объект для сравнения
     * @return true, если цитаты имеют одинаковые элементы
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Quote quote = (Quote) obj;
        return elements.equals(quote.elements);
    }

    /**
     * Вычисляет хеш-код цитаты.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), elements);
    }
}