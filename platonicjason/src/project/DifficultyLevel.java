package project;

/*
 * CISC230 Semester Project - Sustainability Trivia Game
 * Team members: Jack, Myles Pacyga, Jose, Aaron
 *
 * STARTER VERSION - shared by both game modes. Teammates can add fields
 * (for example, Rampage damage or time multipliers) as the game grows.
 */

/** The three difficulty levels a player picks before a game starts. */
public enum DifficultyLevel {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    private final String displayName;

    DifficultyLevel(String displayName) {
        this.displayName = displayName;
    }

    /** Friendly text for labels, such as "Medium" instead of "MEDIUM". */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Converts text read from a file (such as "easy" or " HARD ") into an enum value.
     * Throws IllegalArgumentException when the text is not a valid level, so the
     * file loader can skip that record and report it.
     */
    public static DifficultyLevel fromText(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Missing difficulty level.");
        }
        return DifficultyLevel.valueOf(text.trim().toUpperCase());
    }
}
