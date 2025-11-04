import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AppCalculator extends JFrame implements ActionListener {
    private JTextField display;
    private double num1 = 0, num2 = 0, result = 0;
    private char operator;
    private boolean newOperation = true;

    public AppCalculator() {
        // --- Window Setup ---
        setTitle("Smart Calculator");
        setSize(340, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(245, 245, 250));

        // --- Display Area ---
        display = new JTextField();
        display.setFont(new Font("Segoe UI", Font.BOLD, 36));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setForeground(Color.BLACK);
        display.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        add(display, BorderLayout.NORTH);

        // --- Button Panel ---
        String[] buttons = {
            "7", "8", "9", "+",
            "6", "5", "4", "-",
            "3", "2", "1", "*",
            ".", "0", "=", "/"
        };

        JPanel panel = new JPanel(new GridLayout(4, 4, 10, 10));
        panel.setBackground(new Color(245, 245, 250));
        for (String text : buttons) {
            JButton btn = createButton(text);
            panel.add(btn);
        }
        add(panel, BorderLayout.CENTER);

        // --- Bottom Row (CE, CLR) ---
        JPanel bottom = new JPanel(new GridLayout(1, 2, 10, 10));
        bottom.setBackground(new Color(245, 245, 250));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        bottom.add(createButton("CE"));
        bottom.add(createButton("CLR"));
        add(bottom, BorderLayout.SOUTH);

        // --- Center and Show ---
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btn.setBackground(new Color(255, 255, 255));
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));
        btn.setOpaque(true);

        // Rounded effect & hover animation
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(230, 230, 255));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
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
            try {
                num1 = Double.parseDouble(display.getText());
                operator = cmd.charAt(0);
                display.setText("");
            } catch (Exception ex) {
                display.setText("Error");
            }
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
        SwingUtilities.invokeLater(AppCalculator::new);
    }
}
