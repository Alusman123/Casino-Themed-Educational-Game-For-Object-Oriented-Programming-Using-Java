import java.util.Random;
import java.util.Scanner;

public class OddEvenGame {

    private int roundsPlayed = 0;
    private int wins = 0;
    private int currentStreak = 0;
    private int bestStreak = 0;

    public boolean play(Scanner input, Random random) {

        String pick = askPick(input);

        int number = random.nextInt(100) + 1;

        String result = (number % 2 == 0) ? "even" : "odd";

        System.out.println();
        System.out.println("Rolling a number from 1 to 100...");
        System.out.println("Random number: " + number
                + " (" + result.toUpperCase() + ")");

        boolean won = pick.equals(result);

        updateStats(won);

        if (won) {
            System.out.println("You guessed right!");
            if (currentStreak >= 3) {
                System.out.println("Hot streak! " + currentStreak + " wins in a row.");
            }
        } else {
            System.out.println("Wrong guess. Better luck next time.");
        }

        showStats();

        return won;
    }

    private String askPick(Scanner input) {
        String pick = "";

        while (pick.isEmpty()) {
            System.out.print("Choose Odd or Even (o/e): ");
            String text = input.nextLine().trim().toLowerCase();

            if (text.equals("odd") || text.equals("o")) {
                pick = "odd";
            } else if (text.equals("even") || text.equals("e")) {
                pick = "even";
            } else {
                System.out.println("Invalid choice. Please choose Odd or Even.");
            }
        }

        return pick;
    }

    private void updateStats(boolean won) {
        roundsPlayed++;

        if (won) {
            wins++;
            currentStreak++;
            if (currentStreak > bestStreak) {
                bestStreak = currentStreak;
            }
        } else {
            currentStreak = 0;
        }
    }

    private void showStats() {
        int winRate = (wins * 100) / roundsPlayed;

        System.out.println("--- Odd/Even Stats ---");
        System.out.println("Rounds: " + roundsPlayed
                + " | Wins: " + wins
                + " | Win rate: " + winRate + "%");
        System.out.println("Current streak: " + currentStreak
                + " | Best streak: " + bestStreak);
    }
}