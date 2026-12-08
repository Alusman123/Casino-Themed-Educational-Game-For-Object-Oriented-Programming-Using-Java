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
        System.out.println("Casino game starting...");
    }
}