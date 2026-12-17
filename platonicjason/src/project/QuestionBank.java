package project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/*
 * CISC230 Semester Project - Sustainability Trivia Game
 * Team members: Jack, Myles Pacyga, Jose, Aaron
 *
 * should load every question from the Questiontxt file, if 
 * there is any problem feel free to edit.
 * 
 * 
 */
public final class QuestionBank {

    private QuestionBank() {
        // Only static methods for now.
    }

    public static ArrayList<Question> loadQuestions(String fileName) {
        ArrayList<Question> questions = new ArrayList<>();
        File file = new File(fileName);
        int lineNumber = 0;

        try{
            Scanner scan = new Scanner(file);

            while (scan.hasNextLine()) {
                String line = scan.nextLine().trim();
                lineNumber++;
                // skips blank lines and commented lines
                if(line.isEmpty() || line.startsWith("#")){
                    continue;
                }
            // -1 keeps empty pieces like a blank explanantion
            String[] parts = line.split("\\|", -1);

            try{

                String topic = parts[0].trim();
                DifficultyLevel difficulty = DifficultyLevel.fromText(parts[1]);
                String text = parts[2].trim();

                if(parts.length == 9) {
                    // multiple choice question
                    ArrayList<String> options = new ArrayList<>();
                    for(int i = 3; i <= 6 ;i++){
                        options.add(parts[i].trim());
                    }
                    int correctIndex = "ABCD".indexOf(parts[7].trim().toUpperCase());
                    String explanation = parts[8].trim();
                    questions.add(new Question(topic, difficulty, text, options, correctIndex, explanation));
                }else if(parts.length == 5) {
                    // true/false question
                    String answer = parts[3].trim();
                    if(!answer.equalsIgnoreCase("True") && !answer.equalsIgnoreCase("False")){
                        throw new IllegalArgumentException("Answer must be 'True' or 'False'");
                    }
                    boolean trueAnswer = answer.equalsIgnoreCase("True");
                    String explanation = parts[4].trim();
                    questions.add(new Question(topic, difficulty, text, trueAnswer, explanation));
                } else {
                    throw new IllegalArgumentException("Wrong number of fields: " + parts.length);
                }

                } catch (Exception e) {
                    // bad record, report it and move on
                    System.out.println("Skipping line " + lineNumber + ": " + e.getMessage());
                }
            }
            scan.close();

        } catch (FileNotFoundException e) {
            System.out.println("Could not find file: " + fileName);
        }                

        return questions;
    }
    //returns only the questions that match the given difficulty level
    public static ArrayList<Question> getByDifficulty(ArrayList<Question> all, DifficultyLevel difficulty) {
        ArrayList<Question> result = new ArrayList<>();
        for (Question q : all) {
            if (q.getDifficulty() == difficulty) {
                result.add(q);
            }
        }
        return result;
    }
    // returns a shuffled copy, so questions be randomized
    public static ArrayList<Question> shuffled(ArrayList<Question> all) {
        ArrayList<Question> copy = new ArrayList<>(all);
        Collections.shuffle(copy);
        return copy;
    }

}
