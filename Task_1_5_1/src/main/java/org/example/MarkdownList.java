package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Базовый класс для упорядоченных и неупорядоченных списков Markdown.
 * Список содержит элементы {@link Element}, поэтому его пункты
 * могут представлять собой любые элементы Markdown.
 * Для постепенного добавления элементов предусмотрен паттерн
 * Builder. Готовый список является неизменяемым.
 */
public abstract class MarkdownList extends Element {
    private final List<Element> elements;

    /**
     * Создаёт список из переданных элементов.
     *
     * @param elements элементы списка
     */
    protected MarkdownList(Element... elements) {
        Objects.requireNonNull(
                elements,
                "Массив элементов не должен быть null"
        );
        this.elements = List.copyOf(Arrays.asList(elements));
    }

    /**
     * Возвращает маркер для элемента списка.
     *
     * @param index индекс элемента
     * @return маркер элемента
     */
    protected abstract String getMarker(int index);

    /**
     * Преобразует список в строковое представление Markdown.
     *
     * @return Markdown-представление списка
     */
    @Override
    public String toMarkdown() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < elements.size(); i++) {
            if (i > 0) {
                result.append('\n');
            }
            result.append(getMarker(i));
            result.append(elements.get(i).toMarkdown());
        }
        return result.toString();
    }

    /**
     * Проверяет равенство списков.
     *
     * @param object объект для сравнения
     * @return true, если объекты равны
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        MarkdownList that = (MarkdownList) object;
        return elements.equals(that.elements);
    }

    /**
     * Вычисляет хеш-код списка.
     *
     * @return хеш-код списка
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), elements);
    }

    /**
     * Базовый Builder для создания списков Markdown.
     * Позволяет постепенно добавлять элементы, после чего
     * создавать готовый список методом {@link #build()}.
     */
    public abstract static class Builder {
        private final List<Element> elements = new ArrayList<>();

        /**
         * Добавляет элемент в список.
         *
         * @param element добавляемый элемент
         * @return текущий Builder
         */
        public Builder add(Element element) {
            elements.add(Objects.requireNonNull(
                    element,
                    "Элемент списка не должен быть null"
            ));
            return this;
        }

        /**
         * Добавляет несколько элементов в список.
         *
         * @param elements коллекция добавляемых элементов
         * @return текущий Builder
         */
        public Builder addAll(Collection<? extends Element> elements) {
            Objects.requireNonNull(
                    elements,
                    "Коллекция элементов не должна быть null"
            );
            for (Element element : elements) {
                add(element);
            }
            return this;
        }

        /**
         * Возвращает массив накопленных элементов.
         *
         * @return массив элементов списка
         */
        protected Element[] getElements() {
            return elements.toArray(new Element[0]);
        }

        /**
         * Создаёт список из добавленных элементов.
         *
         * @return готовый список Markdown
         */
        public abstract MarkdownList build();
    }

    /**
     * Упорядоченный список Markdown.
     * Каждый элемент списка получает числовой маркер, начиная с единицы.
     */
    public static class Ordered extends MarkdownList {
        /**
         * Создаёт упорядоченный список.
         *
         * @param elements элементы списка
         */
        public Ordered(Element... elements) {
            super(elements);
        }

        /**
         * Возвращает числовой маркер элемента.
         *
         * @param index индекс элемента
         * @return числовой маркер
         */
        @Override
        protected String getMarker(int index) {
            return (index + 1) + ". ";
        }

        /**
         * Builder для создания упорядоченного списка.
         */
        public static final class Builder extends MarkdownList.Builder {
            /**
             * Добавляет элемент в список.
             *
             * @param element добавляемый элемент
             * @return текущий Builder
             */
            @Override
            public Builder add(Element element) {
                super.add(element);
                return this;
            }

            /**
             * Добавляет несколько элементов в список.
             *
             * @param elements коллекция добавляемых элементов
             * @return текущий Builder
             */
            @Override
            public Builder addAll(Collection<? extends Element> elements) {
                super.addAll(elements);
                return this;
            }

            /**
             * Создаёт упорядоченный список из добавленных элементов.
             *
             * @return готовый упорядоченный список
             */
            @Override
            public Ordered build() {
                return new Ordered(getElements());
            }
        }
    }

    /**
     * Неупорядоченный список Markdown.
     * Каждый элемент списка получает маркер в виде дефиса.
     */
    public static class Unordered extends MarkdownList {

        /**
         * Создаёт неупорядоченный список.
         *
         * @param elements элементы списка
         */
        public Unordered(Element... elements) {
            super(elements);
        }

        /**
         * Возвращает маркер элемента.
         *
         * @param index индекс элемента
         * @return маркер элемента
         */
        @Override
        protected String getMarker(int index) {
            return "- ";
        }

        /**
         * Builder для создания неупорядоченного списка.
         */
        public static final class Builder extends MarkdownList.Builder {
            /**
             * Добавляет элемент в список.
             *
             * @param element добавляемый элемент
             * @return текущий Builder
             */
            @Override
            public Builder add(Element element) {
                super.add(element);
                return this;
            }

            /**
             * Добавляет несколько элементов в список.
             *
             * @param elements коллекция добавляемых элементов
             * @return текущий Builder
             */
            @Override
            public Builder addAll(Collection<? extends Element> elements) {
                super.addAll(elements);
                return this;
            }

            /**
             * Создаёт неупорядоченный список из добавленных элементов.
             *
             * @return готовый неупорядоченный список
             */
            @Override
            public Unordered build() {
                return new Unordered(getElements());
            }
        }
    }
}