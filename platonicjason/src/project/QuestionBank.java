package project;

import java.util.ArrayList;
import java.util.List;

/*
 * CISC230 Semester Project - Sustainability Trivia Game
 * Team members: Jack, Myles Pacyga, Jose, Aaron
 *
 * TEMPORARY PLACEHOLDER - Jose will replace this with file loading.
 * The project rules say the full question bank must NOT be hardcoded in Java.
 * These six questions (copied from the provided bank) only exist so the game
 * modes can be played and tested before the file loader is finished.
 *
 * TODO (Jose): read the questions file with a Scanner loop, build Question
 * objects, convert the type and difficulty with QuestionType.fromText and
 * DifficultyLevel.fromText, skip bad records, and return them in an ArrayList.
 */
public final class QuestionBank {

    private QuestionBank() {
        // Only static methods for now.
    }

    /** A small sample of real questions from the provided bank, for testing only. */
    public static ArrayList<Question> loadQuestions(String fileName) {
        ArrayList<Question> questions = new ArrayList<>();
        File file = new File(fileName);

        try{
            Scanner scan = new Scanner(file);

            while (scan.hasNextLine()) {
                String line = scan.nextLine().trim();
            
                if(line.isEmpty() || line.startsWith("#")){
                    continue;
                }

            String[] parts = line.split("\\|", -1);

            try{

                String topic = parts[0].trim();
                DifficultyLevel difficulty = DifficultyLevel.fromText(parts[1]);
                String text = parts[2].trim();

               for(int i = 3; i <= parts.length ;i++){
                   List.of(parts[i]);
                    
                }

                } catch (Exception e) {
                    continue;
                }
            }
            } catch (Exception e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
            
                
        
        // questions.add(new Question("POLLINATOR_PATH", DifficultyLevel.EASY,
        //         "What is the name of the series of gardens around campus that attract pollinators "
        //         + "and support the study of pollinator activity on campus?",
        //         List.of("Bee Garden", "Pollinator Path", "Butterfly Garden", "Bee Path"), 1, ""));

        // questions.add(new Question("WATER", DifficultyLevel.EASY,
        //         "Which of the following is NOT a way to conserve water?",
        //         List.of("Eating more plant-based meals.", "Taking shorter showers.",
        //                 "Leaving the sink on while brushing your teeth.",
        //                 "Only washing full loads of laundry."), 2, ""));

        // questions.add(new Question("RECYCLING", DifficultyLevel.MEDIUM,
        //         "At St. Thomas, which of the following items is accepted for recycling in the "
        //         + "blue recycling bins around campus?",
        //         List.of("Glass", "Lightbulbs", "Plastic bags", "Batteries"), 0,
        //         "Glass is accepted in the blue recycling bins around campus. The other items can "
        //         + "be disposed of through the specialized recycling bins on campus."));

        // questions.add(new Question("POLLINATOR_PATH", DifficultyLevel.EASY,
        //         "The Pollinator Path is a series of gardens around campus which attract pollinators "
        //         + "and support the study of pollinator activity on campus.", true, ""));

        // questions.add(new Question("REUSE", DifficultyLevel.MEDIUM,
        //         "Tommies Closet is a monthly pop-up that allows students to shop for secondhand "
        //         + "clothes donated by fellow Tommies for discounted prices.", false,
        //         "Tommies Closet is free for students to shop."));

        // questions.add(new Question("RECYCLING", DifficultyLevel.MEDIUM,
        //         "Plastic bags can be recycled in the blue recycling bins around campus.", false,
        //         "Plastic bags should not be put in the blue recycling bins and instead should be "
        //         + "reused or brought to the specialized recycling bins."));

        return questions;
    }
}
