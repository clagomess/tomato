package io.github.clagomess.tomato.ui.component.syntaxtextarea;

import io.github.clagomess.tomato.io.http.MediaType;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

class TomatoRSyntaxTextAreaTest {
    private static Stream<Arguments> setSyntaxStyle_params() {
        return Stream.of(
                Arguments.of("application/javascript", SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT),
                Arguments.of("application/javascript; charset=utf-8", SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT),
                Arguments.of("application/json", SyntaxConstants.SYNTAX_STYLE_JSON),
                Arguments.of("application/json; charset=utf-8", SyntaxConstants.SYNTAX_STYLE_JSON),
                Arguments.of("text/css", SyntaxConstants.SYNTAX_STYLE_CSS),
                Arguments.of("text/css; charset=utf-8", SyntaxConstants.SYNTAX_STYLE_CSS),
                Arguments.of("text/html", SyntaxConstants.SYNTAX_STYLE_HTML),
                Arguments.of("text/html; charset=utf-8", SyntaxConstants.SYNTAX_STYLE_HTML),
                Arguments.of("text/xml", SyntaxConstants.SYNTAX_STYLE_XML),
                Arguments.of("text/xml; charset=utf-8", SyntaxConstants.SYNTAX_STYLE_XML),
                Arguments.of("application/xml", SyntaxConstants.SYNTAX_STYLE_XML),
                Arguments.of("application/xml; charset=utf-8", SyntaxConstants.SYNTAX_STYLE_XML),
                Arguments.of("image/svg+xml", SyntaxConstants.SYNTAX_STYLE_XML),
                Arguments.of("image/svg+xml; charset=utf-8", SyntaxConstants.SYNTAX_STYLE_XML),
                Arguments.of("application/soap+xml", SyntaxConstants.SYNTAX_STYLE_XML),
                Arguments.of("application/soap+xml; charset=utf-8; action=\"urn:example\"", SyntaxConstants.SYNTAX_STYLE_XML),
                Arguments.of("text/plain", SyntaxConstants.SYNTAX_STYLE_NONE),
                Arguments.of("application/octet-stream", SyntaxConstants.SYNTAX_STYLE_NONE),
                Arguments.of("*/*", SyntaxConstants.SYNTAX_STYLE_NONE)
        );
    }

    @ParameterizedTest
    @MethodSource("setSyntaxStyle_params")
    void setSyntaxStyle(String contentType, String expectedSyntaxStyle) {
        var textArea = new TomatoRSyntaxTextArea();

        textArea.setSyntaxStyle(new MediaType(contentType));

        assertThat(textArea.getSyntaxEditingStyle()).isEqualTo(expectedSyntaxStyle);
    }

    @Test
    void setText_whenLineWrapAndHugeToken_notFreeze() throws IOException {
        String json = readResource("/echo-server/large-file.json");

        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> SwingUtilities.invokeAndWait(() -> {
            try {
                var textArea = new TomatoRSyntaxTextArea();
                textArea.setLineWrap(true);
                textArea.setSyntaxStyle(MediaType.APPLICATION_JSON);
                textArea.setSize(800, 600);

                textArea.setText(json);
                textArea.setSize(800, 600);

                assertThat(textArea.getPreferredSize().height).isGreaterThan(600);
                assertThat(textArea.modelToView2D(json.length() / 2)).isNotNull();
            } catch (BadLocationException e) {
                throw new IllegalStateException(e);
            }
        }));
    }

    private static String readResource(String path) throws IOException {
        try (InputStream is = Objects.requireNonNull(
                TomatoRSyntaxTextAreaTest.class.getResourceAsStream(path)
        )) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
