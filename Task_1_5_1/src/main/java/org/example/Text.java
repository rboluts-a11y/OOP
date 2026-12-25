package org.example;

import java.util.Objects;

/**
 * Текстовый элемент Markdown.
 * Поддерживает обычный текст и несколько видов форматирования:
 * жирный, курсивный, зачёркнутый текст и встроенный код.
 */
public class Text extends Element {
    private final String content;

    /**
     * Создаёт обычный текст.
     *
     * @param content содержимое текста
     */
    public Text(String content) {
        this.content = Objects.requireNonNull(content, "Содержимое текста не должно быть null");
    }

    /**
     * Возвращает исходное содержимое текста.
     *
     * @return содержимое текста
     */
    public String getContent() {
        return content;
    }

    /**
     * Преобразует обычный текст в Markdown.
     *
     * @return исходный текст
     */
    @Override
    public String toMarkdown() {
        return content;
    }

    /**
     * Проверяет равенство текстовых элементов.
     *
     * @param obj объект для сравнения
     * @return true, если объекты имеют одинаковый тип и содержимое
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Text text = (Text) obj;
        return content.equals(text.content);
    }

    /**
     * Вычисляет хеш-код текстового элемента.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), content);
    }

    /**
     * Жирный текст Markdown.
     */
    public static final class Bold extends Text {
        /**
         * Создаёт жирный текст.
         *
         * @param content содержимое текста
         */
        public Bold(String content) {
            super(content);
        }

        /**
         * Оборачивает текст в маркеры жирного начертания.
         *
         * @return Markdown-представление
         */
        @Override
        public String toMarkdown() {
            return "**" + getContent() + "**";
        }
    }

    /**
     * Курсивный текст Markdown.
     */
    public static final class Italic extends Text {
        /**
         * Создаёт курсивный текст.
         *
         * @param content содержимое текста
         */
        public Italic(String content) {
            super(content);
        }

        /**
         * Оборачивает текст в маркеры курсива.
         *
         * @return Markdown-представление
         */
        @Override
        public String toMarkdown() {
            return "*" + getContent() + "*";
        }
    }

    /**
     * Зачёркнутый текст Markdown.
     */
    public static final class Strikethrough extends Text {
        /**
         * Создаёт зачёркнутый текст.
         *
         * @param content содержимое текста
         */
        public Strikethrough(String content) {
            super(content);
        }

        /**
         * Оборачивает текст в маркеры зачёркивания.
         *
         * @return Markdown-представление
         */
        @Override
        public String toMarkdown() {
            return "~~" + getContent() + "~~";
        }
    }

    /**
     * Встроенный фрагмент кода Markdown.
     */
    public static final class Code extends Text {

        /**
         * Создаёт встроенный фрагмент кода.
         *
         * @param content содержимое кода
         */
        public Code(String content) {
            super(content);
        }

        /**
         * Оборачивает содержимое в обратные кавычки.
         *
         * @return Markdown-представление
         */
        @Override
        public String toMarkdown() {
            return "`" + getContent() + "`";
        }
    }
}