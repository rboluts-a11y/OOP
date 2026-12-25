package org.example;

import java.util.Objects;

/**
 * Блок исходного кода в Markdown.
 * Поддерживает указание языка программирования
 * и сохраняет исходное содержимое без изменений.
 */
public class CodeBlock extends Element {
    private final String content;
    private final String language;

    /**
     * Создаёт блок кода.
     *
     * @param content исходный код
     * @param language язык программирования
     */
    public CodeBlock(String content, String language) {
        this.content = Objects.requireNonNull(
                content,
                "Содержимое блока кода не должно быть null"
        );
        this.language = Objects.requireNonNull(
                language,
                "Язык программирования не должен быть null"
        );
    }

    /**
     * Определяет необходимую длину ограждения блока кода.
     * Ограждение должно быть длиннее любой последовательности обратных кавычек в содержимом.
     * Но не менее трёх.
     *
     * @return длина ограждения
     */
    private int getFenceLength() {
        int maxSequence = 2;
        int currentSequence = 0;
        for (int i = 0; i < content.length(); i++) {
            if (content.charAt(i) == '`') {
                currentSequence++;
                maxSequence = Math.max(maxSequence, currentSequence);
            } else {
                currentSequence = 0;
            }
        }
        return maxSequence + 1;
    }

    /**
     * Преобразует блок кода в Markdown.
     *
     * @return Markdown-представление блока кода
     */
    @Override
    public String toMarkdown() {
        String fence = "`".repeat(getFenceLength());
        StringBuilder result = new StringBuilder();
        result.append(fence).append(language).append('\n');
        result.append(content);
        if (!content.endsWith("\n")) {
            result.append('\n');
        }
        result.append(fence);
        return result.toString();
    }

    /**
     * Проверяет равенство блоков кода.
     *
     * @param obj объект для сравнения
     * @return true, если блоки имеют одинаковое содержимое и язык
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        CodeBlock codeBlock = (CodeBlock) obj;
        return content.equals(codeBlock.content) && language.equals(codeBlock.language);
    }

    /**
     * Вычисляет хеш-код блока кода.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), content, language);
    }
}