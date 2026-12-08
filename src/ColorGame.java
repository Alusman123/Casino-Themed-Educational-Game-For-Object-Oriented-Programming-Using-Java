
import java.util.Random;
import java.util.Scanner;

public class ColorGame {

    private final String[] COLORS = {
        "Red", "Green", "Blue", "Yellow", "Pink", "White"
    };

    // Background color codes
    private final String[] BACKGROUNDS = {
        "\u001B[41m", // Red
        "\u001B[42m", // Green
        "\u001B[44m", // Blue
        "\u001B[43m", // Yellow
        "\u001B[45m", // Pink/Magenta
        "\u001B[47m"  // White
    };

    private final String RESET = "\u001B[0m";
    private final String BLACK = "\u001B[30m";
    private final String WHITE = "\u001B[97m";

    public boolean play(Scanner input, Random random) {

        System.out.println("\n========== COLOR GUESSING GAME ==========");
        System.out.println("Choose one of the following colors:\n");

        displayColors();

        String pick = null;

        while (pick == null) {

            System.out.print("\nChoose ONE Color: ");

            String text = input.nextLine().trim();

            for (String color : COLORS) {

                if (color.equalsIgnoreCase(text)) {
                    pick = color;
                    break;
                }
            }

            if (pick == null) {
                System.out.println("Invalid color. Please choose from the options.");
            }
        }

        System.out.println("\nYour chosen color: " + pick);

        String[] drawn = new String[3];

        System.out.println("\nDrawing 3 random colors...\n");

        for (int i = 0; i < 3; i++) {

            int index = random.nextInt(COLORS.length);
            drawn[i] = COLORS[index];

            displayColor(index);
        }

        System.out.println();

        for (String color : drawn) {

            if (color.equalsIgnoreCase(pick)) {
                return true;
            }
        }

        return false;
    }

    private void displayColors() {

        for (int i = 0; i < COLORS.length; i++) {
            displayColor(i);
        }

        System.out.println();
    }

    private void displayColor(int index) {

        String textColor = (index == 3 || index == 5) ? BLACK : WHITE;

        System.out.print(
            BACKGROUNDS[index] + textColor
            + "  " + COLORS[index] + "  "
            + RESET + " "
        );
    }
}
