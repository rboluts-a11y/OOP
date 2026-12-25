package org.example;

import java.util.Objects;

/**
 * Изображение Markdown.
 * Содержит URL изображения и альтернативный текст,
 * используемый для описания изображения.
 */
public class Image extends Element {
    private final String url;
    private final String alt;

    /**
     * Создаёт изображение.
     *
     * @param url адрес изображения
     * @param alt альтернативный текст изображения
     */
    public Image(String url, String alt) {
        Objects.requireNonNull(url, "URL не должен быть null");
        Objects.requireNonNull(alt, "Альтернативный текст не должен быть null");
        if (url.isEmpty()) {
            throw new IllegalArgumentException("URL не должен быть пустым");
        }
        this.url = url;
        this.alt = alt;
    }

    /**
     * Преобразует изображение в Markdown.
     *
     * @return Markdown-представление изображения
     */
    @Override
    public String toMarkdown() {
        return "![" + alt + "](" + url + ")";
    }

    /**
     * Проверяет равенство изображений.
     *
     * @param obj объект для сравнения
     * @return true, если изображения имеют одинаковые URL и альтернативный текст
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Image image = (Image) obj;
        return url.equals(image.url) && alt.equals(image.alt);
    }

    /**
     * Вычисляет хеш-код изображения.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), url, alt);
    }
}