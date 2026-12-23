package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ImageTest {
    @Test
    void imageReturnsCorrectMarkdown() {
        Image image = new Image(
                "https://example.com/cat.png",
                "Cat"
        );
        assertEquals(
                "![Cat](https://example.com/cat.png)",
                image.toMarkdown()
        );
    }

    @Test
    void imageSupportsEmptyAltText() {
        Image image = new Image(
                "https://example.com/decoration.png",
                ""
        );
        assertEquals(
                "![](https://example.com/decoration.png)",
                image.toMarkdown()
        );
    }

    @Test
    void imageSupportsAltTextWithSpaces() {
        Image image = new Image(
                "https://example.com/cat.png",
                "A cute little cat"
        );
        assertEquals(
                "![A cute little cat](https://example.com/cat.png)",
                image.toMarkdown()
        );
    }

    @Test
    void imageSupportsUrlWithPathAndQueryParameters() {
        Image image = new Image(
                "https://example.com/images/cat.png?size=large",
                "Cat"
        );
        assertEquals(
                "![Cat](https://example.com/images/cat.png?size=large)",
                image.toMarkdown()
        );
    }

    @Test
    void imageSupportsRelativeUrl() {
        Image image = new Image(
                "/images/cat.png",
                "Cat"
        );
        assertEquals(
                "![Cat](/images/cat.png)",
                image.toMarkdown()
        );
    }

    @Test
    void imageSupportsUrlWithFragment() {
        Image image = new Image(
                "https://example.com/gallery#cat",
                "Cat"
        );
        assertEquals(
                "![Cat](https://example.com/gallery#cat)",
                image.toMarkdown()
        );
    }

    @Test
    void constructorRejectsNullUrl() {
        assertThrows(
                NullPointerException.class,
                () -> new Image(null, "Cat")
        );
    }

    @Test
    void constructorRejectsNullAltText() {
        assertThrows(
                NullPointerException.class,
                () -> new Image("https://example.com/cat.png", null)
        );
    }

    @Test
    void constructorRejectsEmptyUrl() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Image("", "Cat")
        );
    }

    @Test
    void equalImagesAreEqual() {
        Image first = new Image(
                "https://example.com/cat.png",
                "Cat"
        );
        Image second = new Image(
                "https://example.com/cat.png",
                "Cat"
        );
        assertEquals(first, second);
    }

    @Test
    void imagesWithDifferentUrlsAreNotEqual() {
        Image first = new Image(
                "https://example.com/cat.png",
                "Cat"
        );
        Image second = new Image(
                "https://example.com/dog.png",
                "Cat"
        );
        assertNotEquals(first, second);
    }

    @Test
    void imagesWithDifferentAltTextsAreNotEqual() {
        Image first = new Image(
                "https://example.com/image.png",
                "Cat"
        );
        Image second = new Image(
                "https://example.com/image.png",
                "Dog"
        );
        assertNotEquals(first, second);
    }

    @Test
    void imageIsNotEqualToNull() {
        Image image = new Image(
                "https://example.com/cat.png",
                "Cat"
        );
        assertNotEquals(null, image);
    }

    @Test
    void imageIsNotEqualToObjectOfAnotherType() {
        Image image = new Image(
                "https://example.com/cat.png",
                "Cat"
        );
        assertNotEquals("Cat", image);
    }

    @Test
    void equalImagesHaveSameHashCode() {
        Image first = new Image(
                "https://example.com/cat.png",
                "Cat"
        );
        Image second = new Image(
                "https://example.com/cat.png",
                "Cat"
        );
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void toStringReturnsMarkdown() {
        Image image = new Image(
                "https://example.com/cat.png",
                "Cat"
        );
        assertEquals(
                "![Cat](https://example.com/cat.png)",
                image.toString()
        );
    }
}