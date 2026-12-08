import java.util.Random;
import java.util.Scanner;

public class OddEvenGame {

    public boolean play(Scanner input, Random random) {

        String pick = "";

        while (!pick.equals("odd") && !pick.equals("even")) {
            System.out.print("Choose Odd or Even: ");
            pick = input.nextLine().toLowerCase();
        }

        int number = random.nextInt(100);

        String result = (number % 2 == 0) ? "even" : "odd";

        System.out.println("Random number: " + number
                + " (" + result + ")");

        return pick == result;
    }
}