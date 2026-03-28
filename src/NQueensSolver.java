import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
public class NQueensSolver extends JFrame {
    private int boardSize = 8;
    private JPanel boardPanel;
    private JPanel controlPanel;
    private JButton solveButton;
    private JButton nextButton;
    private JButton prevButton;
    private JButton resetButton;
    private JComboBox<Integer> sizeComboBox;
    private JLabel solutionLabel;
    private List<int[]> solutions;
    private int currentSolutionIndex = 0;
    private ImageIcon queenIcon;
    public NQueensSolver() {
        setTitle("N-Queens Problem Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        // Загрузка иконки ферзя (если файл не найден, будет использован запасной вариант)
        try {
            queenIcon = new ImageIcon("src/ferz.png"); // Заменил изображение т.к старый исходник не нашел
            // Масштабируем иконку под размер клетки
            Image scaledImage = queenIcon.getImage().getScaledInstance(50, 50,
                    Image.SCALE_SMOOTH);
            queenIcon = new ImageIcon(scaledImage);
        } catch (Exception e) {
            System.out.println("Файл ferz.png не найден. Будет использован запасной вариант.");
                    queenIcon = null;
        }
        initializeComponents();
        setupLayout();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    private void initializeComponents() {
        // Панель шахматной доски
        boardPanel = new JPanel(new GridLayout(boardSize, boardSize));
        boardPanel.setPreferredSize(new Dimension(600, 600));
        // Панель управления
        controlPanel = new JPanel();
        solveButton = new JButton("Решить");
        nextButton = new JButton("Следующее решение");
        prevButton = new JButton("Предыдущее решение");
        resetButton = new JButton("Сброс");
        // Выбор размера доски
        Integer[] sizes = {4, 5, 6, 7, 8, 9, 10};
        sizeComboBox = new JComboBox<>(sizes);
        sizeComboBox.setSelectedItem(8);
        solutionLabel = new JLabel("Выберите размер и нажмите 'Решить'");
        // Обработчики событий
        solveButton.addActionListener(new SolveButtonListener());
        nextButton.addActionListener(e -> showNextSolution());
        prevButton.addActionListener(e -> showPreviousSolution());
        resetButton.addActionListener(e -> resetBoard());
        sizeComboBox.addActionListener(e -> changeBoardSize());
        // Изначально кнопки навигации отключены
        nextButton.setEnabled(false);
        prevButton.setEnabled(false);
    }
    private void setupLayout() {
        // Панель управления
        controlPanel.add(new JLabel("Размер доски:"));
        controlPanel.add(sizeComboBox);
        controlPanel.add(solveButton);
        controlPanel.add(prevButton);
        controlPanel.add(nextButton);
        controlPanel.add(resetButton);
        controlPanel.add(solutionLabel);
        add(boardPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);
        drawEmptyBoard();
    }
    private void drawEmptyBoard() {
        boardPanel.removeAll();
        boardPanel.setLayout(new GridLayout(boardSize, boardSize));
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                JPanel square = new JPanel(new BorderLayout());
                square.setPreferredSize(new Dimension(60, 60));
                // Чередование цветов клеток
                if ((row + col) % 2 == 0) {
                    square.setBackground(Color.WHITE);
                } else {
                    square.setBackground(Color.GRAY);
                }
                square.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                boardPanel.add(square);
            }
        }
        boardPanel.revalidate();
        boardPanel.repaint();
    }
    private void drawSolution(int[] queens) {
        boardPanel.removeAll();
        boardPanel.setLayout(new GridLayout(boardSize, boardSize));
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                JPanel square = new JPanel(new BorderLayout());
                square.setPreferredSize(new Dimension(60, 60));
// Чередование цветов клеток
                if ((row + col) % 2 == 0) {
                    square.setBackground(Color.WHITE);
                } else {
                    square.setBackground(Color.GRAY);
                }
                square.setBorder(BorderFactory.createLineBorder(Color.BLACK));
// Если в этой клетке стоит ферзь
                if (queens[col] == row) {
                    if (queenIcon != null) {
                        JLabel queenLabel = new JLabel(queenIcon);
                        square.add(queenLabel, BorderLayout.CENTER);
                    } else {
// Запасной вариант - красный круг
                        JLabel queenLabel = new JLabel("♛", SwingConstants.CENTER);
                        queenLabel.setFont(new Font("Serif", Font.BOLD, 30));
                        queenLabel.setForeground(Color.RED);
                        square.add(queenLabel, BorderLayout.CENTER);
                    }
                }
                boardPanel.add(square);
            }
        }
        boardPanel.revalidate();
        boardPanel.repaint();
    }
    private class SolveButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            solveNQueens();
        }
    }
    private void solveNQueens() {
        solutions = new ArrayList<>();
        currentSolutionIndex = 0;
        int[] queens = new int[boardSize];
        solve(queens, 0);
        if (solutions.isEmpty()) {
            solutionLabel.setText("Решений не найдено");
            nextButton.setEnabled(false);
            prevButton.setEnabled(false);
        } else {
            solutionLabel.setText("Решение " + (currentSolutionIndex + 1) + " из " + solutions.size());
            drawSolution(solutions.get(currentSolutionIndex));
            nextButton.setEnabled(solutions.size() > 1);
            prevButton.setEnabled(false);
        }
    }
    private void solve(int[] queens, int col) {
        if (col == boardSize) {
            solutions.add(queens.clone());
            return;
        }
        for (int row = 0; row < boardSize; row++) {
            if (isSafe(queens, col, row)) {
                queens[col] = row;
                solve(queens, col + 1);
            }
        }
    }
    private boolean isSafe(int[] queens, int col, int row) {
// Проверка строки и диагоналей
        for (int i = 0; i < col; i++) {
            if (queens[i] == row ||
                    Math.abs(queens[i] - row) == Math.abs(i - col)) {
                return false;
            }
        }
        return true;
    }
    private void showNextSolution() {
        if (solutions != null && currentSolutionIndex < solutions.size() - 1) {
            currentSolutionIndex++;
            drawSolution(solutions.get(currentSolutionIndex));
            solutionLabel.setText("Решение " + (currentSolutionIndex + 1) + " из " +
                    solutions.size());
            prevButton.setEnabled(true);
            nextButton.setEnabled(currentSolutionIndex < solutions.size() - 1);
        }
    }
    private void showPreviousSolution() {
        if (solutions != null && currentSolutionIndex > 0) {
            currentSolutionIndex--;
            drawSolution(solutions.get(currentSolutionIndex));
            solutionLabel.setText("Решение " + (currentSolutionIndex + 1) + " из " +
                    solutions.size());
            nextButton.setEnabled(true);
            prevButton.setEnabled(currentSolutionIndex > 0);
        }
    }
    private void resetBoard() {
        currentSolutionIndex = 0;
        solutions = null;
        solutionLabel.setText("Выберите размер и нажмите 'Решить'");
        nextButton.setEnabled(false);
        prevButton.setEnabled(false);
        drawEmptyBoard();
    }
    private void changeBoardSize() {
        boardSize = (Integer) sizeComboBox.getSelectedItem();
        resetBoard();
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new NQueensSolver();
        });
    }
}
