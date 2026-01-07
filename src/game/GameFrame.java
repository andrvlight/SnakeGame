package game;

import db.HighscoreRepository;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GameFrame extends JFrame {

    private final GamePanel gamePanel;

    public GameFrame() {
        setTitle("Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        gamePanel = new GamePanel();

        setLayout(new BorderLayout());
        add(gamePanel, BorderLayout.CENTER);

        setJMenuBar(createMenuBar());

        pack();                 
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu gameMenu = new JMenu("Game");

        JMenuItem startItem = new JMenuItem("Start");
        startItem.addActionListener(e -> gamePanel.startGame());

        JMenuItem highscoresItem = new JMenuItem("Highscores");
        highscoresItem.addActionListener(e -> showHighscores());

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        gameMenu.add(startItem);
        gameMenu.add(highscoresItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);

        menuBar.add(gameMenu);
        return menuBar;
    }

    private void showHighscores() {
        List<String> lines = HighscoreRepository.getTop10Lines();

        JTextArea area = new JTextArea(10, 25);
        area.setEditable(false);

        if (lines.isEmpty()) {
            area.setText("No records yet.");
        } else {
            StringBuilder sb = new StringBuilder();
            int rank = 1;
            for (String line : lines) {
                sb.append(rank++).append(". ").append(line).append("\n");
            }
            area.setText(sb.toString());
        }

        JScrollPane scroll = new JScrollPane(area);

        JOptionPane.showMessageDialog(
                this,
                scroll,
                "Highscores",
                JOptionPane.PLAIN_MESSAGE
        );
    }
}
