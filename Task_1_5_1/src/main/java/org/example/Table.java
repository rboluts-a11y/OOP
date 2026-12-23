package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Представляет таблицу в формате Markdown.
 * Таблица состоит из заголовка и строк данных. Первая строка,
 * добавленная через {@link Builder#addRow(Object...)}, становится
 * заголовком таблицы. Количество ячеек в ней определяет количество
 * столбцов.
 * Каждая ячейка представлена элементом {@link Element}.
 * Обычные объекты преобразуются в текстовые элементы, а уже
 * существующие элементы сохраняют своё форматирование.
 * Ширина каждого столбца определяется по самой длинной ячейке
 * с учётом её Markdown-представления. Содержимое ячеек дополняется
 * пробелами в соответствии с заданным выравниванием.
 * Для создания таблицы используется {@link Builder}.
 */
public class Table extends Element {
    public static final int ALIGN_LEFT = 0;
    public static final int ALIGN_CENTER = 1;
    public static final int ALIGN_RIGHT = 2;
    private final List<Element> header;
    private final List<List<Element>> rows;
    private final int[] alignments;
    private final int[] columnWidths;

    /**
     * Создаёт таблицу с указанным заголовком, строками и выравниванием.
     *
     * @param header заголовок таблицы
     * @param rows строки данных
     * @param alignments выравнивание столбцов
     */
    private Table(
            List<Element> header,
            List<List<Element>> rows,
            int[] alignments
    ) {
        this.header = List.copyOf(header);
        this.rows = rows.stream().map(List::copyOf).toList();
        this.alignments = alignments.clone();
        this.columnWidths = calculateColumnWidths();
    }

    /**
     * Возвращает количество столбцов таблицы.
     *
     * @return количество столбцов
     */
    public int getColumnCount() {
        return header.size();
    }

    /**
     * Возвращает количество строк данных таблицы.
     *
     * @return количество строк без учёта заголовка
     */
    public int getRowCount() {
        return rows.size();
    }

    /**
     * Вычисляет необходимую ширину каждого столбца.
     * Ширина определяется по максимальной длине Markdown-
     * представления ячеек соответствующего столбца.
     *
     * @return массив ширин столбцов
     */
    private int[] calculateColumnWidths() {
        int[] widths = new int[header.size()];
        for (int i = 0; i < header.size(); i++) {
            widths[i] = header.get(i).toMarkdown().length();
        }
        for (List<Element> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                int cellLength = row.get(i).toMarkdown().length();
                widths[i] = Math.max(widths[i], cellLength);
            }
        }
        return widths;
    }

    /**
     * Преобразует таблицу в строковое представление Markdown.
     * Сначала выводится заголовок, затем строка с обозначениями
     * выравнивания, после чего следуют строки данных.
     *
     * @return таблица в формате Markdown
     */
    @Override
    public String toMarkdown() {
        StringBuilder result = new StringBuilder();
        appendRow(result, header);
        result.append('\n');
        appendAlignmentRow(result);
        for (List<Element> row : rows) {
            result.append('\n');
            appendRow(result, row);
        }
        return result.toString();
    }

    /**
     * Добавляет строку таблицы с учётом ширины и выравнивания столбцов.
     *
     * @param result формируемая строка
     * @param row элементы строки
     */
    private void appendRow(StringBuilder result, List<Element> row) {
        result.append("| ");
        for (int i = 0; i < row.size(); i++) {
            String content = row.get(i).toMarkdown();
            result.append(padCell(content, columnWidths[i], alignments[i]));
            result.append(" | ");
        }
        result.setLength(result.length() - 1);
    }

    /**
     * Дополняет содержимое ячейки пробелами до необходимой ширины.
     *
     * @param content содержимое ячейки
     * @param width необходимая ширина
     * @param alignment выравнивание содержимого
     * @return дополненное содержимое ячейки
     */
    private String padCell(String content, int width, int alignment) {
        int padding = width - content.length();
        int leftPadding = switch (alignment) {
            case ALIGN_RIGHT -> padding;
            case ALIGN_CENTER -> padding / 2;
            default -> 0;
        };
        int rightPadding = padding - leftPadding;
        return " ".repeat(leftPadding) + content + " ".repeat(rightPadding);
    }

    /**
     * Добавляет строку, определяющую выравнивание столбцов.
     * Для правого выравнивания после последовательности дефисов
     * добавляется двоеточие, для центрального — с обеих сторон.
     *
     * @param result формируемая строка
     */
    private void appendAlignmentRow(StringBuilder result) {
        result.append("|");
        for (int i = 0; i < alignments.length; i++) {
            int width = Math.max(3, columnWidths[i]);
            switch (alignments[i]) {
                case ALIGN_LEFT -> result.append(":").append("-".repeat(width)).append(" ");
                case ALIGN_CENTER -> result.append(":").append("-".repeat(width)).append(":");
                case ALIGN_RIGHT -> result.append(" ").append("-".repeat(width)).append(":");
                default -> throw new IllegalStateException(
                        "Неизвестное выравнивание столбцов"
                );
            }
            result.append("|");
        }
    }

    /**
     * Строитель таблиц Markdown.
     * Позволяет постепенно добавлять строки и настраивать
     * выравнивание столбцов и максимальное количество строк данных.
     */
    public static class Builder {
        private List<Element> header;
        private final List<List<Element>> rows = new ArrayList<>();
        private int[] alignments;
        private int rowLimit = Integer.MAX_VALUE;

        /**
         * Создаёт пустой строитель таблицы.
         */
        public Builder() {
        }

        /**
         * Устанавливает выравнивание столбцов.
         * Количество значений выравнивания должно совпадать
         * с количеством столбцов, если заголовок уже добавлен.
         *
         * @param alignments выравнивание столбцов
         * @return текущий строитель таблицы
         * @throws NullPointerException если массив равен null
         * @throws IllegalArgumentException если количество или
         *         значение выравниваний некорректно
         */
        public Builder withAlignments(int... alignments) {
            Objects.requireNonNull(alignments);
            if (alignments.length == 0) {
                throw new IllegalArgumentException(
                        "Требуется хотя бы одно выравнивание"
                );
            }
            if (header != null && alignments.length != header.size()) {
                throw new IllegalArgumentException(
                        "Количество элементов выравнивания должно " +
                                "соответствовать количеству столбцов"
                );
            }
            for (int alignment : alignments) {
                if (alignment != ALIGN_LEFT
                        && alignment != ALIGN_CENTER
                        && alignment != ALIGN_RIGHT) {
                    throw new IllegalArgumentException(
                            "Неизвестное выравнивание столбца: " + alignment
                    );
                }
            }
            this.alignments = alignments.clone();
            return this;
        }

        /**
         * Устанавливает максимальное количество строк данных.
         * Заголовок не учитывается при подсчёте строк.
         *
         * @param rowLimit максимальное количество строк данных
         * @return текущий строитель таблицы
         * @throws IllegalArgumentException если лимит не положительный
         *         или меньше текущего количества строк
         */
        public Builder withRowLimit(int rowLimit) {
            if (rowLimit <= 0) {
                throw new IllegalArgumentException(
                        "Лимит на количество строк должен быть положительным"
                );
            }
            if (rows.size() > rowLimit) {
                throw new IllegalArgumentException(
                        "Лимит строк не может быть меньше текущего количества строк"
                );
            }
            this.rowLimit = rowLimit;
            return this;
        }

        /**
         * Добавляет строку в таблицу.
         * Первая добавленная строка становится заголовком.
         * Последующие строки добавляются в область данных.
         * Объекты типа {@link Element} сохраняются без изменений.
         * Остальные значения преобразуются в {@link Text} с помощью
         * {@link String#valueOf(Object)}.
         *
         * @param values значения ячеек строки
         * @return текущий строитель таблицы
         * @throws NullPointerException если массив или его элемент
         *         равен null
         * @throws IllegalArgumentException если строка не содержит
         *         ячеек, количество ячеек не совпадает с заголовком
         *         или превышен лимит строк
         */
        public Builder addRow(Object... values) {
            Objects.requireNonNull(values);

            if (values.length == 0) {
                throw new IllegalArgumentException(
                        "Строка таблицы должна содержать как минимум одну ячейку"
                );
            }
            if (header == null) {
                if (alignments != null
                        && alignments.length != values.length) {
                    throw new IllegalArgumentException(
                            "Количество элементов выравнивания должно " +
                                    "соответствовать количеству столбцов"
                    );
                }
            } else {
                if (values.length != header.size()) {
                    throw new IllegalArgumentException(
                            "Количество ячеек в строке должно совпадать с количеством столбцов"
                    );
                }

                if (rows.size() >= rowLimit) {
                    throw new IllegalStateException(
                            "Превышен лимит строк в таблице"
                    );
                }
            }
            List<Element> row = new ArrayList<>(values.length);
            for (Object value : values) {
                Objects.requireNonNull(value);
                if (value instanceof Element element) {
                    row.add(element);
                } else {
                    row.add(new Text(String.valueOf(value)));
                }
            }
            if (header == null) {
                header = List.copyOf(row);
                if (alignments == null) {
                    alignments = new int[values.length];
                }
            } else {
                rows.add(List.copyOf(row));
            }
            return this;
        }

        /**
         * Создаёт неизменяемую таблицу на основе текущего содержимого.
         * Вызов метода не изменяет состояние строителя.
         * Его можно использовать повторно для создания новых таблиц.
         *
         * @return созданная таблица
         * @throws IllegalStateException если заголовок не был добавлен
         */
        public Table build() {
            if (header == null) {
                throw new IllegalStateException(
                        "Таблица должна содержать заголовок"
                );
            }
            return new Table(header, rows, alignments);
        }
    }
}