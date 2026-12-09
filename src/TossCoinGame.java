import java.util.Random;
import java.util.Scanner;

public class TossCoinGame {

    private int wins = 0;
    private int losses = 0;

    public boolean play(Scanner input, Random random) {

        String pick = "";

        System.out.println("\n========== COIN TOSS GAME ==========");

        while (!pick.equals("heads") && !pick.equals("tails")) {

            System.out.print("Choose Heads or Tails: ");
            pick = input.nextLine().trim().toLowerCase();

            if (!pick.equals("heads") && !pick.equals("tails")) {
                System.out.println("Invalid choice. Please choose Heads or Tails.");
            }
        }

        System.out.println("\nFlipping the coin...");
        System.out.println("The coin is spinning...");
        System.out.println("Waiting for the result...");

        String result = random.nextBoolean() ? "heads" : "tails";

        System.out.println("\nCoin landed on: " + result.toUpperCase());

        boolean playerWon = pick.equals(result);

        if (playerWon) {
            wins++;
            System.out.println("Congratulations! You guessed correctly.");
        } else {
            losses++;
            System.out.println("Sorry! Better luck next time.");
        }

        System.out.println("\n========== GAME STATISTICS ==========");
        System.out.println("Total Wins   : " + wins);
        System.out.println("Total Losses : " + losses);

        if (wins >= 3) {
            System.out.println("LUCKY STREAK! You have won 3 or more coin tosses!");
        }

        System.out.println("=====================================");

        return playerWon;
    }
}