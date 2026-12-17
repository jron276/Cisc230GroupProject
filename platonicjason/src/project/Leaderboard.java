package project;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Leaderboard {
	
	/** Saves finished games to a tab-separated file and returns the best ones. */ 
	public static class Entry {
		public final String name;
		public final DifficultyLevel difficulty;
		public final int score;
	 
		public Entry(String name, DifficultyLevel difficulty, int score) {
			this.name = name;
	       	this.difficulty = difficulty;
	       	this.score = score;
	   	}
	}
	
	private final File file = new File("leaderboard.txt");
	
	public void addResult(HeistGame game) throws IOException {
		// Tabs separate the fields, so keep them out of the name.
		String name = game.getPlayerName().replace('\t', ' ');
	    String line = name + "\t" + game.getDifficulty().name() + "\t" + game.getFinalScore();
	    try (FileWriter out = new FileWriter(file, true)) {
	    	out.write(line + "\n");
	    }
	}
	
	// Returns the highest scores first, no more than "limit" of them.
    public List<Entry> top(int limit) throws IOException {
        List<Entry> entries = new ArrayList<>();
        if (!file.exists()) {
            return entries;
        }
        try (Scanner scan = new Scanner(file)) {
            while (scan.hasNextLine()) {
                String[] parts = scan.nextLine().split("\t");
                if (parts.length != 3) {
                    continue;
                }
                try {
                    Entry entry = new Entry(parts[0], DifficultyLevel.valueOf(parts[1]), Integer.parseInt(parts[2]));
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
