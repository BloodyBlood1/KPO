import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main extends JFrame implements ActionListener {

    // Компоненты интерфейса
    private JTextField display;
    private JPanel buttonPanel;

    // Переменные для вычислений
    private double num1 = 0;
    private double num2 = 0;
    private String operator = "";
    private boolean startNewNumber = true;

    public Main() {
        // Настройка окна
        setTitle("Калькулятор");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 550);
        setLocationRelativeTo(null);
        setResizable(false);

        // Создание интерфейса
        createUI();

        setVisible(true);
    }

    private void createUI() {
        // Основная панель
        setLayout(new BorderLayout(5, 5));

        // Дисплей
        display = new JTextField("0");
        display.setFont(new Font("Arial", Font.BOLD, 32));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        add(display, BorderLayout.NORTH);

        // Панель кнопок
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Кнопки калькулятора
        String[] buttons = {
                "C", "⌫", "%", "÷",
                "7", "8", "9", "×",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "±", "0", ".", "="
        };

        for (String text : buttons) {
            JButton button = createButton(text);
            buttonPanel.add(button);
        }

        add(buttonPanel, BorderLayout.CENTER);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setFocusPainted(false);
        button.addActionListener(this);
        button.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        button.setPreferredSize(new Dimension(80, 80));

        // Цветовая схема
        if (text.matches("[0-9.]")) {
            // Цифры и точка
            button.setBackground(new Color(255, 255, 255));
            button.setForeground(Color.BLACK);
        } else if (text.equals("=")) {
            // Равно
            button.setBackground(new Color(0, 122, 255));
            button.setForeground(Color.BLACK);
            button.setFont(new Font("Arial", Font.BOLD, 24));
        } else if (text.matches("[+\\-×÷]")) {
            // Операторы
            button.setBackground(new Color(255, 149, 0));
            button.setForeground(Color.BLACK);
            button.setFont(new Font("Arial", Font.BOLD, 28));
        } else if (text.equals("%")) {
            // Процент
            button.setBackground(new Color(165, 165, 165));
            button.setForeground(Color.BLACK);
        } else {
            // Остальные (C, ⌫, ±)
            button.setBackground(new Color(211, 211, 211));
            button.setForeground(Color.BLACK);
        }

        return button;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        try {
            if (command.matches("[0-9]")) {
                // Цифры
                handleNumber(command);
            } else if (command.equals(".")) {
                // Десятичная точка
                handleDecimal();
            } else if (command.matches("[+\\-×÷%]")) {
                // Операторы
                handleOperator(command);
            } else if (command.equals("=")) {
                // Равно
                handleEquals();
            } else if (command.equals("C")) {
                // Очистить все
                handleClear();
            } else if (command.equals("⌫")) {
                // Backspace
                handleBackspace();
            } else if (command.equals("±")) {
                // Изменить знак
                handleSign();
            }
        } catch (Exception ex) {
            display.setText("Ошибка");
            startNewNumber = true;
        }
    }

    private void handleNumber(String digit) {
        if (startNewNumber) {
            display.setText(digit);
            startNewNumber = false;
        } else {
            String currentText = display.getText();
            if (currentText.equals("0")) {
                display.setText(digit);
            } else {
                // Ограничение длины
                if (currentText.length() < 15) {
                    display.setText(currentText + digit);
                }
            }
        }
    }

    private void handleDecimal() {
        String currentText = display.getText();
        if (startNewNumber) {
            display.setText("0.");
            startNewNumber = false;
        } else if (!currentText.contains(".")) {
            display.setText(currentText + ".");
        }
    }

    private void handleOperator(String op) {
        if (!operator.isEmpty() && !startNewNumber) {
            handleEquals();
        }

        num1 = Double.parseDouble(display.getText());
        operator = op;
        startNewNumber = true;
    }

    private void handleEquals() {
        if (operator.isEmpty()) {
            return;
        }

        num2 = Double.parseDouble(display.getText());
        double result = 0;

        switch (operator) {
            case "+":
                result = num1 + num2;
                break;
            case "-":
                result = num1 - num2;
                break;
            case "×":
                result = num1 * num2;
                break;
            case "÷":
                if (num2 == 0) {
                    display.setText("Ошибка: деление на 0");
                    startNewNumber = true;
                    operator = "";
                    return;
                }
                result = num1 / num2;
                break;
            case "%":
                result = num1 % num2;
                break;
        }

        // Форматирование результата
        String formattedResult;
        if (result == (long) result && !Double.isInfinite(result)) {
            formattedResult = String.valueOf((long) result);
        } else {
            formattedResult = String.format("%.10f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
        }

        // Ограничение длины
        if (formattedResult.length() > 15) {
            formattedResult = String.format("%.6e", result);
        }

        display.setText(formattedResult);

        operator = "";
        startNewNumber = true;
    }

    private void handleClear() {
        display.setText("0");
        num1 = 0;
        num2 = 0;
        operator = "";
        startNewNumber = true;
    }

    private void handleBackspace() {
        String currentText = display.getText();
        if (currentText.length() > 1 && !currentText.equals("0")) {
            display.setText(currentText.substring(0, currentText.length() - 1));
        } else {
            display.setText("0");
            startNewNumber = true;
        }
    }

    private void handleSign() {
        String currentText = display.getText();
        if (currentText.equals("0") || currentText.equals("Ошибка")) {
            return;
        }

        double value = Double.parseDouble(currentText);
        value = -value;

        if (value == (long) value) {
            display.setText(String.valueOf((long) value));
        } else {
            display.setText(String.valueOf(value));
        }
    }

    public static void main(String[] args) {
        // Установка внешнего вида системы
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Запуск калькулятора в потоке обработки событий
        SwingUtilities.invokeLater(() -> new Main());
    }
}