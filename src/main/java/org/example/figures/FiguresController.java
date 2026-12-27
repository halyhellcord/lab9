package org.example.figures;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import org.example.geometry2d.Circle;
import org.example.geometry2d.Figure;
import org.example.geometry2d.Rectangle;
import org.example.geometry2d.Triangle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FiguresController {
    @FXML
    private Pane canvasPane;

    @FXML
    private Canvas canvas;

    private final List<Figure> figures = new ArrayList<>();
    private final Random random = new Random();

    private Figure draggedFigure = null;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

    @FXML
    public void initialize() {
        canvas.widthProperty().bind(canvasPane.widthProperty());
        canvas.heightProperty().bind(canvasPane.heightProperty());
        canvas.widthProperty().addListener((obs, oldVal, newVal) -> redraw());
        canvas.heightProperty().addListener((obs, oldVal, newVal) -> redraw());

        canvas.setOnMousePressed(this::onMousePressed);
        canvas.setOnMouseDragged(this::onMouseDragged);
        canvas.setOnMouseReleased(this::onMouseReleased);
    }

    @FXML
    private void onDrawRectangle() {
        double x = random.nextDouble() * canvas.getWidth() * 0.8 + 40;
        double y = random.nextDouble() * canvas.getHeight() * 0.8 + 40;
        double width = 40 + random.nextDouble() * 100;
        double height = 40 + random.nextDouble() * 100;
        Color color = randomColor();
        figures.add(new Rectangle(x, y, width, height, color));
        redraw();
    }

    @FXML
    private void onDrawCircle() {
        double x = random.nextDouble() * canvas.getWidth() * 0.8 + 40;
        double y = random.nextDouble() * canvas.getHeight() * 0.8 + 40;
        double radius = 20 + random.nextDouble() * 50;
        Color color = randomColor();
        figures.add(new Circle(x, y, radius, color));
        redraw();
    }

    @FXML
    private void onDrawTriangle() {
        double x = random.nextDouble() * canvas.getWidth() * 0.8 + 40;
        double y = random.nextDouble() * canvas.getHeight() * 0.8 + 40;
        double base = 40 + random.nextDouble() * 80;
        double height = 40 + random.nextDouble() * 80;
        Color color = randomColor();
        figures.add(new Triangle(x, y, base, height, color));
        redraw();
    }

    @FXML
    private void onClear() {
        figures.clear();
        redraw();
    }

    private void onMousePressed(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY) {
            for (int i = figures.size() - 1; i >= 0; i--) {
                Figure figure = figures.get(i);
                if (figure.contains(event.getX(), event.getY())) {
                    draggedFigure = figure;
                    dragOffsetX = event.getX() - figure.getX();
                    dragOffsetY = event.getY() - figure.getY();
                    figures.remove(i);
                    figures.add(figure);
                    redraw();
                    break;
                }
            }
        } else if (event.getButton() == MouseButton.SECONDARY) {
            for (int i = figures.size() - 1; i >= 0; i--) {
                Figure figure = figures.get(i);
                if (figure.contains(event.getX(), event.getY())) {
                    figure.setColor(randomColor());
                    redraw();
                    break;
                }
            }
        }
    }

    private void onMouseDragged(MouseEvent event) {
        if (draggedFigure != null) {
            double dx = event.getX() - dragOffsetX - draggedFigure.getX();
            double dy = event.getY() - dragOffsetY - draggedFigure.getY();
            draggedFigure.move(dx, dy);
            redraw();
        }
    }

    private void onMouseReleased(MouseEvent event) {
        draggedFigure = null;
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        for (Figure figure : figures) {
            figure.draw(gc);
        }
    }

    private Color randomColor() {
        double r = random.nextDouble();
        double g = random.nextDouble();
        double b = random.nextDouble();
        return Color.color(r, g, b);
    }
}