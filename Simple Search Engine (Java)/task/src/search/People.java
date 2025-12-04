package search;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class People {
    private final List<String> people;
    private final Map<String, Set<Integer>> invertedIndex;

    public People() {
        this.people = new ArrayList<>();
        this.invertedIndex = new HashMap<>();
    }

    // Create People from file and build index
    public People(String filename) {
        this();
        try  {
            List<String> lines = Files.readAllLines(Paths.get(filename));
            for (String line : lines) {
                addPerson(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + filename);
        }
    }

    // Add a person and update index
    public void addPerson(String person){
        int lineNumber = people.size();
        people.add(person);

        // Split into words and add to index
        String [] words = person.split("\\s+");
        for (String word : words) {
            if (!word.isEmpty()) {
                String lowerCaseWord = word.toLowerCase();
                invertedIndex.putIfAbsent(lowerCaseWord, new HashSet<>());
                invertedIndex.get(lowerCaseWord).add(lineNumber);
            }
        }
    }

    // Get all people
    public List<String> getAll(){
        return new ArrayList<>(people);
    }

    // Get number of people
    public int getCount(){
        return people.size();
    }

    // Search using inverted index
    public void search(String query, SearchStrategy strategy) {
        // Split query into words (lowercase)
        String[] queryWords = query.toLowerCase().split("\\s+");

        // Get line numbers for each query word
        List<Set<Integer>> wordLineSets = new ArrayList<>();
        for (String word : queryWords) {
            Set<Integer> lines = invertedIndex.get(word);
            if (lines != null) {
                wordLineSets.add(lines);
            } else {
                wordLineSets.add(new HashSet<>());  // Empty set if word not found
            }
        }

        // Apply strategy
        Set<Integer> resultLines = new HashSet<>();

       resultLines = switch (strategy) {
           case ALL -> searchAll(wordLineSets);
           case ANY -> searchAny(wordLineSets);
           case NONE -> searchNone(wordLineSets);
       };

       // Print results
        printResults(resultLines);
    }

    // ALL: Intersection of all sets
    private Set<Integer> searchAll(List<Set<Integer>> wordLineSets) {
        if (wordLineSets.isEmpty()) {
            return new HashSet<>();
        }
        Set<Integer> result = new HashSet<>(wordLineSets.get(0));
        for (int i = 1; i < wordLineSets.size(); i++) {
            result.retainAll(wordLineSets.get(i));  // Keep only common elements
        }
        return result;
    }

    // ANY: Union of all sets
    private Set<Integer> searchAny(List<Set<Integer>> wordLineSets) {
        Set<Integer> result = new HashSet<>();
        for (Set<Integer> set : wordLineSets) {
            result.addAll(set);
        }
        return result;
    }

    // NONE: Lines not in any of the sets
    private Set<Integer> searchNone(List<Set<Integer>> wordLineSets) {
        // Get all lines that contain any query words
        Set<Integer> excludedLines = searchAny(wordLineSets);

        // All lines minus excluded lines
        Set<Integer> result = new HashSet<>();
        for (int i = 0; i < people.size(); i++) {
            result.add(i);
        }
        result.removeAll(excludedLines);
        return result;
    }

    // Print results
    private void printResults(Set<Integer> lineNumbers) {
        if (lineNumbers.isEmpty()) {
            System.out.println("\nNo matching people found.");
        } else {
            System.out.println("\n" + lineNumbers.size() + " persons found:");

            // Sort by line numbers
            List<Integer> sortedLines = new ArrayList<>(lineNumbers);
            Collections.sort(sortedLines);

            for (int lineNum : sortedLines) {
                System.out.println(people.get(lineNum));
            }
        }

    }

    // Print all people
    @Override
    public String toString(){
        if (people.isEmpty()) {
            return "\nNo people in the list.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n=== List of people ===\n");
        for (String person : people) {
            sb.append(person).append("\n");
        }
        return sb.toString();
    }

    // DEBUG: print the inverted index
    public void printIndex(){
        System.out.println("\n=== DEBUG: Inverted Index ===\n");
        List<String> sortedKeys = new ArrayList<>(invertedIndex.keySet());
        Collections.sort(sortedKeys);

        for (String key : sortedKeys) {
            System.out.println(key + ": " + invertedIndex.get(key));
        }
    }
}
