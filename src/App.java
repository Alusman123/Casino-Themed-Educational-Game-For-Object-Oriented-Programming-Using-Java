import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class OddEvenDice extends JFrame {
    static final int WIN = 5;
    static final int[][] PIPS = {
        {}, {4}, {0, 8}, {0, 4, 8}, {0, 2, 6, 8}, {0, 2, 4, 6, 8}, {0, 2, 3, 5, 6, 8}
    };
    static final Color YOU = new Color(14, 107, 99);
    static final Color SYS = new Color(194, 65, 45);

    private final Random rnd = new Random();
    private int you, sys, round, shown = 1;
    private boolean busy, done;

    private final JLabel youLbl = new JLabel();
    private final JLabel sysLbl = new JLabel();
    private final JLabel msg = new JLabel("Type odd or even, then roll.", SwingConstants.CENTER);
    private final JTextField pick = new JTextField(10);
    private final JButton roll = new JButton("Roll");
    private final JButton oddBtn = new JButton("Odd (1, 3, 5)");
    private final JButton evenBtn = new JButton("Even (2, 4, 6)");
    private final JButton newGame = new JButton("New game");
    private final DefaultListModel<String> logModel = new DefaultListModel<>();
    private final DiePanel die = new DiePanel();

    public OddEvenDice() {
        super("Odd or Even Dice");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Scoreboard
        JPanel score = new JPanel(new GridLayout(1, 2, 12, 0));
        youLbl.setForeground(YOU);
        sysLbl.setForeground(SYS);
        for (JLabel l : new JLabel[]{youLbl, sysLbl}) {
            l.setFont(l.getFont().deriveFont(Font.BOLD, 20f));
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2, true));
            score.add(l);
        }
        score.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        root.add(score);
        root.add(Box.createVerticalStrut(14));

        // Die and message
        die.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(die);
        root.add(Box.createVerticalStrut(10));
        msg.setAlignmentX(Component.CENTER_ALIGNMENT);
        msg.setFont(msg.getFont().deriveFont(Font.PLAIN, 15f));
        root.add(msg);
        root.add(Box.createVerticalStrut(14));

        // Input row
        JPanel input = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        input.add(new JLabel("Your call:"));
        input.add(pick);
        input.add(roll);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        root.add(input);
        root.add(Box.createVerticalStrut(8));

        // Quick buttons
        JPanel quick = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        quick.add(oddBtn);
        quick.add(evenBtn);
        quick.add(newGame);
        quick.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        root.add(quick);
        root.add(Box.createVerticalStrut(12));

        // Round log
        JList<String> logList = new JList<>(logModel);
        JScrollPane scroll = new JScrollPane(logList);
        scroll.setBorder(BorderFactory.createTitledBorder("Rounds"));
        scroll.setPreferredSize(new Dimension(380, 130));
        root.add(scroll);

        // Actions
        ActionListener submit = e -> submitCall();
        roll.addActionListener(submit);
        pick.addActionListener(submit);
        oddBtn.addActionListener(e -> { pick.setText("odd"); submitCall(); });
        evenBtn.addActionListener(e -> { pick.setText("even"); submitCall(); });
        newGame.addActionListener(e -> reset());

        refresh();
        setContentPane(root);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void refresh() {
        youLbl.setText("You: " + you + " / " + WIN);
        sysLbl.setText("System: " + sys + " / " + WIN);
    }

    private void say(String text, Color c) {
        msg.setText(text);
        msg.setForeground(c);
    }

    private void setBusy(boolean b) {
        busy = b;
        boolean enabled = !b && !done;
        roll.setEnabled(enabled);
        pick.setEnabled(enabled);
        oddBtn.setEnabled(enabled);
        evenBtn.setEnabled(enabled);
        newGame.setEnabled(!b);
    }

    private void submitCall() {
        if (busy || done) return;
        String call = pick.getText().trim().toLowerCase();
        if (!call.equals("odd") && !call.equals("even")) {
            say("Invalid input. Type odd or even.", SYS);
            pick.requestFocusInWindow();
            pick.selectAll();
            return;
        }
        play(call);
    }

    private void play(String call) {
        setBusy(true);
        say("Rolling...", UIManager.getColor("Label.foreground"));
        final int result = 1 + rnd.nextInt(6);
        final int[] ticks = {0};
        Timer timer = new Timer(90, null);
        timer.addActionListener(e -> {
            shown = 1 + rnd.nextInt(6);
            die.repaint();
            if (++ticks[0] >= 8) {
                timer.stop();
                finishRound(call, result);
            }
        });
        timer.start();
    }

    private void finishRound(String call, int result) {
        shown = result;
        die.repaint();
        boolean even = result % 2 == 0;
        boolean match = call.equals("even") == even;
        round++;
        String parity = even ? "even" : "odd";
        if (match) {
            you++;
            say("Rolled " + result + " (" + parity + "). You score a point.", YOU);
        } else {
            sys++;
            say("Rolled " + result + " (" + parity + "). The system scores a point.", SYS);
        }
        logModel.add(0, "Round " + round + ": you called " + call + ", die " + result
                + " -> " + (match ? "You" : "System") + " +1");
        refresh();

        if (you >= WIN || sys >= WIN) {
            done = true;
            setBusy(false);
            String text = you >= WIN
                    ? "You win, " + you + " to " + sys + "."
                    : "System wins, " + sys + " to " + you + ".";
            int choice = JOptionPane.showConfirmDialog(this, text + "\nPlay again?",
                    "Game over", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) reset();
        } else {
            setBusy(false);
            pick.setText("");
            pick.requestFocusInWindow();
        }
    }

    private void reset() {
        you = sys = round = 0;
        shown = 1;
        done = false;
        logModel.clear();
        pick.setText("");
        refresh();
        die.repaint();
        say("Type odd or even, then roll.", UIManager.getColor("Label.foreground"));
        setBusy(false);
        pick.requestFocusInWindow();
    }

    // Draws the die face
    private class DiePanel extends JPanel {
        DiePanel() {
            setPreferredSize(new Dimension(130, 130));
            setMaximumSize(new Dimension(130, 130));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int size = 118, x = (getWidth() - size) / 2, y = (getHeight() - size) / 2;
            g2.setColor(new Color(200, 190, 160));
            g2.fillRoundRect(x, y + 5, size, size, 28, 28);
            g2.setColor(new Color(255, 253, 246));
            g2.fillRoundRect(x, y, size, size, 28, 28);
            g2.setColor(new Color(29, 42, 43));
            int pad = 16, cell = (size - 2 * pad) / 3, d = 22;
            for (int idx : PIPS[shown]) {
                int cx = x + pad + (idx % 3) * cell + (cell - d) / 2;
                int cy = y + pad + (idx / 3) * cell + (cell - d) / 2;
                g2.fillOval(cx, cy, d, d);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OddEvenDice().setVisible(true));
    }
}