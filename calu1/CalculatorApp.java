import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * CalculatorApp - A single-file Swing calculator implementing:
 * - Basic arithmetic
 * - Scientific functions (sin, cos, tan, log, ln, sqrt, pow via ^)
 * - Memory buttons (M+, M-, MR, MC)
 * - History panel
 * - Dark mode toggle
 * - Keyboard input
 * - Error handling
 *
 * To run: javac CalculatorApp.java && java CalculatorApp
 */
public class CalculatorApp extends JFrame {
    private final JTextField display = new JTextField();
    private final JTextArea history = new JTextArea(8, 20);
    private double memory = 0.0;
    private boolean darkMode = false;

    public CalculatorApp() {
        super("Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("SansSerif", Font.PLAIN, 24));
        display.setEditable(false);
        display.setFocusable(true);

        add(display, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(6, 6));

        JPanel buttons = createButtonsPanel();
        center.add(buttons, BorderLayout.CENTER);

        history.setEditable(false);
        history.setLineWrap(true);
        JScrollPane histScroll = new JScrollPane(history);
        histScroll.setBorder(BorderFactory.createTitledBorder("History"));
        histScroll.setPreferredSize(new Dimension(150, 0));

        center.add(histScroll, BorderLayout.EAST);

        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton darkBtn = new JButton("Toggle Dark Mode");
        darkBtn.addActionListener(e -> toggleDarkMode());
        bottom.add(darkBtn);

        add(bottom, BorderLayout.SOUTH);

        // Keyboard support
        addKeyBindings();

        setVisible(true);
    }

    private JPanel createButtonsPanel() {
        String[][] labels = {
                {"7", "8", "9", "/", "sqrt("},
                {"4", "5", "6", "*", "^"},
                {"1", "2", "3", "-", "("},
                {"0", ".", "=", "+", ")"},
                {"sin(", "cos(", "tan(", "log(", "ln("},
                {"M+", "M-", "MR", "MC", "C"}
        };

        JPanel p = new JPanel(new GridLayout(labels.length, labels[0].length, 6, 6));
        for (String[] row : labels) {
            for (String label : row) {
                JButton b = new JButton(label);
                b.setFont(new Font("SansSerif", Font.PLAIN, 16));
                b.addActionListener(e -> onButtonPress(label));
                p.add(b);
            }
        }
        return p;
    }

    private void onButtonPress(String label) {
        switch (label) {
            case "=":
                evaluateExpression();
                break;
            case "C":
                display.setText("");
                break;
            case "M+":
                try { memory += Double.parseDouble(display.getText()); } catch (Exception ex) { /* ignore */ }
                break;
            case "M-":
                try { memory -= Double.parseDouble(display.getText()); } catch (Exception ex) { /* ignore */ }
                break;
            case "MR":
                display.setText(Double.toString(memory));
                break;
            case "MC":
                memory = 0.0;
                break;
            default:
                display.setText(display.getText() + label);
                break;
        }
        display.requestFocusInWindow();
    }

    private void evaluateExpression() {
        String expr = display.getText().trim();
        if (expr.isEmpty()) return;

        try {
            String jsExpr = toJavaScriptExpression(expr);
            ScriptEngine engine = new ScriptEngineManager().getEngineByName("JavaScript");
            Object resultObj = engine.eval(jsExpr);
            String result = resultObj == null ? "" : resultObj.toString();
            display.setText(result);
            history.append(expr + " = " + result + "\n");
        } catch (ScriptException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error evaluating expression: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            history.append(expr + " -> ERROR: " + ex.getMessage() + "\n");
        }
    }

    /**
     * Convert user-friendly expression into JavaScript-friendly expression using Math.* functions.
     * Handles function renames and converts ^ (power) into Math.pow calls where possible.
     */
    private String toJavaScriptExpression(String in) {
        String s = in;
        s = s.replaceAll("×", "*").replaceAll("÷", "/");

        // common functions
        s = s.replaceAll("(?i)sqrt\\(", "Math.sqrt(");
        s = s.replaceAll("(?i)sin\\(", "Math.sin(");
        s = s.replaceAll("(?i)cos\\(", "Math.cos(");
        s = s.replaceAll("(?i)tan\\(", "Math.tan(");
        // log -> log10, ln -> natural log
        s = s.replaceAll("(?i)ln\\(", "Math.log(");
        s = s.replaceAll("(?i)log\\(", "Math.log10(");

        // Handle scientific constants like pi, e
        s = s.replaceAll("(?i)pi", "Math.PI");
        s = s.replaceAll("(?i)e\\b", "Math.E");

        // Convert repeated ^ operations into Math.pow using a simple regex loop.
        // This is a heuristic and handles many (but not all) cases: numbers, decimal, parenthesis blocks.
        Pattern p = Pattern.compile("(\\([^()]*\\)|\\d+(?:\\.\\d+)?)\\s*\\^\\s*(\\([^()]*\\)|\\d+(?:\\.\\d+)?)");
        Matcher m = p.matcher(s);
        while (m.find()) {
            String left = m.group(1);
            String right = m.group(2);
            String pow = "Math.pow(" + left + "," + right + ")";
            s = s.substring(0, m.start()) + pow + s.substring(m.end());
            m = p.matcher(s);
        }

        return s;
    }

    private void toggleDarkMode() {
        darkMode = !darkMode;
        Color bg = darkMode ? Color.DARK_GRAY : null;
        Color fg = darkMode ? Color.WHITE : null;
        getContentPane().setBackground(bg);
        display.setBackground(darkMode ? Color.BLACK : Color.WHITE);
        display.setForeground(fg == null ? Color.BLACK : fg);
        history.setBackground(darkMode ? Color.BLACK : Color.WHITE);
        history.setForeground(fg == null ? Color.BLACK : fg);
        repaint();
    }

    private void addKeyBindings() {
        // Let the root pane catch enter/backspace and numeric keys
        JRootPane root = getRootPane();

        // Digits and operators: append to display
        root.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if ((c >= '0' && c <= '9') || ".+-*/().^".indexOf(c) >= 0) {
                    display.setText(display.getText() + c);
                } else if (c == '\n' || c == '\r') {
                    evaluateExpression();
                } else if (c == '\b') {
                    String t = display.getText();
                    if (!t.isEmpty()) display.setText(t.substring(0, t.length() - 1));
                }
            }
        });

        // Ensure focus so key events arrive
        addWindowFocusListener(new WindowAdapter() {
            public void windowGainedFocus(WindowEvent e) {
                getRootPane().requestFocusInWindow();
            }
        });
    }

    public static void main(String[] args) {
        // Ensure GUI created on EDT
        SwingUtilities.invokeLater(CalculatorApp::new);
    }
}
