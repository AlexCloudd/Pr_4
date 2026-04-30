import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class CalculatorApp {
    private String currentValue = "0";
    private Double storedValue = null;
    private String pendingOperation = null;
    private boolean resetDisplay = false;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CalculatorApp().createAndShowUi());
    }

    private void createAndShowUi() {
        JFrame frame = new JFrame("Docker Swing Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(320, 420);
        frame.setLocationRelativeTo(null);

        JTextField display = new JTextField(currentValue);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setFont(new Font("SansSerif", Font.BOLD, 28));
        display.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttons = new JPanel(new GridLayout(4, 4, 8, 8));
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        String[] labels = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "C", "0", "=", "+"
        };

        for (String label : labels) {
            JButton button = new JButton(label);
            button.setFont(new Font("SansSerif", Font.BOLD, 22));
            button.addActionListener(event -> onButtonClick(label, display));
            buttons.add(button);
        }

        frame.add(display, BorderLayout.NORTH);
        frame.add(buttons, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private void onButtonClick(String label, JTextField display) {
        if (label.matches("\\d")) {
            if (resetDisplay || "0".equals(currentValue)) {
                currentValue = label;
                resetDisplay = false;
            } else {
                currentValue += label;
            }
            display.setText(currentValue);
            return;
        }

        if ("C".equals(label)) {
            currentValue = "0";
            storedValue = null;
            pendingOperation = null;
            resetDisplay = false;
            display.setText(currentValue);
            return;
        }

        if ("=".equals(label)) {
            if (pendingOperation != null && storedValue != null) {
                currentValue = formatNumber(applyOperation(storedValue, Double.parseDouble(currentValue), pendingOperation));
                storedValue = null;
                pendingOperation = null;
                resetDisplay = true;
                display.setText(currentValue);
            }
            return;
        }

        if (storedValue == null) {
            storedValue = Double.parseDouble(currentValue);
        } else if (!resetDisplay) {
            storedValue = applyOperation(storedValue, Double.parseDouble(currentValue), pendingOperation);
            display.setText(formatNumber(storedValue));
        }

        pendingOperation = label;
        resetDisplay = true;
    }

    private double applyOperation(double left, double right, String operation) {
        return switch (operation) {
            case "+" -> left + right;
            case "-" -> left - right;
            case "*" -> left * right;
            case "/" -> right == 0 ? 0 : left / right;
            default -> right;
        };
    }

    private String formatNumber(double number) {
        if (number == Math.rint(number)) {
            return Long.toString((long) number);
        }
        return Double.toString(number);
    }
}
