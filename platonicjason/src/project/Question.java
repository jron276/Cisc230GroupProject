package project;

import java.util.ArrayList;
import java.util.List;

/*
 * CISC230 Semester Project - Sustainability Trivia Game
 * Team members: Jack, Myles Pacyga, Jose, Aaron
 *
 * STARTER VERSION - Jose owns the question bank and can expand this class.
 */

/** One sustainability trivia question, either multiple choice or true/false. */
public class Question {
    private final String topic;
    private final QuestionType type;
    private final DifficultyLevel difficulty;
    private final String text;
    private final ArrayList<String> options;
    private final int correctIndex;
    private final String explanation;

    /** Multiple-choice question with exactly four options. correctIndex is 0 for A ... 3 for D. */
    public Question(String topic, DifficultyLevel difficulty, String text,
                    List<String> options, int correctIndex, String explanation) {
        this(topic, QuestionType.MULTIPLE_CHOICE, difficulty, text, options, correctIndex, explanation);
    }

    /** True/false question. The options are always "True" and "False". */
    public Question(String topic, DifficultyLevel difficulty, String text,
                    boolean answerIsTrue, String explanation) {
        this(topic, QuestionType.TRUE_FALSE, difficulty, text,
                List.of("True", "False"), answerIsTrue ? 0 : 1, explanation);
    }

    private Question(String topic, QuestionType type, DifficultyLevel difficulty, String text,
                     List<String> options, int correctIndex, String explanation) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("A question needs text.");
        }
        if (options == null || options.size() != type.getChoiceCount()) {
            throw new IllegalArgumentException(type + " questions need "
                    + type.getChoiceCount() + " options.");
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("The correct answer must be one of the options.");
        }
        this.topic = topic == null ? "" : topic.trim();
        this.type = type;
        this.difficulty = difficulty;
        this.text = text.trim();
        this.options = new ArrayList<>(options);
        this.correctIndex = correctIndex;
        this.explanation = explanation == null ? "" : explanation.trim();
    }

    public String getTopic() {
        return topic;
    }
    public QuestionType getType() {
        return type;
    }
    public DifficultyLevel getDifficulty() {
        return difficulty;
    }
    public String getText() {
        return text;
    }
    /** Returns a copy so other classes cannot change this question's options. */
    public ArrayList<String> getOptions() {
        return new ArrayList<>(options);
    }
    public int getCorrectIndex() {
        return correctIndex;
    }
    public String getCorrectAnswerText() {
        return options.get(correctIndex);
    }
    public String getExplanation() {
        return explanation;
    }
    public boolean hasExplanation() {
        return !explanation.isEmpty();
    }

    @Override
    public String toString() {
        return "[" + type + ", " + difficulty + "] " + text;
    }
}
