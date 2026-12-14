package wordbot.bot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Screen {
    public static final class Button {
        private final String label;
        private final String data;

        public Button(String label, String data) {
            if (label == null || label.isBlank() || data == null || data.isBlank()) {
                throw new IllegalArgumentException();
            }
            this.label = label;
            this.data = data;
        }

        public String getLabel() {
            return label;
        }

        public String getData() {
            return data;
        }
    }

    private final String text;
    private final List<List<Button>> rows = new ArrayList<>();

    public Screen(String text) {
        this.text = Objects.requireNonNull(text);
    }

    public Screen row(String label, String data) {
        rows.add(List.of(new Button(label, data)));
        return this;
    }

    public Screen row(String label1, String data1, String label2, String data2) {
        rows.add(List.of(new Button(label1, data1), new Button(label2, data2)));
        return this;
    }

    public String getText() {
        return text;
    }

    public List<List<Button>> getRows() {
        return Collections.unmodifiableList(rows);
    }
}
