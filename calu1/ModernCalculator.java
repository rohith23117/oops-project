import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class ModernCalculator extends JFrame implements ActionListener {
    private JTextField display;
    private double num1 = 0, num2 = 0, result = 0;
    private char operator = '\0';
    private boolean newOperation = true;

    public ModernCalculator() {
        setTitle("Calculator");
        setSize(340, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        getContentPane().setBackground(Color.BLACK);
        setResizable(false);

        // Display field
        display = new JTextField("0");
        display.setFont(new Font("Segoe UI", Font.BOLD, 48));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.BLACK);
        display.setForeground(Color.WHITE);
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(display, BorderLayout.NORTH);

        // Button panel
        JPanel panel = new JPanel(new GridLayout(5, 4, 5, 5));
        panel.setBackground(Color.BLACK);

        String[] buttons = {
            "AC", "+/-", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", "√", "="
        };

        for (String text : buttons) {
            JButton btn = createButton(text);
            panel.add(btn);
        }

        add(panel, BorderLayout.CENTER);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 22));
        btn.setFocusPainted(false);
        btn.setOpaque(true);

        // Color scheme similar to Windows calculator
        if ("AC".equals(text) || "+/-".equals(text) || "%".equals(text)) {
            btn.setBackground(new Color(200, 200, 200));
            btn.setForeground(Color.BLACK);
        } else if ("÷".equals(text) || "×".equals(text) || "-".equals(text) || "+".equals(text) || "=".equals(text)) {
            btn.setBackground(new Color(255, 140, 0));
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(80, 80, 80));
            btn.setForeground(Color.WHITE);
        }

        btn.addActionListener(this);
        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        try {
            if (cmd.matches("[0-9]")) {
                if (display.getText().equals("0") || newOperation) {
                    display.setText(cmd);
                    newOperation = false;
                } else {
                    display.setText(display.getText() + cmd);
                }
            } else if (cmd.equals(".")) {
                if (!display.getText().contains(".")) {
                    display.setText(display.getText() + ".");
                }
            } else if (cmd.equals("AC")) {
                display.setText("0");
                num1 = num2 = result = 0;
                operator = '\0';
            } else if (cmd.equals("+/-")) {
                double value = Double.parseDouble(display.getText());
                value = -value;
                display.setText(format(value));
            } else if (cmd.equals("%")) {
                double value = Double.parseDouble(display.getText());
                value = value / 100;
                display.setText(format(value));
            } else if (cmd.equals("√")) {
                double value = Double.parseDouble(display.getText());
                if (value < 0) {
                    display.setText("Error");
                } else {
                    value = Math.sqrt(value);
                    display.setText(format(value));
                }
            } else if (cmd.equals("÷") || cmd.equals("×") || cmd.equals("-") || cmd.equals("+")) {
                num1 = Double.parseDouble(display.getText());
                operator = cmd.charAt(0);
                newOperation = true;
            } else if (cmd.equals("=")) {
                num2 = Double.parseDouble(display.getText());
                switch (operator) {
                    case '+': result = num1 + num2; break;
                    case '-': result = num1 - num2; break;
                    case '×': result = num1 * num2; break;
                    case '÷':
                        if (num2 == 0) {
                            display.setText("Error");
                            return;
                        }
                        result = num1 / num2;
                        break;
                    default:
                        result = Double.parseDouble(display.getText());
                }
                display.setText(format(result));
                newOperation = true;
            }
        } catch (Exception ex) {
            display.setText("Error");
        }
    }

    private String format(double value) {
        if (value == (long) value)
            return String.format("%d", (long) value);
        else
            return new DecimalFormat("#.########").format(value);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ModernCalculator::new);
    }
}

