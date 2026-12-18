package io.github.clagomess.tomato.ui.component.syntaxtextarea;

import io.github.clagomess.tomato.io.http.MediaType;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

class TomatoRSyntaxTextAreaTest {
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
