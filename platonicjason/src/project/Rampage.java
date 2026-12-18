package project;

import java.util.Objects;
import java.util.Random;

/**
 * Controls a single-player run. The question provider checks the selected option.
 * The view supplies elapsed seconds. Neither answers nor JavaFX are stored here.
 */
public final class Rampage {
    public enum Status { IN_PROGRESS, RAMPAGE_PASSED, WASTED }

    /** Actual changes after applying the cash and HP floors, before survival rewards. */
    public record Answer(boolean correct, boolean timedOut, int cashChange, int healthLost) {}

/** Stores the completed run and its final scoring breakdown. */
public record Result(String name, Status status, int stars,
                     int correct, int incorrect, int timeouts,
                     int bonusCorrect, int health,
                     int cashBeforeBonuses, int healthBonus,
                     int cashBonus, int completionBonus,
                     int wastedDeduction, int finalCash) {

    public int questionsPlayed() {
        return correct + incorrect + timeouts;
    }
}

    private static final int CASH_PER_HP = 10;
    private static final int COMPLETION_REWARD = 500;
    private static final double CASH_BONUS_RATE = 0.025;
    // Percentage of remaining cash lost when the player is WASTED.
    private static final double WASTED_DEDUCTION_RATE = 0.05;

    private final Player player;
    private final Round.Difficulty startingDifficulty;
    private final Random random;
    private Scoring activeOffer;
    private int bonusCorrect;
    private Result result;

    public Rampage(String name) {
        this(name, Round.Difficulty.EASY, new Random());
    }

    /** A seeded Random makes it possible to replay the same payout sequence in tests. */
    public Rampage(String name, Random random) {
        this(name, Round.Difficulty.EASY, random);
    }

    public Rampage(String name, Round.Difficulty difficulty) {
        this(name, difficulty, new Random());
    }

    public Rampage(String name, Round.Difficulty difficulty, Random random) {
        startingDifficulty = Objects.requireNonNull(difficulty);
        player = new Player(name);
        this.random = Objects.requireNonNull(random);
    }

    public Round.Difficulty getStartingDifficulty() {
        return startingDifficulty;
    }

    public String getName() {
        return player.getName();
    }
    public int getHealth() {
        return player.getHealth();
    }
    public int getCash() {
        return (int) player.getCash();
    }
    public int getCorrect() {
        return player.getCorrect();
    }
    public int getIncorrect() {
        return player.getIncorrect();
    }
    public int getTimeouts() {
        return player.getTimeouts();
    }
    public boolean isOver() {
        return result != null;
    }

    public Status getStatus() {
        return isOver() ? result.status() : Status.IN_PROGRESS;
    }

    /** Current or upcoming prompt, or the last one played once the run ends. */
    public int getQuestionNumber() {
        return player.getQuestionsPlayed() + (isOver() ? 0 : 1);
    }

    public Round getRound() {
        return Round.forQuestion(getQuestionNumber(), startingDifficulty);
    }

    /** Start a prompt, using true for true/false and false for multiple choice. */
    public Scoring beginQuestion(boolean trueFalse) {
        if (isOver() || activeOffer != null) {
            throw new IllegalStateException("Cannot start another question now.");
        }
        Round round = getRound();
        activeOffer = Scoring.rampageOffer(round, trueFalse, getQuestionNumber(), random);
        return activeOffer;
    }

    /** Resolve a question exactly once. A stale click cannot score the next prompt. */
    public Answer submitAnswer(Scoring offer, boolean correct, double seconds) {
        if (offer == null || offer != activeOffer) {
            throw new IllegalStateException("This question is no longer active.");
        }
        int change = offer.cashChange(correct, seconds);
        boolean timedOut = seconds >= offer.getTimeLimit();
        boolean earned = correct && !timedOut;
        int oldCash = getCash();
        int oldHealth = getHealth();
        Round round = getRound();

        activeOffer = null;
        player.recordAnswer(earned, timedOut);
        player.giveCash(change);
        if (!earned) {
            player.receiveDamage(round.getDamage());
        } else if (offer.isBonus()) {
            bonusCorrect++;
        }

        Answer feedback = new Answer(earned, timedOut, getCash() - oldCash, oldHealth - getHealth());
        // Zero HP on question 22 still means WASTED.
        if (!player.isAlive()) {
            finish(Status.WASTED, round);
        } else if (player.getQuestionsPlayed() == Round.TOTAL_QUESTIONS) {
            finish(Status.RAMPAGE_PASSED, round);
        }
        return feedback;
    }

    /** Escape ends the run with the same deduction as losing all health. */
    public void endRun() {
        if (!isOver()) {
            activeOffer = null;
            finish(Status.WASTED, getRound());
        }
    }

    public Answer timeOut(Scoring offer) {
        return submitAnswer(offer, false, offer.getTimeLimit());
    }

    /** Applies survival bonuses or the WASTED deduction once. */
    private void finish(Status status, Round round) {
        int base = getCash();
        int healthBonus = 0;
        int cashBonus = 0;
        int completionBonus = 0;
        int wastedDeduction = 0;

        if (status == Status.RAMPAGE_PASSED) {
            healthBonus = getHealth() * CASH_PER_HP;
            cashBonus = (int) Math.round(base * CASH_BONUS_RATE);
            completionBonus = COMPLETION_REWARD;

            player.giveCash(healthBonus + cashBonus + completionBonus);

        } else if (status == Status.WASTED) {
            wastedDeduction = (int) Math.round(
                    base * WASTED_DEDUCTION_RATE);

            player.giveCash(-wastedDeduction);
        }

        result = new Result(getName(), status, round.getStars(),
                getCorrect(), getIncorrect(), getTimeouts(),
                bonusCorrect, getHealth(), base, healthBonus,
                cashBonus, completionBonus, wastedDeduction,
                getCash());
    }

    /** Partial runs cannot be submitted as completed scores. */
    public Result getResult() {
        if (!isOver()) {
            throw new IllegalStateException("The run is still in progress.");
        }
        return result;
    }

    /** Reset the same player and invalidate any timer belonging to the last run. */
    public void restart() {
        player.reset();
        bonusCorrect = 0;
        activeOffer = null;
        result = null;
    }
}
