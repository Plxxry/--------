// Логика панели игры: отрисовка доски, шашек, обработка кликов мыши и клавиатуры

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

public class GamePanel extends JPanel {
    private static final int CELL_SIZE = 80;
    private static final int PADDING = 40;

    private final GameState game;
    private final ComputerPlayer computer;
    private Position selected;
    private Position cursor; 

    public GamePanel() {
        game = new GameState(8, 8);
        computer = new ComputerPlayer(Board.BLUE);
        cursor = new Position(5, 0);

        int w = game.getBoard().getCols() * CELL_SIZE + 2 * PADDING; // ширина панели с учётом отступов
        int h = game.getBoard().getRows() * CELL_SIZE + 2 * PADDING;
        setPreferredSize(new Dimension(w, h)); 
        setBackground(Color.WHITE);
        setFocusable(true); // фокус клавиатуры для обработки событий клавиш

        addMouseListener(new MouseAdapter() { // отслеживание кликов мыши
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow(); // запрашиваем фокус, чтобы панель могла получать события клавиатуры
                Position p = pixelToCell(e.getX(), e.getY()); // координаты клика в клетку доски
                if (p == null) return; // если клик вне доски, ничего не делаем
                cursor = p;
                handleSelectOrMove(p);
                repaint(); // перерисовываем панель после изменения состояния игры
            }
        });

        addKeyListener(new KeyAdapter() { // отслеживание нажатий клавиш
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode());
                repaint();
            }
        });
    }

private Position pixelToCell(int x, int y) { // преобразование координат клика в клетку доски
    int boardWidth = game.getBoard().getCols() * CELL_SIZE; // ширина доски в пикселях
    int boardHeight = game.getBoard().getRows() * CELL_SIZE;

    if (x < PADDING || x >= PADDING + boardWidth || y < PADDING || y >= PADDING + boardHeight) { // если клик вне доски, возвращаем null
        return null;
    }

    int col = (x - PADDING) / CELL_SIZE;
    int row = (y - PADDING) / CELL_SIZE;

    return new Position(row, col);
}

    private void handleKey(int code) { // обработка нажатий клавиш
        int rows = game.getBoard().getRows();
        int cols = game.getBoard().getCols();

        switch (code) { // обработка клавиш
            case KeyEvent.VK_UP:
                cursor = new Position(Math.max(0, cursor.row - 1), cursor.col); // перемещаем курсор по доске, не выходя за её пределы (Math.max и Math.min)
                break;
            case KeyEvent.VK_DOWN:
                cursor = new Position(Math.min(rows - 1, cursor.row + 1), cursor.col);
                break;
            case KeyEvent.VK_LEFT:
                cursor = new Position(cursor.row, Math.max(0, cursor.col - 1));
                break;
            case KeyEvent.VK_RIGHT:
                cursor = new Position(cursor.row, Math.min(cols - 1, cursor.col + 1));
                break;
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_SPACE:
                handleSelectOrMove(cursor);
                break;
            case KeyEvent.VK_ESCAPE:
                selected = null;
                break;
        }
    }

        private void handleSelectOrMove(Position clicked) {
        if (game.isGameOver()) return; // после конца партии ходы не принимаем

        int cell = game.getBoard().get(clicked.row, clicked.col);

        if (selected == null) {
            if (cell == game.getCurrentPlayer()) {
                selected = clicked;
            }
            return;
        }

        if (selected.row == clicked.row && selected.col == clicked.col) {
            selected = null;
        } else if (cell == game.getCurrentPlayer()) {
            selected = clicked;
        } else {
            Move move = new Move(selected, clicked);
            if (game.makeMove(move)) {
                selected = null;

                // Если сейчас очередь компьютера, он делает свой ход.
                if (!game.isGameOver()
                        && game.getCurrentPlayer() == Board.BLUE) {

                    Move computerMove = computer.chooseMove(game);

                    if (computerMove != null) {
                        game.makeMove(computerMove);
                    }
                }
            }
            // если ход невалидный — выделение оставляем, чтобы можно было попробовать другое поле
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Board board = game.getBoard();
        int rows = board.getRows();
        int cols = board.getCols();

        // Заголовок/статус
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        String status = "Ход: " + (game.getCurrentPlayer() == Board.ORANGE ? "Оранжевые" : "Синие");
        if (selected != null) {
            status += "  |  Выбрана шашка " + selected.toString();
        }
        g2.drawString(status, PADDING, PADDING - 15); // выводим статус игры над доской

        // Координаты
        g2.setFont(new Font("Arial", Font.PLAIN, 14)); // Font.PLAIN для обычного текста
        g2.setColor(Color.DARK_GRAY);
        for (int c = 0; c < cols; c++) {
            g2.drawString(String.valueOf(c + 1), PADDING + c * CELL_SIZE + CELL_SIZE / 2 - 5, PADDING - 2); // нумерация столбцов сверху
        }
        for (int r = 0; r < rows; r++) {
            g2.drawString(String.valueOf(r + 1), 10, PADDING + r * CELL_SIZE + CELL_SIZE / 2 + 5); // нумерация строк слева
        }

        // Клетки и шашки
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int x = PADDING + c * CELL_SIZE;
                int y = PADDING + r * CELL_SIZE;

                g2.setColor(((r + c) % 2 == 0) ? new Color(0xF0, 0xE6, 0xD0) : new Color(0xC8, 0xB8, 0x9C)); // шахматная раскраска клеток
                g2.fillRect(x, y, CELL_SIZE, CELL_SIZE); // заливка


                int value = board.get(r, c);
                if (value != Board.EMPTY) { // рисуем шашку
                    g2.setColor(value == Board.ORANGE 
                            ? new Color(0xFF, 0x99, 0x00)
                            : new Color(0x30, 0x40, 0xC0));
                    g2.fillOval(x + 10, y + 10, CELL_SIZE - 20, CELL_SIZE - 20);
                }

                if (selected != null && selected.row == r && selected.col == c) { // если шашка выбрана, рисуем желтую рамку вокруг неё
                    g2.setColor(Color.YELLOW);
                    g2.setStroke(new BasicStroke(4));
                    g2.drawOval(x + 6, y + 6, CELL_SIZE - 12, CELL_SIZE - 12);
                }

                if (cursor != null && cursor.row == r && cursor.col == c) { // если клетка под курсором, рисуем красную рамку вокруг неё
                    g2.setColor(Color.RED);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRect(x + 2, y + 2, CELL_SIZE - 4, CELL_SIZE - 4);
                }
            }
        }
    }
}