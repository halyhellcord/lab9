package org.example.geometry2d;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Triangle extends Figure {
    private double base;
    private double height;

    public Triangle(double x, double y, double base, double height, Color color) {
        super(x, y, color);
        this.base = base;
        this.height = height;
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setFill(color);
        gc.fillPolygon(
            new double[]{x, x - base / 2, x + base / 2},
            new double[]{y, y + height, y + height},
            3
        );
    }

    @Override
    public boolean contains(double px, double py) {
        double x1 = x;
        double y1 = y;
        double x2 = x - base / 2;
        double y2 = y + height;
        double x3 = x + base / 2;
        double y3 = y + height;

        double d1 = (px - x2) * (y1 - y2) - (x1 - x2) * (py - y2);
        double d2 = (px - x3) * (y2 - y3) - (x2 - x3) * (py - y3);
        double d3 = (px - x1) * (y3 - y1) - (x3 - x1) * (py - y1);

        return (d1 >= 0 && d2 >= 0 && d3 >= 0) || (d1 <= 0 && d2 <= 0 && d3 <= 0);
    }

    @Override
    public void move(double dx, double dy) {
        x += dx;
        y += dy;
    }

    public double getBase() {
        return base;
    }

    public double getHeight() {
        return height;
    }
}