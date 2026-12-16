package project;

/*
 * CISC230 Semester Project - Sustainability Trivia Game
 * Team members: Jack, Myles Pacyga, Jose, Aaron
 *
 * STARTER VERSION - Jose owns answer checking and can expand this class.
 * Note: Rampage has its own nested record also named Answer (Rampage.Answer).
 * Inside Rampage that name refers to the nested one; consider renaming it to
 * avoid confusion when Rampage moves onto TriviaGame.
 */

/** A player's response to one question. Keeps answer checking out of the GUI. */
public class Answer {
    private final Question question;
    private final int selectedIndex;

    public Answer(Question question, int selectedIndex) {
        if (question == null) {
            throw new IllegalArgumentException("An answer needs a question.");
        }
        if (selectedIndex < 0 || selectedIndex >= question.getType().getChoiceCount()) {
            throw new IllegalArgumentException("Select one of the answer choices.");
        }
        this.question = question;
        this.selectedIndex = selectedIndex;
    }

    public boolean isCorrect() {
        return selectedIndex == question.getCorrectIndex();
    }

    public Question getQuestion() {
        return question;
    }
    public int getSelectedIndex() {
        return selectedIndex;
    }
    public String getSelectedText() {
        return question.getOptions().get(selectedIndex);
    }
}
