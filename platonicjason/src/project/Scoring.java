package project;

import java.util.Objects;
import java.util.Random;

/**
 * One timed cash offer. Both modes can use this class without JavaFX or a Player.
 * Create it once per prompt so refreshing the timer never rerolls the reward.
 */
public final class Scoring {
    public static final int MIN_PAYOUT = 200;
    public static final int MAX_PAYOUT = 1000;
    public static final int FULL_SECONDS = 2;
    public static final int BONUS_EXTRA = 100;
    private static final int RANGE_WIDTH = 50;

    private final int startingPayout;
    private final int timeLimit;
    private final boolean bonus;

    public Scoring(Round.Difficulty difficulty, int timeLimit, boolean bonus, Random random) {
        this(switch (Objects.requireNonNull(difficulty)) {
            case EASY -> 800;
            case MEDIUM -> 825;
            case HARD -> 850;
        }, MAX_PAYOUT, timeLimit, bonus, random);
    }

    /** Rampage rewards depend only on the current wanted level. */
    public static Scoring rampageOffer(Round round, boolean trueFalse, int number, Random random) {
        return new Scoring(800 + 50 * (round.getStars() - 1), 1200,
                round.getTimeLimit(trueFalse), round.isBonus(number), random);
    }

    private Scoring(int low, int cap, int timeLimit, boolean bonus, Random random) {
        if (timeLimit <= FULL_SECONDS + 1) {
            throw new IllegalArgumentException("The time limit must be at least four seconds.");
        }
        this.timeLimit = timeLimit;
        this.bonus = bonus;
        int roll = low + random.nextInt(RANGE_WIDTH + 1);
        startingPayout = Math.min(cap, roll + (bonus ? BONUS_EXTRA : 0));
    }

    public int getStartingPayout() { return startingPayout; }
    public int getTimeLimit() { return timeLimit; }
    public boolean isBonus() { return bonus; }

    /** Whole-dollar offer at a given elapsed time. An expired question pays nothing. */
    public int getPayout(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0) {
            throw new IllegalArgumentException("Elapsed seconds must be finite and nonnegative.");
        }
        if (seconds >= timeLimit) {
            return 0;
        }
        if (seconds <= FULL_SECONDS) {
            return startingPayout;
        }
        if (seconds >= timeLimit - 1) {
            return MIN_PAYOUT;
        }
        double decayWindow = timeLimit - 1 - FULL_SECONDS;
        double fractionLeft = (timeLimit - 1 - seconds) / decayWindow;
        return MIN_PAYOUT + (int) Math.round((startingPayout - MIN_PAYOUT) * fractionLeft);
    }

    /** A late answer counts as a timeout even if the selected option was correct. */
    public int cashChange(boolean correct, double seconds) {
        int offer = getPayout(seconds);
        if (seconds >= timeLimit) {
            return -MIN_PAYOUT;
        }
        return correct ? offer : -MIN_PAYOUT / 2;
    }
}
