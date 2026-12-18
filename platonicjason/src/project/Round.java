package project;

/** The rules for one wanted level. Question numbers and stars start at 1. */
public final class Round {
    public enum Difficulty { EASY, MEDIUM, HARD }

    // Stars, difficulty, last question, HP loss, MC seconds, T/F seconds, intro seconds.
    private static final Round[] WAVES = {
        new Round(1, Difficulty.EASY,    3,  5, 30, 20, 10),
        new Round(2, Difficulty.EASY,    6, 10, 25, 18, 10),
        new Round(3, Difficulty.MEDIUM, 10, 15, 22, 15,  8),
        new Round(4, Difficulty.MEDIUM, 14, 20, 20, 12,  8),
        new Round(5, Difficulty.HARD,   18, 25, 18, 10,  5),
        new Round(6, Difficulty.HARD,   22, 30, 15,  8,  5)
    };
    public static final int TOTAL_QUESTIONS = WAVES[WAVES.length - 1].lastQuestion;

    private int firstQuestion;
    private final int stars;
    private final Difficulty difficulty;
    private final int lastQuestion;
    private final int damage;
    private final int multipleChoiceSeconds;
    private final int trueFalseSeconds;
    private final int transitionSeconds;

    private Round(int stars, Difficulty difficulty, int lastQuestion, int damage,
                  int multipleChoiceSeconds, int trueFalseSeconds, int transitionSeconds) {
        this.stars = stars;
        this.firstQuestion = stars == 1 ? 1 : new int[]{0, 3, 6, 10, 14, 18}[stars - 1] + 1;
        this.difficulty = difficulty;
        this.lastQuestion = lastQuestion;
        this.damage = damage;
        this.multipleChoiceSeconds = multipleChoiceSeconds;
        this.trueFalseSeconds = trueFalseSeconds;
        this.transitionSeconds = transitionSeconds;
    }

    /** Find the first wave whose last question has not been passed. */
    public static Round forQuestion(int number) {
        return forQuestion(number, Difficulty.EASY);
    }

    /** Keep all 22 questions while starting at the selected wanted level. */
    public static Round forQuestion(int number, Difficulty start) {
        if (number < 1 || number > TOTAL_QUESTIONS) {
            throw new IllegalArgumentException("Question number must be 1 to 22");
        }
        int[] counts = switch (start) {
            case EASY -> new int[]{3, 3, 4, 4, 4, 4};
            case MEDIUM -> new int[]{0, 0, 6, 6, 5, 5};
            case HARD -> new int[]{0, 0, 0, 0, 11, 11};
        };
        int last = 0;
        for (int i = 0; i < counts.length; i++) {
            int first = last + 1;
            last += counts[i];
            if (number <= last) {
                Round template = WAVES[i];
                Round wave = new Round(template.stars, template.difficulty, last,
                        template.damage, template.multipleChoiceSeconds,
                        template.trueFalseSeconds, template.transitionSeconds);
                wave.firstQuestion = first;
                return wave;
            }
        }
        throw new IllegalStateException("Invalid wave schedule");
    }

    public int getStars() {
        return stars;
    }
    public Difficulty getDifficulty() {
        return difficulty;
    }
    public int getDamage() {
        return damage;
    }
    public int getTransitionSeconds() {
        return transitionSeconds;
    }
    public int getLastQuestion() {
        return lastQuestion;
    }

    public int getFirstQuestion() {
        return firstQuestion;
    }

    public int getQuestionCount() {
        return lastQuestion - getFirstQuestion() + 1;
    }

    public int getTimeLimit(boolean trueFalse) {
        return trueFalse ? trueFalseSeconds : multipleChoiceSeconds;
    }

    /** The last question in each difficulty tier is a bonus, still within the 22. */
    public boolean isBonus(int number) {
        return number == 6 || number == 14 || number == 22;
    }
}
