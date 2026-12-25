// Конструктор окна игры, создание панели и настройка окна

import java.awt.BorderLayout;

import javax.swing.JFrame;

public class GameFrame extends JFrame {
    private final GamePanel panel; 

    public GameFrame() { // конструктор окна игры
        setTitle("Уголки");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // закрытие окна завершает программу
        setResizable(false); // статический размер окна, чтобы не было проблем с перерисовкой

        panel = new GamePanel(); 
        add(panel, BorderLayout.CENTER); // добавляем панель в центр окна

        pack(); // подгоняем размер окна под содержимое
        setLocationRelativeTo(null); // центрирование
        setVisible(true);

        panel.requestFocusInWindow(); // получаем фокус для обработки клавиатуры
    }
}