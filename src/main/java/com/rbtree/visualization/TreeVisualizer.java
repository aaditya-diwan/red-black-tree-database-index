package com.rbtree.visualization;

import com.rbtree.core.RedBlackTree;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

/**
 * Main Swing-based visualization application for the Red-Black Tree.
 *
 * Features:
 *   - JFrame with a scrollable TreePanel in the center showing the tree
 *   - Control panel at the bottom with:
 *       - Insert field + button
 *       - Delete field + button
 *       - "Random Insert" button (inserts 10 random values)
 *       - "Clear" button (resets the tree)
 *   - Statistics label showing tree size and height
 *   - Menu bar with File > Exit
 *   - Animations via AnimationController on insert/delete
 *
 * Can be run standalone via its main() method.
 */
public class TreeVisualizer extends JFrame {

    private RedBlackTree<Integer, String> tree;
    private TreePanel treePanel;
    private AnimationController animationController;
    private JLabel statsLabel;
    private JTextField insertField;
    private JTextField deleteField;
    private JTextArea logArea;
    private Random random;

    /**
     * Constructs the TreeVisualizer window.
     */
    public TreeVisualizer() {
        super("Red-Black Tree Visualizer");
        this.tree = new RedBlackTree<>();
        this.random = new Random(42);

        initUI();
        updateStats();
    }

    /**
     * Initializes the full UI layout.
     */
    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // --- Menu Bar ---
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Red-Black Tree Visualizer\n" +
                "Assignment 6 - Advanced Data Structures\n\n" +
                "RED nodes: colored red\n" +
                "BLACK nodes: colored dark\n\n" +
                "All 5 RB-Tree invariants are maintained automatically.",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // --- Tree Panel (center, scrollable) ---
        treePanel = new TreePanel(tree);
        animationController = new AnimationController(treePanel);
        JScrollPane scrollPane = new JScrollPane(treePanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Red-Black Tree"));
        scrollPane.getViewport().setBackground(new Color(245, 245, 245));
        add(scrollPane, BorderLayout.CENTER);

        // --- Stats Label (top) ---
        statsLabel = new JLabel("Size: 0  |  Height: -1", SwingConstants.CENTER);
        statsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statsLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statsLabel.setForeground(new Color(40, 40, 120));
        add(statsLabel, BorderLayout.NORTH);

        // --- Control Panel (bottom) ---
        JPanel controlPanel = buildControlPanel();
        add(controlPanel, BorderLayout.SOUTH);

        // --- Log Area (right) ---
        logArea = new JTextArea(10, 20);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBackground(new Color(250, 250, 240));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Operation Log"));
        logScroll.setPreferredSize(new Dimension(220, 0));
        add(logScroll, BorderLayout.EAST);
    }

    /**
     * Builds the bottom control panel.
     */
    private JPanel buildControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        controlPanel.setBorder(BorderFactory.createEtchedBorder());
        controlPanel.setBackground(new Color(240, 240, 255));

        // Insert section
        JLabel insertLabel = new JLabel("Insert:");
        insertLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        insertField = new JTextField(6);
        insertField.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JButton insertButton = new JButton("Insert");
        insertButton.setBackground(new Color(50, 150, 50));
        insertButton.setForeground(Color.WHITE);
        insertButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        insertButton.addActionListener(e -> handleInsert());
        insertField.addActionListener(e -> handleInsert()); // Enter key

        // Delete section
        JLabel deleteLabel = new JLabel("Delete:");
        deleteLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        deleteField = new JTextField(6);
        deleteField.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JButton deleteButton = new JButton("Delete");
        deleteButton.setBackground(new Color(180, 50, 50));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        deleteButton.addActionListener(e -> handleDelete());
        deleteField.addActionListener(e -> handleDelete());

        // Random Insert button
        JButton randomButton = new JButton("Random Insert (10)");
        randomButton.setBackground(new Color(50, 100, 180));
        randomButton.setForeground(Color.WHITE);
        randomButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        randomButton.addActionListener(e -> handleRandomInsert());

