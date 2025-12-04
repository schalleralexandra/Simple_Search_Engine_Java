package search;

import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.IntStream;

public class Main {
    public static void main(String[] args) {
        // 1. Check command line args
        if (args.length < 2 || !args[0].equals("--data")) {
            System.err.println("Usage: java Main --data <filename>");
            return;
        }
        String filename = args[1];

        // 2. Load people from file
        People people = new People(filename);
        if (people.getCount() == 0) {
            System.out.println("No data found");
            return;
        }

        // DEBUG: check index
        // people.printIndex();

        // 3. Menu loop
        Scanner scanner = new Scanner(System.in);
        while(true){
            printMenu();

            String input = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("\nIncorrect option! Try again.");
                continue;
            }

            switch(choice){
                case 1 -> findPerson(people, scanner);
                case 2 -> System.out.println(people);
                case 0 -> {
                    System.out.println("\nBye!");
                    scanner.close();
                    return;
                }
                default -> System.out.println("\nIncorrect option! Try again.");
            }
        }

    }

    private static void findPerson(People people,  Scanner scanner) {
        // Ask for strategy
        SearchStrategy strategy = getStrategy(scanner);
        if (strategy == null) {
            return;
        }

        System.out.println("\nEnter a name or email to search all suitable people.");
        String input = scanner.nextLine();
        people.search(input, strategy);
    }

    private static SearchStrategy getStrategy(Scanner scanner) {
        System.out.println("\nSelect a matching strategy: ALL, ANY, NONE");
        String input = scanner.nextLine().trim().toUpperCase();

        try {
            return SearchStrategy.valueOf(input);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid strategy. Please use ALL, ANY, or NONE.");
            return null;
        }
    }

    private static void printMenu() {
        String menu = """
                \n=== Menu ===
                1. Find a person
                2. Print all people
                0. Exit""";
        System.out.println(menu);
    }


}
