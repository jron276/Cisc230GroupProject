package project;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * CISC230 Semester Project - Sustainability Trivia Game
 * Team members: Jack, Myles Pacyga, Jose, Aaron
 */

/**
 * Abstract superclass for every game mode (Rampage and Timed Heist).
 *
 * It holds what all modes share: the player, the chosen difficulty and the list of
 * questions (aggregation: a game manages a collection of Question objects and a Player).
 * Each mode extends this class and fills in its own rules through the abstract methods.
 *
 * The GUI can keep a TriviaGame reference to either mode and call submitAnswer(),
 * isOver() and getFinalScore(); Java runs the subclass's version (polymorphism).
 */
public abstract class TriviaGame {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Player player;
    private final DifficultyLevel difficulty;
    private final ArrayList<Question> questions;
    private int currentIndex;

    /**
     * Shuffles a copy of the question list so questions come in a new order each game
     * and never repeat within one game.
     */
    protected TriviaGame(String playerName, DifficultyLevel difficulty, List<Question> questionBank) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Choose a difficulty level.");
        }
        if (questionBank == null || questionBank.isEmpty()) {
            throw new IllegalArgumentException("There are no questions to play.");
        }
        this.player = new Player(playerName); // Player rejects a blank name.
        this.difficulty = difficulty;
        this.questions = new ArrayList<>(questionBank);
        Collections.shuffle(this.questions);
        this.currentIndex = 0;
    }

    // ----- Rules each game mode must define -----

    /** Checks the player's choice for the current question, updates the score and moves on. */
    public abstract Answer submitAnswer(int selectedIndex);

    /** True once this mode's ending condition has been reached. */
    public abstract boolean isOver();

    /** The score that goes on the leaderboard. */
    public abstract int getFinalScore();

    /** Name of the mode, shown on screens and saved with results. */
    public abstract String getModeName();

    // ----- Shared behavior every mode reuses -----

    /** The question waiting for an answer, or null when every question has been used. */
    public Question getCurrentQuestion() {
        if (!hasMoreQuestions()) {
            return null;
        }
        return questions.get(currentIndex);
    }

    public boolean hasMoreQuestions() {
        return currentIndex < questions.size();
    }

    /** 1 for the first question, 2 for the second, and so on. */
    public int getQuestionNumber() {
        return currentIndex + 1;
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    /**
     * Shared answer step for subclasses: builds an Answer for the current question,
     * records it on the player and moves to the next question.
     */
    protected Answer checkAnswer(int selectedIndex) {
        Question current = getCurrentQuestion();
        if (current == null) {
            throw new IllegalStateException("No question is waiting for an answer.");
        }
        Answer answer = new Answer(current, selectedIndex);
        player.recordAnswer(answer.isCorrect(), false);
        currentIndex++;
        return answer;
    }

    /** Subclasses use this to add or remove cash. Other classes only read the player's data. */
    protected Player getPlayer() {
        return player;
    }

    public String getPlayerName() {
        return player.getName();
    }
    public DifficultyLevel getDifficulty() {
        return difficulty;
    }
    public int getCorrectCount() {
        return player.getCorrect();
    }
    public int getIncorrectCount() {
        return player.getIncorrect();
    }
    public int getAnsweredCount() {
        return player.getQuestionsPlayed();
    }

    /**
     * One line describing a finished game: name|mode|difficulty|score|date.
     * TODO (Jose): use this, or a GameResult class built from these getters,
     * when saving results to the leaderboard file.
     */
    public String toResultRecord() {
        return getPlayerName() + "|" + getModeName() + "|" + difficulty + "|"
                + getFinalScore() + "|" + LocalDateTime.now().format(DATE_FORMAT);
    }
}
