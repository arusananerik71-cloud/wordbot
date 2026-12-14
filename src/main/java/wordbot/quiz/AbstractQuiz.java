package wordbot.quiz;

import wordbot.model.Question;
import wordbot.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class AbstractQuiz implements Quiz {
    private final List<Question> questions;
    private final List<Question> mistakes = new ArrayList<>();
    private int current = 0;
    private int correct = 0;

    protected AbstractQuiz(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException();
        }
        this.questions = List.copyOf(questions);
    }

    @Override
    public Question getCurrentQuestion() {
        if (isFinished()) {
            throw new IllegalStateException();
        }
        return questions.get(current);
    }

    @Override
    public boolean answer(int optionIndex) {
        Question q = getCurrentQuestion();
        if (optionIndex < 0 || optionIndex >= q.getOptions().size()) {
            throw new IllegalArgumentException();
        }
        boolean ok = q.isCorrect(optionIndex);
        if (ok) {
            correct++;
        } else {
            mistakes.add(q);
        }
        current++;
        return ok;
    }

    @Override
    public boolean isFinished() {
        return current >= questions.size();
    }

    @Override
    public boolean isPassed() {
        return isFinished() && mistakes.isEmpty();
    }

    @Override
    public int getNumber() {
        return current + 1;
    }

    @Override
    public int getSize() {
        return questions.size();
    }

    @Override
    public int getCorrectCount() {
        return correct;
    }

    @Override
    public List<Question> getMistakes() {
        return Collections.unmodifiableList(mistakes);
    }

    @Override
    public void applyProgress(User user) {
    }

    @Override
    public QuizOutcome buildFailureOutcome(String feedback) {
        return buildCompletionOutcome(null, feedback);
    }

    @Override
    public QuizOutcome buildCompletionOutcome(User user, String feedback) {
        int percent = correct * 100 / questions.size();
        StringBuilder sb = new StringBuilder(feedback == null ? "" : feedback);
        sb.append("<b>Результат: ").append(correct).append(" из ").append(questions.size())
          .append(" (").append(percent).append("%)</b>");
        if (!mistakes.isEmpty()) {
            sb.append("\n\nОшибки:\n");
            int shown = 0;
            for (Question m : mistakes) {
                if (shown++ == 10) {
                    sb.append("…и ещё ").append(mistakes.size() - 10);
                    break;
                }
                sb.append("• ").append(esc(m.getWord().getForeign()))
                  .append(" — ").append(esc(m.getCorrectAnswer())).append('\n');
            }
        }
        return new QuizOutcome(sb.toString(), List.of(
                new QuizOutcome.Action("🔄 Ещё раз", getRetryCommand()),
                new QuizOutcome.Action("🏠 В меню", "menu")
        ));
    }

    protected static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
