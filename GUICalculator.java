import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

interface CalculatorOperations {
    double add(double a, double b);
    double subtract(double a, double b);
    double multiply(double a, double b);
    double divide(double a, double b);
}

abstract class CalculatorBase {
    protected double result;
    public double getResult() { return result; }
}

class CalculatorEngine extends CalculatorBase implements CalculatorOperations {
    public double add(double a, double b) { return a + b; }
    public double subtract(double a, double b) { return a - b; }
    public double multiply(double a, double b) { return a * b; }
    public double divide(double a, double b) {
        if (b == 0) throw new ArithmeticException("Error");
        return a / b;
    }
}

public class GUICalculator extends JFrame implements ActionListener {

    private JLabel historyDisplay;
    private JTextField mainDisplay;
    private CalculatorEngine engine;
    
    private String currentOperator = "";
    private double firstOperand = 0;
    private boolean isAwaitingNewNumber = true;

    public GUICalculator() {
        engine = new CalculatorEngine();
        setupWindow();
        buildUserInterface();
    }

    private void setupWindow() {
        setTitle("Calculator");
        setSize(320, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void buildUserInterface() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints layoutRules = new GridBagConstraints();
        layoutRules.fill = GridBagConstraints.BOTH;
        layoutRules.insets = new Insets(4, 4, 4, 4);

        historyDisplay = new JLabel(" ");
        historyDisplay.setHorizontalAlignment(SwingConstants.RIGHT);
        historyDisplay.setFont(new Font("Arial", Font.PLAIN, 14));
        historyDisplay.setForeground(Color.DARK_GRAY);
        positionComponent(mainPanel, historyDisplay, layoutRules, 0, 0, 4, 1, 0.2);

        mainDisplay = new JTextField("0");
        mainDisplay.setEditable(false);
        mainDisplay.setHorizontalAlignment(JTextField.RIGHT);
        mainDisplay.setFont(new Font("Arial", Font.BOLD, 32));
        mainDisplay.setBorder(null);
        mainDisplay.setBackground(mainPanel.getBackground());
        positionComponent(mainPanel, mainDisplay, layoutRules, 0, 1, 4, 1, 0.8);

        layoutRules.weighty = 1.0;

        String[][] buttonLayout = {
            {"C", "/", "*", "-"},
            {"7", "8", "9", "+"},
            {"4", "5", "6", ""},
            {"1", "2", "3", "="},
            {"0", "", ".", ""}
        };

        for (int row = 0; row < buttonLayout.length; row++) {
            for (int col = 0; col < buttonLayout[row].length; col++) {
                String buttonText = buttonLayout[row][col];
                
                if (buttonText.isEmpty()) continue;

                JButton button = createStandardButton(buttonText);
                int gridRow = row + 2; 

                if (buttonText.equals("+") || buttonText.equals("=")) {
                    positionComponent(mainPanel, button, layoutRules, col, gridRow, 1, 2, 1.0);
                } else if (buttonText.equals("0")) {
                    positionComponent(mainPanel, button, layoutRules, col, gridRow, 2, 1, 1.0);
                } else {
                    positionComponent(mainPanel, button, layoutRules, col, gridRow, 1, 1, 1.0);
                }
            }
        }

        add(mainPanel);
    }

    private JButton createStandardButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 18));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(60, 60));
        button.addActionListener(this);
        return button;
    }

    private void positionComponent(JPanel panel, Component comp, GridBagConstraints rules, 
                                   int x, int y, int width, int height, double weightY) {
        rules.gridx = x; 
        rules.gridy = y;
        rules.gridwidth = width; 
        rules.gridheight = height;
        rules.weightx = 1.0;
        rules.weighty = weightY;
        panel.add(comp, rules);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        String input = event.getActionCommand();

        if ("0123456789.".contains(input)) {
            processNumber(input);
        } else if (input.equals("C")) {
            resetCalculator();
        } else if (input.equals("=")) {
            computeResult();
        } else {
            processOperator(input);
        }
    }

    private void processNumber(String digit) {
        if (isAwaitingNewNumber) {
            mainDisplay.setText(digit.equals(".") ? "0." : digit);
            isAwaitingNewNumber = false;
        } else {
            if (digit.equals(".") && mainDisplay.getText().contains(".")) return;
            mainDisplay.setText(mainDisplay.getText() + digit);
        }
    }

    private void processOperator(String operator) {
        firstOperand = Double.parseDouble(mainDisplay.getText());
        currentOperator = operator;
        historyDisplay.setText(formatForDisplay(firstOperand) + " " + currentOperator);
        isAwaitingNewNumber = true;
    }

    private void computeResult() {
        if (currentOperator.isEmpty()) return;
        
        try {
            double secondOperand = Double.parseDouble(mainDisplay.getText());
            double finalResult = 0;
            
            historyDisplay.setText(formatForDisplay(firstOperand) + " " + currentOperator + " " + formatForDisplay(secondOperand) + " =");
            
            switch (currentOperator) {
                case "+": finalResult = engine.add(firstOperand, secondOperand); break;
                case "-": finalResult = engine.subtract(firstOperand, secondOperand); break;
                case "*": finalResult = engine.multiply(firstOperand, secondOperand); break;
                case "/": finalResult = engine.divide(firstOperand, secondOperand); break;
            }
            
            mainDisplay.setText(formatForDisplay(finalResult));
        } catch (ArithmeticException ex) {
            mainDisplay.setText("Error");
        }
        
        currentOperator = "";
        isAwaitingNewNumber = true;
    }

    private void resetCalculator() {
        mainDisplay.setText("0");
        historyDisplay.setText(" "); 
        currentOperator = "";
        firstOperand = 0;
        isAwaitingNewNumber = true;
    }

    private String formatForDisplay(double number) {
        if (number == (long) number) {
            return String.valueOf((long) number);
        }
        return String.valueOf(number);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GUICalculator().setVisible(true));
    }
}