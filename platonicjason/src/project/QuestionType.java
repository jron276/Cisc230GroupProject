package project;

/*
 * CISC230 Semester Project - Sustainability Trivia Game
 * Team members: Jack, Myles Pacyga, Jose, Aaron
 *
 * STARTER VERSION - Jose can expand this along with the question file loader.
 */

/** The format of a question. It decides how many answer buttons the screen shows. */
public enum QuestionType {
    MULTIPLE_CHOICE(4),
    TRUE_FALSE(2);

    private final int choiceCount;

    QuestionType(int choiceCount) {
        this.choiceCount = choiceCount;
    }

    /** Number of answer choices: 4 for multiple choice, 2 for true/false. */
    public int getChoiceCount() {
        return choiceCount;
    }

    /**
     * Converts text read from a file (such as "MULTIPLE_CHOICE" or "true_false")
     * into an enum value. Throws IllegalArgumentException for anything else.
     */
    public static QuestionType fromText(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Missing question type.");
        }
        return QuestionType.valueOf(text.trim().toUpperCase());
    }
}
