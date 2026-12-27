package org.example.calculator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class CalculatorApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/calculator.fxml"));
        Parent root = loader.load();
        CalculatorController controller = loader.getController();

        Scene scene = new Scene(root);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> handleKey(event, controller));

        stage.setTitle("Калькулятор");
        stage.setScene(scene);
        stage.setMinWidth(280);
        stage.setMinHeight(360);
        stage.show();
    }

    private void handleKey(KeyEvent event, CalculatorController controller) {
        KeyCode code = event.getCode();

        if (code.isDigitKey()) {
            String digit = code.getName().replace("Numpad ", "");
            if (digit.matches("\\d")) {
                controller.appendDigit(digit);
                event.consume();
            }
            return;
        }

        if (code == KeyCode.PERIOD || code == KeyCode.DECIMAL) {
            controller.appendDot();
        } else if (code == KeyCode.ADD) {
            controller.appendOperator("+");
        } else if (code == KeyCode.SUBTRACT) {
            controller.appendOperator("−");
        } else if (code == KeyCode.MULTIPLY) {
            controller.appendOperator("×");
        } else if (code == KeyCode.DIVIDE) {
            controller.appendOperator("÷");
        } else if (code == KeyCode.ENTER || code == KeyCode.EQUALS) {
            controller.evaluate();
        } else if (code == KeyCode.BACK_SPACE) {
            controller.backspace();
        } else if (code == KeyCode.ESCAPE) {
            controller.clearAll();
        } else if (code == KeyCode.F9) {
            controller.toggleSign();
        } else {
            return;
        }
        event.consume();
    }

    public static void main(String[] args) {
        launch(args);
    }
}