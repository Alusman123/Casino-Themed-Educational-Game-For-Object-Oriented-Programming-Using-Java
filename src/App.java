import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class App {

    static final String PESO = "PHP ";
    static final int STARTING_BALANCE = 1000;
    static final String[] COLORS = {"Red", "Green", "Blue", "Yellow", "Pink", "White"};

    static final Scanner input = new Scanner(System.in);
    static final Random random = new Random();

    static int playerBalance = STARTING_BALANCE;
    static int systemBalance = STARTING_BALANCE;

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            displayHomeMenu();
            int choice = readInt("Choose Game (1-4): ");

            switch (choice) {
                case 1:
                    running = playGame(1);
                    break;
                case 2:
                    running = playGame(2);
                    break;
                case 3:
                    running = playGame(3);
                    break;
                case 4:
                    System.out.println("\nExiting system. Thanks for playing!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1, 2, 3 or 4.");
            }
        }
    }

    static void displayHomeMenu() {
        System.out.println();
        System.out.println("==========================================");
        System.out.println("               HOME MENU");
        System.out.println("==========================================");
        showBalances();
        System.out.println("------------------------------------------");
        System.out.println(" 1. Odd and Even Game");
        System.out.println(" 2. Color Guessing Game");
        System.out.println(" 3. Coin Toss Game");
        System.out.println(" 4. Exit System");
        System.out.println("==========================================");
    }

    static void showBalances() {
        System.out.println(" Player Balance : " + PESO + playerBalance);
        System.out.println(" System Balance : " + PESO + systemBalance);
    }

    static boolean playGame(int game) {
        System.out.println();
        System.out.println(">>> " + gameName(game) + " <<<");

        while (true) {
            int bet = readInt("\nEnter Bet Amount: " + PESO);

            if (bet <= 0 || bet > playerBalance || bet > systemBalance) {
                System.out.println("Invalid Bet! Enter an amount from 1 to "
                        + PESO + Math.min(playerBalance, systemBalance)
                        + " (both sides must be able to afford it).");
                continue;
            }

            boolean playerWins;
            if (game == 1) {
                playerWins = playOddEven();
            } else if (game == 2) {
                playerWins = playColor();
            } else {
                playerWins = playCoinToss();
            }

            if (playerWins) {
                System.out.println("\n*** PLAYER WINS THE BET! +" + PESO + bet + " ***");
                playerBalance += bet;
                systemBalance -= bet;
            } else {
                System.out.println("\n*** SYSTEM WINS THE BET! -" + PESO + bet + " ***");
                playerBalance -= bet;
                systemBalance += bet;
            }

            System.out.println("\n--- Updated Balances ---");
            showBalances();

            if (systemBalance == 0) {
                System.out.println();
                System.out.println("##############################");
                System.out.println("#     PLAYER WINS THE GAME!  #");
                System.out.println("##############################");
                return false;
            }

            if (playerBalance == 0) {
                System.out.println("\nYou ran out of money. GAME OVER!");
                return false;
            }

            if (askYesNo("\nDo you want to exit the current game? (y/n): ")) {
                return true;
            }
        }
    }

    static String gameName(int game) {
        if (game == 1) {
            return "ODD AND EVEN GAME";
        } else if (game == 2) {
            return "COLOR GUESSING GAME";
        }
        return "COIN TOSS GAME";
    }

    static boolean playOddEven() {
        String pick = "";
        while (!pick.equals("odd") && !pick.equals("even")) {
            System.out.print("Choose Odd or Even: ");
            pick = input.nextLine().trim().toLowerCase();
        }

        int number = random.nextInt(100) + 1;
        String result = (number % 2 == 0) ? "even" : "odd";

        System.out.println("Random number: " + number + " (" + result.toUpperCase() + ")");
        return pick.equals(result);
    }

    static boolean playColor() {
        System.out.println("Colors: " + String.join(", ", COLORS));

        String pick = null;
        while (pick == null) {
            System.out.print("Choose ONE Color: ");
            String text = input.nextLine().trim();
            for (String color : COLORS) {
                if (color.equalsIgnoreCase(text)) {
                    pick = color;
                }
            }
        }

        List<String> drawn = new ArrayList<String>();
        for (int i = 0; i < 3; i++) {
            drawn.add(COLORS[random.nextInt(COLORS.length)]);
        }

        System.out.println("The 3 random colors are: " + String.join(" | ", drawn));
        return drawn.contains(pick);
    }

    static boolean playCoinToss() {
        String pick = "";
        while (!pick.equals("heads") && !pick.equals("tails")) {
            System.out.print("Choose Heads or Tails: ");
            pick = input.nextLine().trim().toLowerCase();
        }

        String result = random.nextBoolean() ? "heads" : "tails";

        System.out.println("The coin landed on: " + result.toUpperCase());
        return pick.equals(result);
    }

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    static boolean askYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim().toLowerCase();
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }
}