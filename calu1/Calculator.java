import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Calculator extends JFrame implements ActionListener {
    // Components
    JTextField display;
    JButton[] buttons;
    String[] labels = {
        "7", "8", "9", "+",
        "6", "5", "4", "-",
        "3", "2", "1", "*",
        ".", "0", "=", "/"
    };
    JButton ceButton, clrButton;
    double num1 = 0, num2 = 0, result = 0;
    char operator;

    public Calculator() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(250, 350);
        setLayout(new BorderLayout(5, 5));

        // Display field
        display = new JTextField();
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        add(display, BorderLayout.NORTH);

        // Panel for main buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(4, 4, 5, 5));
        buttons = new JButton[16];

        for (int i = 0; i < 16; i++) {
            buttons[i] = new JButton(labels[i]);
            buttons[i].setFont(new Font("Arial", Font.BOLD, 18));
            buttons[i].addActionListener(this);
            buttonPanel.add(buttons[i]);
        }

        add(buttonPanel, BorderLayout.CENTER);

        // Panel for CE and CLR buttons
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(1, 2, 5, 5));
        ceButton = new JButton("CE");
        clrButton = new JButton("CLR");
        ceButton.setFont(new Font("Arial", Font.BOLD, 16));
        clrButton.setFont(new Font("Arial", Font.BOLD, 16));
        ceButton.addActionListener(this);
        clrButton.addActionListener(this);
        bottomPanel.add(ceButton);
        bottomPanel.add(clrButton);

        add(bottomPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        for (int i = 0; i < buttons.length; i++) {
            if (src == buttons[i]) {
                String text = buttons[i].getText();

                if (text.charAt(0) >= '0' && text.charAt(0) <= '9' || text.equals(".")) {
                    display.setText(display.getText() + text);
                } else if (text.equals("+") || text.equals("-") || text.equals("*") || text.equals("/")) {
                    num1 = Double.parseDouble(display.getText());
                    operator = text.charAt(0);
                    display.setText("");
                } else if (text.equals("=")) {
                    num2 = Double.parseDouble(display.getText());
                    switch (operator) {
                        case '+': result = num1 + num2; break;
                        case '-': result = num1 - num2; break;
                        case '*': result = num1 * num2; break;
                        case '/': 
                            if (num2 != 0)
                                result = num1 / num2;
                            else {
                                display.setText("Error");
                                return;
                            }
                            break;
                    }
                    display.setText(String.valueOf(result));
                }
                return;
            }
        }

        if (src == ceButton) {
            // Clear current entry
            display.setText("");
        } else if (src == clrButton) {
            // Clear everything
            num1 = num2 = result = 0;
            operator = '\0';
            display.setText("");
        }
    }

    public static void main(String[] args) {
        new Calculator();
    }
}
