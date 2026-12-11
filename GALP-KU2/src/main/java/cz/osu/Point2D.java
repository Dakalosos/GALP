package cz.osu;

import java.awt.Point;

// Bod (nebo vektor) v rovině s desetinnými souřadnicemi
public class Point2D {

    public double x;
    public double y;

    public Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // this + other
    public Point2D add(Point2D other) {
        return new Point2D(x + other.x, y + other.y);
    }

    // this - other
    public Point2D sub(Point2D other) {
        return new Point2D(x - other.x, y - other.y);
    }

    // this * k
    public Point2D mul(double k) {
        return new Point2D(x * k, y * k);
    }

    // zaokrouhlení na nejbližší pixel
    public Point getIntPoint() {
        return new Point((int) Math.round(x), (int) Math.round(y));
    }

    @Override
    public String toString() {
        return String.format("[%.2f; %.2f]", x, y);
    }
}
