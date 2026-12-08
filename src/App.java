import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Supplier;

//UPD

public class App extends JFrame {

    // ================================================================
    //  GAME REGISTRY  <-- ADD YOUR NEW GAME HERE (one line per game)
    //
    //  Example once the other games exist:
    //     List.of(OddEvenGame::new, ColorGame::new, CoinTossGame::new);
    // ================================================================
    private static final List<Supplier<BettingGame>> GAMES = List.of(
            OddEvenGame::new
            // , ColorGame::new       // TODO: Color Guessing Game
            // , CoinTossGame::new    // TODO: Coin Toss Game
    );

    static final String PESO = "₱";
    static final int STARTING_BALANCE = 1000;

    static final Color FELT = new Color(14, 84, 52);
    static final Color GOLD = new Color(255, 215, 90);

    // Balances
    private int playerBalance = STARTING_BALANCE;
    private int systemBalance = STARTING_BALANCE;

    // Screens
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    // Balance labels (one pair per screen)
    private final JLabel homePlayerLbl = balanceLabel();
    private final JLabel homeSystemLbl = balanceLabel();
    private final JLabel gamePlayerLbl = balanceLabel();
    private final JLabel gameSystemLbl = balanceLabel();

    // Game screen widgets
    private final JLabel titleLbl = new JLabel("", SwingConstants.CENTER);
    private final JLabel promptLbl = new JLabel("", SwingConstants.CENTER);
    private final JLabel resultLbl = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel choicePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
    private final JTextField betField = new JTextField(8);
    private final JTextArea log = new JTextArea(7, 30);
    private ButtonGroup choiceGroup = new ButtonGroup();

    private BettingGame currentGame;

    public App() {
        super("Casino-Themed Educational Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(580, 680);
        setLocationRelativeTo(null);

        root.add(buildHomeScreen(), "HOME");
        root.add(buildGameScreen(), "GAME");
        setContentPane(root);

        refreshBalances();
        cards.show(root, "HOME");
    }

    // ------------------------------------------------------- HOME MENU
    private JPanel buildHomeScreen() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(FELT);
        p.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JLabel title = new JLabel("HOME MENU", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 36));
        title.setForeground(GOLD);

        JPanel balances = new JPanel(new GridLayout(2, 1, 0, 4));
        balances.setOpaque(false);
        balances.add(homePlayerLbl);
        balances.add(homeSystemLbl);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(balances, BorderLayout.CENTER);

        // One button per registered game, plus Exit
        JPanel menu = new JPanel(new GridLayout(GAMES.size() + 1, 1, 0, 14));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        for (int i = 0; i < GAMES.size(); i++) {
            Supplier<BettingGame> maker = GAMES.get(i);
            String label = (i + 1) + ".  " + maker.get().getName();
            menu.add(menuButton(label, e -> showGame(maker.get())));
        }
        menu.add(menuButton((GAMES.size() + 1) + ".  Exit System", e -> exitSystem()));

