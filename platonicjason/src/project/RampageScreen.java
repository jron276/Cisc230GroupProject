package project;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Connects the team's questions and answer checker to the Rampage screens. */
final class RampageScreen {
    private final RampageView view;
    private final Runnable back;
    private final Runnable changeModes;
    private final List<Question> questions = new ArrayList<>();
    private Rampage game;
    private final Leaderboard scores = new Leaderboard();

    private void saveResult() {
        try {
            scores.addResult(game);
        } catch (java.io.IOException ex) {
            System.err.println("Could not save score: " + ex.getMessage());
        }
    }


    RampageScreen(RampageView view, Runnable back, Runnable changeModes) {
        this.view = view;
        this.back = back;
        this.changeModes = changeModes;
    }

    void start() {
        String file = Files.isRegularFile(Path.of("Questions.txt"))
                ? "Questions.txt" : "platonicjason/Questions.txt";
        questions.clear();
        questions.addAll(QuestionBank.loadQuestions(file));
        if (questions.size() != Round.TOTAL_QUESTIONS) {
            view.showFeedback("Check Questions.txt", "Expected 22 questions. Loaded " + questions.size(),
                    "Launch from the repository or platonicjason folder.", back);
            return;
        }
        view.setExitAction(changeModes);
        view.showSetup("Survive 22 questions on any difficulty. Start with 100 HP. "
                + "Earn the full offer in the first two seconds. A miss costs $100 "
                + "and a timeout costs $200. Both cost HP.",
                (name, difficulty) -> {
                    game = new Rampage(name, difficulty);
                    playAgain();
                }, back);
    }

    private void endRun() {
        if (!game.isOver()) {
            game.endRun();
            saveResult();
        }
        view.showExit(String.format(Locale.US,
                "WASTED deduction (5%%): -$%,d%nFinal cash: $%,d",
                game.getResult().wastedDeduction(), game.getResult().finalCash()), changeModes, back);
    }

    private void playAgain() {
        game.restart();
        view.setExitAction(this::endRun);
        Collections.shuffle(questions);
        // Stable sort keeps the questions randomized within each difficulty.
        questions.sort(Comparator.comparing(Question::getDifficulty));
        showNext();
    }

    private void showNext() {
        if (game.isOver()) {
            showResult();
            return;
        }
        Round wave = game.getRound();
        if (game.getQuestionNumber() == wave.getFirstQuestion()) {
            String details = String.format(Locale.US,
                    "%d questions   •   %d HP lost per mistake%n"
                    + "Multiple choice: %d s     True or false: %d s%n%n"
                    + "Health: %d HP     Cash: $%,d",
                    wave.getQuestionCount(), wave.getDamage(), wave.getTimeLimit(false),
                    wave.getTimeLimit(true), game.getHealth(), game.getCash());
            view.showWave(wave.getStars(), game.getStartingDifficulty().toString(), details,
                    wave.getTransitionSeconds(), this::showQuestion);
        } else {
            showQuestion();
        }
    }

    private void showQuestion() {
        int number = game.getQuestionNumber();
        Question q = questions.get(number - 1);
        boolean trueFalse = q.getType() == QuestionType.TRUE_FALSE;
        Scoring offer = game.beginQuestion(trueFalse);
        String progress = game.getStartingDifficulty() + "  |  " + number + " / " + Round.TOTAL_QUESTIONS
                + (trueFalse ? "     TRUE OR FALSE" : "     MULTIPLE CHOICE");
        String prefix = offer.isBonus() ? "BONUS   $" : "Offer   $";
        view.updateStats(game.getHealth(), game.getCash());
        view.setPayout(prefix + offer.getStartingPayout());
        view.showQuestion(game.getRound().getStars(), progress, q.getTopic(), q.getText(),
                q.getOptions().toArray(new String[0]), offer.getTimeLimit(),
                (index, seconds) -> feedback(q, game.submitAnswer(offer, new Answer(q, index).isCorrect(), seconds)),
                () -> feedback(q, game.timeOut(offer)));
        view.setOnTick(seconds -> view.setPayout(prefix + offer.getPayout(seconds)));
    }

    private void feedback(Question question, Rampage.Answer answer) {
        if (game.isOver()) saveResult();
        String title = answer.timedOut() ? "Time's up" : answer.correct() ? "Correct!" : "Incorrect";
        String details = "Answer: " + question.getCorrectAnswerText() + "\n\n" + question.getExplanation();
        int change = answer.cashChange();
        String summary = (change < 0 ? "-$" : "+$") + Math.abs(change)
                + "     HP lost: " + answer.healthLost() + "     HP left: " + game.getHealth();
        int seconds = switch (game.getStartingDifficulty()) {
            case EASY -> 10;
            case MEDIUM -> 7;
            case HARD -> 5;
        };
        view.showFeedback(title, details, summary, seconds, this::showNext);
    }

    private void showResult() {
        Rampage.Result result = game.getResult();
        String details = String.format(Locale.US,
                "%d played   •   %d correct   •   %d wrong   •   %d timed out%n"
                + "%d HP left   •   %d bonus questions correct%n%nCash before bonuses: $%,d%n",
                result.questionsPlayed(), result.correct(), result.incorrect(), result.timeouts(),
                result.health(), result.bonusCorrect(), result.cashBeforeBonuses());
        if (result.status() == Rampage.Status.RAMPAGE_PASSED) {
            details += String.format(Locale.US, "Health: +$%,d     Bonus cash: +$%,d     Completion: +$%,d",
                    result.healthBonus(), result.cashBonus(), result.completionBonus());
        } else {
            details += String.format(Locale.US, "No survival bonuses. WASTED deduction (5%%): -$%,d",
                    result.wastedDeduction());
        }
        view.showResult(result.status().name().replace('_', ' '), result.name() + " / " + game.getStartingDifficulty(),
                details, String.format(Locale.US, "Final cash     $%,d",
                result.finalCash()), this::playAgain, this::start, changeModes, back, scores);
    }

}
