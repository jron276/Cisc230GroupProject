package project;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Leaderboard {
    public record Entry(String name, DifficultyLevel difficulty, int score, String mode, Integer correct) {}

    private final File file = new File("leaderboard.txt");

    public void addResult(HeistGame game) throws IOException {
        save(new Entry(game.getPlayerName(), game.getDifficulty(), game.getFinalScore(),
                "Heist", game.getCorrectCount()));
    }

    public void addResult(Rampage game) throws IOException {
        Rampage.Result result = game.getResult();
        save(new Entry(result.name(), DifficultyLevel.valueOf(game.getStartingDifficulty().name()),
                result.finalCash(), "Rampage", result.correct()));
    }

    private void save(Entry entry) throws IOException {
        // The original leaderboard may end without a newline.
        boolean needsBreak = false;
        if (file.length() > 0) {
            try (var input = new java.io.RandomAccessFile(file, "r")) {
                input.seek(input.length() - 1);
                int last = input.read();
                needsBreak = last != '\n' && last != '\r';
            }
        }
        try (FileWriter out = new FileWriter(file, true)) {
            if (needsBreak) out.write("\n");
            out.write(entry.name().replaceAll("[\\t\\r\\n]", " ") + "\t" + entry.difficulty() + "\t"
                    + entry.score() + "\t" + entry.mode() + "\t" + entry.correct() + "\n");
        }
    }

    // Returns the highest scores first, no more than "limit" of them.
    public List<Entry> top(int limit, String mode) throws IOException {
        List<Entry> entries = new ArrayList<>();
        if (!file.exists()) {
            return entries;
        }
        try (Scanner scan = new Scanner(file)) {
            while (scan.hasNextLine()) {
                String[] parts = scan.nextLine().split("\t");
                if (parts.length != 3 && parts.length != 5) {
                    continue;
                }
                try {
                    Entry entry = new Entry(parts[0], DifficultyLevel.valueOf(parts[1]), Integer.parseInt(parts[2]),
                            parts.length == 3 ? "Heist" : parts[3],
                            parts.length == 3 ? null : Integer.valueOf(parts[4]));
                    if (!mode.equals("All") && !mode.equals(entry.mode())) continue;
                    // Walk past every score that is at least as high, then insert here.
                    int position = 0;
                    while (position < entries.size() && entries.get(position).score >= entry.score) {
                        position++;
                    }
                    entries.add(position, entry);
                } catch (IllegalArgumentException ex) {
                    continue;
                }
            }
        }
        // Drop the lowest scores until only the top ones are left.
        while (entries.size() > limit) {
            entries.remove(entries.size() - 1);
        }
        return entries;
    }
}