        p.add(top, BorderLayout.NORTH);
        p.add(menu, BorderLayout.CENTER);
        return p;
    }

    // ----------------------------------------------------- GAME SCREEN
    private JPanel buildGameScreen() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(FELT);
        p.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        // Top: title + balances
        titleLbl.setFont(new Font("Serif", Font.BOLD, 30));
        titleLbl.setForeground(GOLD);
        JPanel balances = new JPanel(new GridLayout(2, 1, 0, 2));
        balances.setOpaque(false);
        balances.add(gamePlayerLbl);
        balances.add(gameSystemLbl);
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(titleLbl, BorderLayout.NORTH);
        top.add(balances, BorderLayout.CENTER);

        // Center: prompt, choices, bet, result
        promptLbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        promptLbl.setForeground(Color.WHITE);
        promptLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        choicePanel.setOpaque(false);asdas

        JLabel betLbl = new JLabel("Enter Bet Amount (" + PESO + "):");
        betLbl.setForeground(Color.WHITE);
        betLbl.setFont(new Font("SansSerif", Font.PLAIN, 15));
        betField.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton betBtn = new JButton("PLACE BET");
        betBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        betBtn.addActionListener(e -> placeBet());
        betField.addActionListener(e -> placeBet());     // Enter key also works
        JPanel betRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        betRow.setOpaque(false);
        betRow.add(betLbl);
        betRow.add(betField);
        betRow.add(betBtn);

        resultLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        resultLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(Box.createVerticalStrut(10));
        center.add(promptLbl);
        center.add(choicePanel);
        center.add(betRow);
        center.add(Box.createVerticalStrut(12));
        center.add(resultLbl);

        // Bottom: log + back button
        log.setEditable(false);
        log.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(log);
        JButton back = new JButton("Exit Game  (back to Home Menu)");
        back.setFont(new Font("SansSerif", Font.BOLD, 14));
        back.addActionListener(e -> exitCurrentGame());
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(scroll, BorderLayout.CENTER);
        bottom.add(back, BorderLayout.SOUTH);

        p.add(top, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // Selected Game? -> show that game's screen
    private void showGame(BettingGame game) {
        currentGame = game;
        titleLbl.setText(game.getName());
        promptLbl.setText(game.getPrompt());
        resultLbl.setText(" ");
        log.setText("");
        betField.setText("");

        // Build the choice buttons from the interface
        choicePanel.removeAll();
        choiceGroup = new ButtonGroup();
        String[] choices = game.getChoices();
        Color[] colors = game.getChoiceColors();
        for (int i = 0; i < choices.length; i++) {
            JToggleButton b = new JToggleButton(choices[i]);
            b.setActionCommand(choices[i]);
            b.setFont(new Font("SansSerif", Font.BOLD, 15));
            b.setPreferredSize(new Dimension(90, 44));
            if (colors != null) {
                b.setBackground(colors[i]);
                b.setOpaque(true);
                int brightness = (colors[i].getRed() + colors[i].getGreen() + colors[i].getBlue()) / 3;
                b.setForeground(brightness > 140 ? Color.BLACK : Color.WHITE);
            }
            b.addItemListener(e -> b.setBorder(b.isSelected()
                    ? BorderFactory.createLineBorder(GOLD, 4)
                    : UIManager.getBorder("ToggleButton.border")));
            choiceGroup.add(b);
            choicePanel.add(b);
        }
        choicePanel.revalidate();
        choicePanel.repaint();

        refreshBalances();
        cards.show(root, "GAME");
    }

    // ------------------------------------------------------- GAME LOGIC
    private void placeBet() {
        // Player must pick something
        ButtonModel selected = choiceGroup.getSelection();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please make a choice first: " + currentGame.getPrompt(),
                    "No Choice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Enter Bet Amount -> Valid Bet? Affordable by Both?
        int bet;
        try {
            bet = Integer.parseInt(betField.getText().trim());
        } catch (NumberFormatException ex) {
            invalidBet();
            return;
        }
        if (bet <= 0 || bet > playerBalance || bet > systemBalance) {
            invalidBet();
            return;
        }

        // Generate result + Player's Choice Matches Result?
        Round round = currentGame.play(selected.getActionCommand());

        if (round.playerWins()) {
            playerBalance += bet;
            systemBalance -= bet;
            resultLbl.setText("PLAYER WINS +" + PESO + bet);
            resultLbl.setForeground(new Color(120, 255, 140));
        } else {
            playerBalance -= bet;
            systemBalance += bet;
            resultLbl.setText("SYSTEM WINS -" + PESO + bet);
            resultLbl.setForeground(new Color(255, 120, 120));
        }

        log.append("You chose " + selected.getActionCommand() + " | Bet " + PESO + bet + "\n");
        log.append("   " + round.description() + "\n");
        log.append("   " + (round.playerWins() ? "Player wins the bet" : "System wins the bet")
                + "  ->  Player " + PESO + playerBalance + " | System " + PESO + systemBalance + "\n\n");
        log.setCaretPosition(log.getDocument().getLength());

        // Display Updated Balances
        refreshBalances();
        betField.setText("");

        // System Balance = 0?
        if (systemBalance == 0) {
            endGame("PLAYER WINS THE GAME!");
        } else if (playerBalance == 0) {            // extra case not in the flowchart
            endGame("GAME OVER! You ran out of money.");
        }
    }

    private void invalidBet() {
        int max = Math.min(playerBalance, systemBalance);
        JOptionPane.showMessageDialog(this,
                "Invalid Bet!\nEnter a whole number from 1 to " + PESO + max
                        + " (it must be affordable by both the player and the system).",
                "Invalid Bet", JOptionPane.ERROR_MESSAGE);
        betField.requestFocusInWindow();
        betField.selectAll();
    }

    // Player Wants to Exit Current Game? -> Yes -> Home Menu
    private void exitCurrentGame() {
        refreshBalances();
        cards.show(root, "HOME");
    }

    // END
    private void endGame(String message) {
        int again = JOptionPane.showConfirmDialog(this, message + "\n\nPlay again?",
                "Game Finished", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (again == JOptionPane.YES_OPTION) {
            playerBalance = STARTING_BALANCE;
            systemBalance = STARTING_BALANCE;
            refreshBalances();
            cards.show(root, "HOME");
        } else {
            dispose();
            System.exit(0);
        }
    }

    private void exitSystem() {
        int ok = JOptionPane.showConfirmDialog(this, "Exit the system?", "Exit",
                JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    // ---------------------------------------------------------- HELPERS
    private void refreshBalances() {
        String player = "Player Balance:  " + PESO + playerBalance;
        String system = "System Balance:  " + PESO + systemBalance;
        homePlayerLbl.setText(player);
        gamePlayerLbl.setText(player);
        homeSystemLbl.setText(system);
        gameSystemLbl.setText(system);
    }

    private static JLabel balanceLabel() {
        JLabel l = new JLabel("", SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 18));
        l.setForeground(Color.WHITE);
        return l;
    }

    private static JButton menuButton(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 18));
        b.setFocusPainted(false);
        b.addActionListener(action);
        return b;
    }

    // ------------------------------------------------------------- MAIN
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().setVisible(true));
    }
}import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Supplier;

