package wordbot.quiz;

import java.util.List;
import java.util.Objects;

public final class QuizOutcome {
    public static final class Action {
        private final String label;
        private final String command;

        public Action(String label, String command) {
            if (label == null || label.isBlank() || command == null || command.isBlank()) {
                throw new IllegalArgumentException();
            }
            this.label = label;
            this.command = command;
        }

        public String getLabel() {
            return label;
        }

        public String getCommand() {
            return command;
        }
    }

    private final String text;
    private final List<Action> actions;

    public QuizOutcome(String text, List<Action> actions) {
        this.text = Objects.requireNonNull(text);
        this.actions = List.copyOf(actions);
    }

    public String getText() {
        return text;
    }

    public List<Action> getActions() {
        return actions;
    }
}
