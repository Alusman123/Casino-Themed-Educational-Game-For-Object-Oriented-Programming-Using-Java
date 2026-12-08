
import java.util.Random;
import java.util.Scanner;

public class TossCoinGame {

    public boolean play(Scanner input, Random random) {

        String pick = "";

        while (!pick.equals("heads") && !pick.equals("tails")) {

            System.out.print("Choose Heads or Tails: ");

            pick = input.nextLine().trim().toLowerCase();

            if (!pick.equals("heads") && !pick.equals("tails")) {
                System.out.println("Invalid choice. Please choose Heads or Tails.");
            }
        }

        String result = random.nextBoolean() ? "heads" : "tails";

        System.out.println("The coin landed on: " + result.toUpperCase());

        return pick.equals(result);
    }
}