/**
 * Casino-themed betting platform (main window).
 * Player and System both start with PHP 1000. Win a bet to take money from
 * the system; if the system reaches 0, the player wins the whole game.
 *
 * You normally do NOT need to edit this file except for the GAMES list below.
 */
public class App extends JFrame {

    // ================================================================
    //  GAME REGISTRY  <-- ADD YOUR NEW GAME HERE (one line per game)
    //
    //  Example once the other games exist:
    //     List.of(OddEvenGame::new, ColorGame::new, CoinTossGame::new);
    // ================================================================
    private static final List<Supplier<BettingGame>> GAMES = List.of(
            OddEvenGame::new
            // , ColorGame::new       // TODO: Color Guessing Game
            // , CoinTossGame::new    // TODO: Coin Toss Game
    );

    static final String PESO = "₱";
    static final int STARTING_BALANCE = 1000;

    static final Color FELT = new Color(14, 84, 52);
    static final Color GOLD = new Color(255, 215, 90);

    // Balances
    private int playerBalance = STARTING_BALANCE;
    private int systemBalance = STARTING_BALANCE;

    // Screens
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    // Balance labels (one pair per screen)
    private final JLabel homePlayerLbl = balanceLabel();
    private final JLabel homeSystemLbl = balanceLabel();
    private final JLabel gamePlayerLbl = balanceLabel();
    private final JLabel gameSystemLbl = balanceLabel();

    // Game screen widgets
    private final JLabel titleLbl = new JLabel("", SwingConstants.CENTER);
    private final JLabel promptLbl = new JLabel("", SwingConstants.CENTER);
    private final JLabel resultLbl = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel choicePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
    private final JTextField betField = new JTextField(8);
    private final JTextArea log = new JTextArea(7, 30);
    private ButtonGroup choiceGroup = new ButtonGroup();

    private BettingGame currentGame;

    public App() {
        super("Casino-Themed Educational Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(580, 680);
        setLocationRelativeTo(null);

        root.add(buildHomeScreen(), "HOME");
        root.add(buildGameScreen(), "GAME");
        setContentPane(root);

        refreshBalances();
        cards.show(root, "HOME");
    }

    // ------------------------------------------------------- HOME MENU
    private JPanel buildHomeScreen() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(FELT);
        p.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JLabel title = new JLabel("HOME MENU", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 36));
        title.setForeground(GOLD);

