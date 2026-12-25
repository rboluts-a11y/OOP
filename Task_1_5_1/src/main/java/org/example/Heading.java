package org.example;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Заголовок Markdown.
 * Поддерживает шесть уровней заголовков
 * и произвольную комбинацию текстовых элементов.
 */
public class Heading extends Element {
    private final List<Element> elements;
    private final int level;

    /**
     * Создаёт заголовок из обычной строки.
     *
     * @param content содержимое заголовка
     * @param level уровень заголовка от 1 до 6
     */
    public Heading(String content, int level) {
        this(level, new Text(content));
    }

    /**
     * Создаёт заголовок из одного элемента Markdown.
     *
     * @param element элемент содержимого заголовка
     * @param level уровень заголовка от 1 до 6
     */
    public Heading(Element element, int level) {
        this(level, Objects.requireNonNull(
                element,
                "Элемент заголовка не должен быть null"
        ));
    }

    /**
     * Создаёт заголовок из переданных элементов Markdown.
     *
     * @param level уровень заголовка от 1 до 6
     * @param elements элементы содержимого заголовка
     */
    public Heading(int level, Element... elements) {
        Objects.requireNonNull(
                elements,
                "Элементы заголовка не должны быть null"
        );
        if (elements.length == 0) {
            throw new IllegalArgumentException(
                    "Заголовок не должен быть пустым"
            );
        }
        if (level < 1 || level > 6) {
            throw new IllegalArgumentException(
                    "Уровень заголовка должен быть от 1 до 6"
            );
        }
        this.elements = List.copyOf(Arrays.asList(elements));
        this.level = level;
    }

    /**
     * Преобразует заголовок в Markdown.
     *
     * @return Markdown-представление заголовка
     */
    @Override
    public String toMarkdown() {
        StringBuilder result = new StringBuilder("#".repeat(level));
        result.append(' ');
        for (Element element : elements) {
            result.append(element.toMarkdown());
        }
        return result.toString();
    }

    /**
     * Проверяет равенство заголовков.
     *
     * @param obj объект для сравнения
     * @return true, если заголовки имеют одинаковый уровень и содержимое
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Heading heading = (Heading) obj;
        return level == heading.level && elements.equals(heading.elements);
    }

    /**
     * Вычисляет хеш-код заголовка.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), elements, level);
    }
}