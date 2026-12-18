package project;

import java.util.List;

/*
 * CISC230 Semester Project - Sustainability Trivia Game
 * Team members: Jack, Myles Pacyga, Jose, Aaron
 * Timed Heist mode: Myles Pacyga
 */

/**
 * Timed Heist mode (the project's Time-Based Mode).
 *
 * One countdown for the whole run. Every correct answer adds loot; a wrong answer
 * leaves that question's loot behind. Every few questions is a "special target"
 * worth extra. The game ends when the timer reaches zero, or early if the player
 * answers every question ("vault cleared", which pays a bonus if at least 75% were correct).
 *
 * The difficulty picks the hacker. A better hacker gives more time but takes a
 * bigger cut of the loot. The leaderboard score is the cash the player keeps.
 *
 *   Difficulty  Hacker   Time   Hacker's cut
 *   EASY        Expert   120 s  40%
 *   MEDIUM      Decent    90 s  25%
 *   HARD        Rookie    60 s  10%
 *
 * This class has no JavaFX code. HeistScreen calls tick() once per second and
 * submitAnswer() when a button is clicked, then reads the getters to redraw.
 */
public class HeistGame extends TriviaGame {
    /** Loot for a correct multiple-choice answer. */
    public static final int MULTIPLE_CHOICE_LOOT = 500;
    /** True/false is a 50/50 guess, so it pays less. */
    public static final int TRUE_FALSE_LOOT = 300;
    /** Extra loot for answering a special target correctly. */
    public static final int SPECIAL_TARGET_BONUS = 250;
    /** Every 4th question is a special target. */
    public static final int SPECIAL_TARGET_EVERY = 4;
    /** Bonus for answering every question before time runs out. */
    public static final int VAULT_CLEARED_BONUS = 1000;
    /** The vault bonus needs at least this many percent correct, so rushing wrong answers earns nothing. */
    public static final int VAULT_BONUS_MIN_PERCENT = 75;

    private final int timeLimit;
    private final int cutPercent;
    private int secondsLeft;
    private int specialTargetsSecured;
    private boolean vaultCleared;
    private boolean finished;

    public HeistGame(String playerName, DifficultyLevel difficulty, List<Question> questions) {
        super(playerName, difficulty, questions);
        this.timeLimit = timeLimitFor(difficulty);
        this.cutPercent = cutPercentFor(difficulty);
        this.secondsLeft = timeLimit;
    }

    // ----- Difficulty rules -----
    // These are static because they depend only on the difficulty, not on any one game.
    // The setup screen needs them to describe each hacker before a game exists.

    public static int timeLimitFor(DifficultyLevel difficulty) {
        return switch (difficulty) {
            case EASY -> 120;
            case MEDIUM -> 90;
            case HARD -> 60;
        };
    }

    public static int cutPercentFor(DifficultyLevel difficulty) {
        return switch (difficulty) {
            case EASY -> 40;
            case MEDIUM -> 25;
            case HARD -> 10;
        };
    }

    public static String hackerNameFor(DifficultyLevel difficulty) {
        return switch (difficulty) {
            case EASY -> "Expert";
            case MEDIUM -> "Decent";
            case HARD -> "Rookie";
        };
    }

    // ----- Timer -----

    /** Called once per second by the screen. Ends the heist when time reaches zero. */
    public void tick() {
        if (finished) {
            return;
        }
        secondsLeft--;
        if (secondsLeft <= 0) {
            secondsLeft = 0;
            finished = true;
        }
    }

    // ----- Answers and loot -----

    /** True when the current question is a special target. */
    public boolean isSpecialTarget() {
        return hasMoreQuestions() && getQuestionNumber() % SPECIAL_TARGET_EVERY == 0;
    }

    /** How much the current question is worth if answered correctly. */
    public int getCurrentLootValue() {
        Question current = getCurrentQuestion();
        if (current == null) {
            return 0;
        }
        int value;
        if (current.getType() == QuestionType.TRUE_FALSE) {
            value = TRUE_FALSE_LOOT;
        } else {
            value = MULTIPLE_CHOICE_LOOT;
        }
        if (isSpecialTarget()) {
            value += SPECIAL_TARGET_BONUS;
        }
        return value;
    }

    @Override
    public Answer submitAnswer(int selectedIndex) {
        if (finished) {
            throw new IllegalStateException("The heist is already over.");
        }
        // Read the value before checkAnswer() moves on to the next question.
        int value = getCurrentLootValue();
        boolean special = isSpecialTarget();

        Answer answer = checkAnswer(selectedIndex);
        if (answer.isCorrect()) {
            getPlayer().giveCash(value);
            if (special) {
                specialTargetsSecured++;
            }
        }
        // A wrong answer has no penalty: that question's loot is simply left behind.

        if (!hasMoreQuestions()) {
            vaultCleared = true;
            if (earnedVaultBonus()) {
                getPlayer().giveCash(VAULT_CLEARED_BONUS);
            }
            finished = true;
        }
        return answer;
    }

    /** True when the vault was cleared with enough correct answers to earn the bonus. */
    public boolean earnedVaultBonus() {
        return vaultCleared && getCorrectCount() * 100 >= getAnsweredCount() * VAULT_BONUS_MIN_PERCENT;
    }

    /** Leave with current loot without awarding a vault bonus. */
    void endRun() {
        finished = true;
    }

    @Override
    public boolean isOver() {
        return finished;
    }

    /** Cash kept after the hacker's cut. This is the leaderboard score. */
    @Override
    public int getFinalScore() {
        return getLoot() - getHackerCut();
    }

    @Override
    public String getModeName() {
        return "Timed Heist";
    }

    // ----- Getters for the screen -----

    /** Total loot collected so far, including bonuses, before the hacker's cut. */
    public int getLoot() {
        return (int) getPlayer().getCash();
    }

    /** The hacker's share of the loot, in dollars. */
    public int getHackerCut() {
        return getLoot() * cutPercent / 100;
    }

    public int getSecondsLeft() {
        return secondsLeft;
    }
    public int getTimeLimit() {
        return timeLimit;
    }
    public int getCutPercent() {
        return cutPercent;
    }
    public String getHackerName() {
        return hackerNameFor(getDifficulty());
    }
    public int getSpecialTargetsSecured() {
        return specialTargetsSecured;
    }
    public boolean isVaultCleared() {
        return vaultCleared;
    }
}