        JPanel balances = new JPanel(new GridLayout(2, 1, 0, 4));
        balances.setOpaque(false);
        balances.add(homePlayerLbl);
        balances.add(homeSystemLbl);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(balances, BorderLayout.CENTER);

        // One button per registered game, plus Exit
        JPanel menu = new JPanel(new GridLayout(GAMES.size() + 1, 1, 0, 14));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        for (int i = 0; i < GAMES.size(); i++) {
            Supplier<BettingGame> maker = GAMES.get(i);
            String label = (i + 1) + ".  " + maker.get().getName();
            menu.add(menuButton(label, e -> showGame(maker.get())));
        }
        menu.add(menuButton((GAMES.size() + 1) + ".  Exit System", e -> exitSystem()));

        p.add(top, BorderLayout.NORTH);
        p.add(menu, BorderLayout.CENTER);
        return p;
    }

    // ----------------------------------------------------- GAME SCREEN
    private JPanel buildGameScreen() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(FELT);
        p.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        // Top: title + balances
        titleLbl.setFont(new Font("Serif", Font.BOLD, 30));
        titleLbl.setForeground(GOLD);
        JPanel balances = new JPanel(new GridLayout(2, 1, 0, 2));
        balances.setOpaque(false);
        balances.add(gamePlayerLbl);
        balances.add(gameSystemLbl);
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(titleLbl, BorderLayout.NORTH);
        top.add(balances, BorderLayout.CENTER);

        // Center: prompt, choices, bet, result
        promptLbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        promptLbl.setForeground(Color.WHITE);
        promptLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        choicePanel.setOpaque(false);

        JLabel betLbl = new JLabel("Enter Bet Amount (" + PESO + "):");
        betLbl.setForeground(Color.WHITE);
        betLbl.setFont(new Font("SansSerif", Font.PLAIN, 15));
        betField.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton betBtn = new JButton("PLACE BET");
        betBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        betBtn.addActionListener(e -> placeBet());
        betField.addActionListener(e -> placeBet());     // Enter key also works
        JPanel betRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        betRow.setOpaque(false);
        betRow.add(betLbl);
        betRow.add(betField);
        betRow.add(betBtn);

        resultLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        resultLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(Box.createVerticalStrut(10));
        center.add(promptLbl);
        center.add(choicePanel);
        center.add(betRow);
        center.add(Box.createVerticalStrut(12));
        center.add(resultLbl);

        // Bottom: log + back button
        log.setEditable(false);
        log.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(log);
        JButton back = new JButton("Exit Game  (back to Home Menu)");
        back.setFont(new Font("SansSerif", Font.BOLD, 14));
        back.addActionListener(e -> exitCurrentGame());
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(scroll, BorderLayout.CENTER);
        bottom.add(back, BorderLayout.SOUTH);

        p.add(top, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // Selected Game? -> show that game's screen
    private void showGame(BettingGame game) {
        currentGame = game;
        titleLbl.setText(game.getName());
        promptLbl.setText(game.getPrompt());
        resultLbl.setText(" ");
        log.setText("");
        betField.setText("");

        // Build the choice buttons from the interface
        choicePanel.removeAll();
        choiceGroup = new ButtonGroup();
        String[] choices = game.getChoices();
        Color[] colors = game.getChoiceColors();
        for (int i = 0; i < choices.length; i++) {
            JToggleButton b = new JToggleButton(choices[i]);
            b.setActionCommand(choices[i]);
            b.setFont(new Font("SansSerif", Font.BOLD, 15));
            b.setPreferredSize(new Dimension(90, 44));
            if (colors != null) {
                b.setBackground(colors[i]);
                b.setOpaque(true);
                int brightness = (colors[i].getRed() + colors[i].getGreen() + colors[i].getBlue()) / 3;
                b.setForeground(brightness > 140 ? Color.BLACK : Color.WHITE);
            }
            b.addItemListener(e -> b.setBorder(b.isSelected()
                    ? BorderFactory.createLineBorder(GOLD, 4)
                    : UIManager.getBorder("ToggleButton.border")));
            choiceGroup.add(b);
            choicePanel.add(b);
        }
        choicePanel.revalidate();
        choicePanel.repaint();

        refreshBalances();
        cards.show(root, "GAME");
    }

    // ------------------------------------------------------- GAME LOGIC
    private void placeBet() {
        // Player must pick something
        ButtonModel selected = choiceGroup.getSelection();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please make a choice first: " + currentGame.getPrompt(),
                    "No Choice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Enter Bet Amount -> Valid Bet? Affordable by Both?
        int bet;
        try {
            bet = Integer.parseInt(betField.getText().trim());
        } catch (NumberFormatException ex) {
            invalidBet();
            return;
        }
        if (bet <= 0 || bet > playerBalance || bet > systemBalance) {
            invalidBet();
            return;
        }

        // Generate result + Player's Choice Matches Result?
        Round round = currentGame.play(selected.getActionCommand());

        if (round.playerWins()) {
            playerBalance += bet;
            systemBalance -= bet;
            resultLbl.setText("PLAYER WINS +" + PESO + bet);
            resultLbl.setForeground(new Color(120, 255, 140));
        } else {
            playerBalance -= bet;
            systemBalance += bet;
            resultLbl.setText("SYSTEM WINS -" + PESO + bet);
            resultLbl.setForeground(new Color(255, 120, 120));
        }

        log.append("You chose " + selected.getActionCommand() + " | Bet " + PESO + bet + "\n");
        log.append("   " + round.description() + "\n");
        log.append("   " + (round.playerWins() ? "Player wins the bet" : "System wins the bet")
                + "  ->  Player " + PESO + playerBalance + " | System " + PESO + systemBalance + "\n\n");
        log.setCaretPosition(log.getDocument().getLength());

        // Display Updated Balances
        refreshBalances();
        betField.setText("");

        // System Balance = 0?
        if (systemBalance == 0) {
            endGame("PLAYER WINS THE GAME!");
        } else if (playerBalance == 0) {            // extra case not in the flowchart
            endGame("GAME OVER! You ran out of money.");
        }
    }

    private void invalidBet() {
        int max = Math.min(playerBalance, systemBalance);
        JOptionPane.showMessageDialog(this,
                "Invalid Bet!\nEnter a whole number from 1 to " + PESO + max
                        + " (it must be affordable by both the player and the system).",
                "Invalid Bet", JOptionPane.ERROR_MESSAGE);
        betField.requestFocusInWindow();
        betField.selectAll();
    }

    // Player Wants to Exit Current Game? -> Yes -> Home Menu
    private void exitCurrentGame() {
        refreshBalances();
        cards.show(root, "HOME");
    }

    // END
    private void endGame(String message) {
        int again = JOptionPane.showConfirmDialog(this, message + "\n\nPlay again?",
                "Game Finished", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (again == JOptionPane.YES_OPTION) {
            playerBalance = STARTING_BALANCE;
            systemBalance = STARTING_BALANCE;
            refreshBalances();
            cards.show(root, "HOME");
        } else {
            dispose();
            System.exit(0);
        }
    }

    private void exitSystem() {
        int ok = JOptionPane.showConfirmDialog(this, "Exit the system?", "Exit",
                JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    // ---------------------------------------------------------- HELPERS
    private void refreshBalances() {
        String player = "Player Balance:  " + PESO + playerBalance;
        String system = "System Balance:  " + PESO + systemBalance;
        homePlayerLbl.setText(player);
        gamePlayerLbl.setText(player);
        homeSystemLbl.setText(system);
        gameSystemLbl.setText(system);
    }

    private static JLabel balanceLabel() {
        JLabel l = new JLabel("", SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 18));
        l.setForeground(Color.WHITE);
        return l;
    }

    private static JButton menuButton(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 18));
        b.setFocusPainted(false);
        b.addActionListener(action);
        return b;
    }

    // ------------------------------------------------------------- MAIN
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().setVisible(true));
    }
}