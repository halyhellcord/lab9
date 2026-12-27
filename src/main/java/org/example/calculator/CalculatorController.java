package org.example.calculator;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;

public class CalculatorController {
    @FXML
    private TextField display;

    @FXML
    private Label errorLabel;

    private String expression = "";
    private boolean expectingOperand = true;

    @FXML
    public void initialize() {
        display.setText("");
        errorLabel.setText("");
    }

    @FXML
    private void onDigit(ActionEvent event) {
        String digit = ((Button) event.getSource()).getText();
        clearError();
        appendDigit(digit);
    }

    @FXML
    private void onDot() {
        clearError();
        appendDot();
    }

    @FXML
    private void onOperator(ActionEvent event) {
        String op = ((Button) event.getSource()).getText();
        clearError();
        appendOperator(op);
    }

    @FXML
    private void onEquals() {
        clearError();
        evaluate();
    }

    @FXML
    private void onClear() {
        clearAll();
    }

    @FXML
    private void onBackspace() {
        clearError();
        backspace();
    }

    @FXML
    private void onNegate() {
        clearError();
        toggleSign();
    }

    public void clearAll() {
        expression = "";
        expectingOperand = true;
        display.setText("");
        errorLabel.setText("");
    }

    public void backspace() {
        if (expression.isEmpty()) {
            return;
        }
        expression = expression.substring(0, expression.length() - 1);
        display.setText(expression);
        expectingOperand = expression.isEmpty()
            || isOperator(expression.charAt(expression.length() - 1));
    }

    public void appendDigit(String digit) {
        if (!expectingOperand) {
            expression = "";
            expectingOperand = true;
        }
        String lastToken = getLastNumber();
        if (lastToken.equals("0") && !digit.equals("0")) {
            expression = expression.substring(0, expression.length() - 1);
        } else if (lastToken.equals("0") && digit.equals("0")) {
            return;
        }
        if (lastToken.contains(".")) {
            String afterDot = lastToken.substring(lastToken.indexOf('.') + 1);
            if (afterDot.length() >= 8) {
                return;
            }
        } else if (lastToken.length() >= 12) {
            return;
        }
        expression += digit;
        display.setText(expression);
    }

    public void appendDot() {
        if (!expectingOperand) {
            expression = "";
            expectingOperand = true;
        }
        String lastToken = getLastNumber();
        if (lastToken.contains(".")) {
            return;
        }
        if (lastToken.isEmpty()) {
            expression += "0";
        }
        expression += ".";
        display.setText(expression);
    }

    public void appendOperator(String op) {
        if (expression.isEmpty()) {
            if (op.equals("−")) {
                expression = "−";
                display.setText(expression);
                return;
            }
            expression = "0" + op;
            display.setText(expression);
            expectingOperand = true;
            return;
        }
        char last = expression.charAt(expression.length() - 1);
        if (isOperator(last)) {
            if (last == '-' || last == '−') {
                if (expression.length() == 1) {
                    if (op.equals("−")) {
                        return;
                    }
                    expression = "";
                } else {
                    expression = expression.substring(0, expression.length() - 1);
                }
            } else {
                expression = expression.substring(0, expression.length() - 1);
            }
        }
        expression += op;
        expectingOperand = true;
        display.setText(expression);
    }

    public void toggleSign() {
        if (expression.isEmpty()) {
            expression = "−";
            display.setText(expression);
            return;
        }
        char last = expression.charAt(expression.length() - 1);
        if (isOperator(last)) {
            if (last == '−' || last == '-') {
                expression = expression.substring(0, expression.length() - 1);
            } else {
                expression += "−";
            }
            display.setText(expression);
            return;
        }
        String number = getLastNumber();
        int start = expression.length() - number.length();
        if (start > 0 && (expression.charAt(start - 1) == '−' || expression.charAt(start - 1) == '-')) {
            expression = expression.substring(0, start - 1) + number;
        } else {
            expression = expression.substring(0, start) + "−" + number;
        }
        display.setText(expression);
    }

    public void evaluate() {
        if (expression.isEmpty()) {
            return;
        }
        String expr = expression;
        if (isOperator(expr.charAt(expr.length() - 1))) {
            expr = expr.substring(0, expr.length() - 1);
        }
        try {
            double value = calculate(expr);
            expression = formatNumber(value);
            display.setText(expression);
            expectingOperand = false;
        } catch (ArithmeticException ex) {
            errorLabel.setText("Ошибка: деление на ноль");
            expression = "";
            expectingOperand = true;
        } catch (RuntimeException ex) {
            errorLabel.setText("Ошибка: некорректная запись");
            expression = "";
            expectingOperand = true;
        }
    }

    private double calculate(String expr) {
        List<Double> numbers = new ArrayList<>();
        List<Character> operators = new ArrayList<>();

        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (c == '-' || c == '−') {
                if (numbers.isEmpty() || (i > 0 && isOperator(expr.charAt(i - 1)))) {
                    numbers.add(0.0);
                    operators.add('-');
                    i++;
                    continue;
                }
                operators.add('-');
                i++;
                continue;
            }
            if (isOperator(c)) {
                operators.add(c);
                i++;
                continue;
            }
            int start = i;
            while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                i++;
            }
            if (start == i) {
                throw new RuntimeException("Некорректная запись");
            }
            numbers.add(Double.parseDouble(expr.substring(start, i)));
        }

        for (int k = 0; k < operators.size(); k++) {
            char op = operators.get(k);
            if (op == '×' || op == '÷') {
                double a = numbers.get(k);
                double b = numbers.get(k + 1);
                double value;
                if (op == '×') {
                    value = a * b;
                } else {
                    if (b == 0.0) {
                        throw new ArithmeticException("Деление на ноль");
                    }
                    value = a / b;
                }
                numbers.set(k, value);
                numbers.remove(k + 1);
                operators.remove(k);
                k--;
            }
        }

        double value = numbers.get(0);
        for (int k = 0; k < operators.size(); k++) {
            char op = operators.get(k);
            double b = numbers.get(k + 1);
            if (op == '+') {
                value += b;
            } else if (op == '-' || op == '−') {
                value -= b;
            }
        }
        return value;
    }

    private String getLastNumber() {
        int i = expression.length() - 1;
        while (i >= 0 && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
            i--;
        }
        return expression.substring(i + 1);
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '−' || c == '×' || c == '÷';
    }

    private String formatNumber(double value) {
        if (Double.isInfinite(value) || Double.isNaN(value)) {
            throw new RuntimeException("Недопустимое значение");
        }
        if (value == Math.rint(value) && Math.abs(value) < 1e12) {
            return String.valueOf((long) value);
        }
        String text = String.valueOf(value);
        if (text.length() > 16) {
            text = text.substring(0, 16);
        }
        return text;
    }

    private void clearError() {
        if (errorLabel != null) {
            errorLabel.setText("");
        }
    }
}