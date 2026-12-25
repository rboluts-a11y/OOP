package org.example;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Ссылка Markdown.
 * Содержит URL и произвольную комбинацию элементов Markdown,
 * которые отображаются в качестве текста ссылки.
 */
public class Link extends Element {
    private final String url;
    private final List<Element> elements;

    /**
     * Создаёт ссылку из обычной строки.
     *
     * @param url адрес ссылки
     * @param text отображаемый текст ссылки
     */
    public Link(String url, String text) {
        this(url, new Text(text));
    }

    /**
     * Создаёт ссылку из переданных элементов Markdown.
     *
     * @param url адрес ссылки
     * @param elements элементы содержимого ссылки
     */
    public Link(String url, Element... elements) {
        Objects.requireNonNull(url, "URL не должен быть null");
        Objects.requireNonNull(elements, "Элементы ссылки не должны быть null");
        if (url.isEmpty()) {
            throw new IllegalArgumentException("URL не должен быть пустым");
        }
        if (elements.length == 0) {
            throw new IllegalArgumentException(
                    "Содержимое ссылки не должно быть пустым"
            );
        }
        this.url = url;
        this.elements = List.copyOf(Arrays.asList(elements));
    }

    /**
     * Преобразует ссылку в Markdown.
     *
     * @return Markdown-представление ссылки
     */
    @Override
    public String toMarkdown() {
        StringBuilder result = new StringBuilder("[");
        for (Element element : elements) {
            result.append(element.toMarkdown());
        }
        result.append("](").append(url).append(")");
        return result.toString();
    }

    /**
     * Проверяет равенство ссылок.
     *
     * @param obj объект для сравнения
     * @return true, если ссылки имеют одинаковые URL и содержимое
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Link link = (Link) obj;
        return url.equals(link.url) && elements.equals(link.elements);
    }

    /**
     * Вычисляет хеш-код ссылки.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), url, elements);
    }
}