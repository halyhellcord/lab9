package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Button calculatorButton = new Button("Калькулятор");
        calculatorButton.setPrefSize(220, 40);
        calculatorButton.setFont(Font.font(14));
        calculatorButton.setOnAction(e -> {
            try {
                new org.example.calculator.CalculatorApp().start(new Stage());
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        Button figuresButton = new Button("Геометрические фигуры");
        figuresButton.setPrefSize(220, 40);
        figuresButton.setFont(Font.font(14));
        figuresButton.setOnAction(e -> {
            try {
                new org.example.figures.FiguresApp().start(new Stage());
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        Label title = new Label("Лабораторная работа №9");
        title.setFont(Font.font(18));

        VBox root = new VBox(14, title, calculatorButton, figuresButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 360, 240);
        stage.setTitle("Лабораторная работа №9");
        stage.setScene(scene);
        stage.setMinWidth(320);
        stage.setMinHeight(220);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}