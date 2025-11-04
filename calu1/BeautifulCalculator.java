import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BeautifulCalculator extends JFrame implements ActionListener {
    private JTextField display;
    private double num1 = 0, num2 = 0, result = 0;
    private char operator;
    private boolean newOperation = true;

    public BeautifulCalculator() {
        setTitle("Beautiful Calculator");
        setSize(320, 460);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(40, 44, 52));

        // Display area
        display = new JTextField();
        display.setFont(new Font("Digital-7 Mono", Font.BOLD, 36));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBackground(new Color(33, 37, 43));
        display.setForeground(new Color(0, 255, 100));
        display.setEditable(false);
        display.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(display, BorderLayout.NORTH);

        // Buttons grid
        String[] buttons = {
            "7", "8", "9", "+",
            "6", "5", "4", "-",
            "3", "2", "1", "*",
            ".", "0", "=", "/"
        };
        JPanel panel = new JPanel(new GridLayout(4, 4, 10, 10));
        panel.setBackground(new Color(40, 44, 52));

        for (String text : buttons) {
            JButton btn = createButton(text);
            panel.add(btn);
        }

        add(panel, BorderLayout.CENTER);

        // Bottom row (CE, CLR)
        JPanel bottom = new JPanel(new GridLayout(1, 2, 10, 10));
        bottom.setBackground(new Color(40, 44, 52));
        JButton ce = createButton("CE");
        JButton clr = createButton("CLR");
        bottom.add(ce);
        bottom.add(clr);
        add(bottom, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 20));
        btn.setBackground(new Color(75, 81, 93));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(100, 105, 115), 2));
        btn.setOpaque(true);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(95, 100, 110));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(75, 81, 93));
            }
        });

        btn.addActionListener(this);
        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (cmd.matches("[0-9\\.]")) {
            if (newOperation) {
                display.setText("");
                newOperation = false;
            }
            display.setText(display.getText() + cmd);
        } 
        else if (cmd.matches("[\\+\\-\\*/]")) {
            num1 = Double.parseDouble(display.getText());
            operator = cmd.charAt(0);
            display.setText("");
        } 
        else if (cmd.equals("=")) {
            try {
                num2 = Double.parseDouble(display.getText());
                switch (operator) {
                    case '+': result = num1 + num2; break;
                    case '-': result = num1 - num2; break;
                    case '*': result = num1 * num2; break;
                    case '/': 
                        if (num2 == 0) throw new ArithmeticException();
                        result = num1 / num2; 
                        break;
                }
                display.setText(String.valueOf(result));
                newOperation = true;
            } catch (Exception ex) {
                display.setText("Error");
                newOperation = true;
            }
        } 
        else if (cmd.equals("CE")) {
            display.setText("");
        } 
        else if (cmd.equals("CLR")) {
            num1 = num2 = result = 0;
            operator = '\0';
            display.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BeautifulCalculator::new);
    }
}
