
import java.util.Random;
import java.util.Scanner;

public class Casino {

    static final String PESO = "PHP ";
    static final int STARTING_BALANCE = 1000;

    private final Scanner input = new Scanner(System.in);
    private final Random random = new Random();

    private int playerBalance = STARTING_BALANCE;
    private int systemBalance = STARTING_BALANCE;

    private final OddEvenGame oddEven = new OddEvenGame();
    private final ColorGame colorGame = new ColorGame();
    private final TossCoinGame tossCoin = new TossCoinGame();

    public void start() {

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

        input.close();
    }

    private void displayHomeMenu() {

        System.out.println("\n==========================================");
        System.out.println("               CASINOPLUS");
        System.out.println("==========================================");

        showBalances();

        System.out.println("------------------------------------------");
        System.out.println(" 1. Odd and Even Game");
        System.out.println(" 2. Color Guessing Game");
        System.out.println(" 3. Coin Toss Game");
        System.out.println(" 4. Exit System");
        System.out.println("==========================================");
    }

    private void showBalances() {

        System.out.println(" Player Balance : " + PESO + playerBalance);
        System.out.println(" System Balance : " + PESO + systemBalance);
    }

    private boolean playGame(int game) {

        while (true) {

            System.out.println("\n>>> " + gameName(game) + " <<<");
            System.out.println("Enter 0 to return to the Home Menu.");

            int bet = readInt("\nEnter Bet Amount: " + PESO);

            if (bet == 0) {
                System.out.println("\nReturning to Home Menu...");
                return true;
            }

            while (bet < 0 || bet > playerBalance || bet > systemBalance) {

                System.out.println("Invalid Bet! Enter an amount from 1 to "
                        + PESO + Math.min(playerBalance, systemBalance));

                bet = readInt("\nEnter Bet Amount: " + PESO);

                if (bet == 0) {
                    System.out.println("\nReturning to Home Menu...");
                    return true;
                }
            }

            boolean playerWins;

            switch (game) {

                case 1:
                    playerWins = oddEven.play(input, random);
                    break;

                case 2:
                    playerWins = colorGame.play(input, random);
                    break;

                default:
                    playerWins = tossCoin.play(input, random);
                    break;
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

                System.out.println("\n##############################");
                System.out.println("#     PLAYER WINS THE GAME!  #");
                System.out.println("##############################");

                return false;
            }

            if (playerBalance == 0) {

                System.out.println("\nYou ran out of money. GAME OVER!");
                return false;
            }

            System.out.println("\nPreparing for the next round...");
        }
    }

    private String gameName(int game) {

        switch (game) {

            case 1:
                return "ODD AND EVEN GAME";

            case 2:
                return "COLOR GUESSING GAME";

            default:
                return "COIN TOSS GAME";
        }
    }

    private int readInt(String prompt) {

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
}
