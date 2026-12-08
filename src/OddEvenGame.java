
import java.util.Random;
import java.util.Scanner;

public class OddEvenGame {

    public boolean play(Scanner input, Random random) {

        String pick = "";

        while (!pick.equals("odd") && !pick.equals("even")) {
            System.out.print("Choose Odd or Even: ");
            pick = input.nextLine().trim().toLowerCase();

            if (!pick.equals("odd") && !pick.equals("even")) {
                System.out.println("Invalid choice. Please choose Odd or Even.");
            }
        }

        int number = random.nextInt(100) + 1;

        String result = (number % 2 == 0) ? "even" : "odd";

        System.out.println("Random number: " + number
                + " (" + result.toUpperCase() + ")");

        return pick.equals(result);
    }
}