        // Clear button
        JButton clearButton = new JButton("Clear Tree");
        clearButton.setBackground(new Color(120, 120, 120));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        clearButton.addActionListener(e -> handleClear());

        controlPanel.add(insertLabel);
        controlPanel.add(insertField);
        controlPanel.add(insertButton);
        controlPanel.add(Box.createHorizontalStrut(15));
        controlPanel.add(deleteLabel);
        controlPanel.add(deleteField);
        controlPanel.add(deleteButton);
        controlPanel.add(Box.createHorizontalStrut(15));
        controlPanel.add(randomButton);
        controlPanel.add(clearButton);

        return controlPanel;
    }

    /**
     * Handles the Insert button action.
     */
    private void handleInsert() {
        String text = insertField.getText().trim();
        if (text.isEmpty()) {
            showError("Please enter a number to insert.");
            return;
        }
        try {
            int key = Integer.parseInt(text);
            boolean existed = tree.contains(key);
            tree.insert(key, "val-" + key);
            insertField.setText("");
            if (existed) {
                log("Updated: " + key);
            } else {
                log("Inserted: " + key);
                animationController.animateInsert(key);
            }
            updateStats();
            treePanel.setTree(tree);
        } catch (NumberFormatException e) {
            showError("Invalid input: '" + text + "'. Please enter an integer.");
        }
    }

    /**
     * Handles the Delete button action.
     */
    private void handleDelete() {
        String text = deleteField.getText().trim();
        if (text.isEmpty()) {
            showError("Please enter a number to delete.");
            return;
        }
        try {
            int key = Integer.parseInt(text);
            if (!tree.contains(key)) {
                log("Not found: " + key);
                showError("Key " + key + " not found in the tree.");
                return;
            }
            animationController.animateDelete(key);
            // Delay the actual deletion slightly so the animation is visible
            Timer delayTimer = new Timer(AnimationController.class.getDeclaredFields().length * 50 + 200,
                    new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    tree.delete(key);
                    deleteField.setText("");
                    log("Deleted: " + key);
                    updateStats();
                    treePanel.setTree(tree);
                    ((Timer) e.getSource()).stop();
                }
            });
            delayTimer.setRepeats(false);
            delayTimer.start();
        } catch (NumberFormatException e) {
            showError("Invalid input: '" + text + "'. Please enter an integer.");
        }
    }

    /**
     * Inserts 10 random values into the tree.
     */
    private void handleRandomInsert() {
        StringBuilder inserted = new StringBuilder("Random: ");
        for (int i = 0; i < 10; i++) {
            int key = random.nextInt(200) + 1;
            if (!tree.contains(key)) {
                tree.insert(key, "val-" + key);
                inserted.append(key).append(" ");
            }
        }
        log(inserted.toString().trim());
        updateStats();
        treePanel.setTree(tree);
    }

    /**
     * Clears all nodes from the tree.
     */
    private void handleClear() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear the tree?",
                "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tree = new RedBlackTree<>();
            animationController = new AnimationController(treePanel);
            treePanel.setTree(tree);
            log("Tree cleared.");
            updateStats();
        }
    }

    /**
     * Updates the statistics label.
     */
    private void updateStats() {
        int size = tree.size();
        int height = tree.height();
        statsLabel.setText(String.format(
                "Size: %d  |  Height: %d  |  Min: %s  |  Max: %s",
                size, height,
                (tree.isEmpty() ? "N/A" : tree.getMin()),
                (tree.isEmpty() ? "N/A" : tree.getMax())
        ));
    }

    /**
     * Logs a message to the log area.
     */
    private void log(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    /**
     * Shows an error dialog.
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Main method to launch the visualizer standalone.
     *
     * @param args command-line arguments (ignored)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default look and feel
            }
            TreeVisualizer visualizer = new TreeVisualizer();
            visualizer.setVisible(true);
        });
    }
}
