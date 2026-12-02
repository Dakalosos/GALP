package cz.osu;

import java.awt.*;
import java.util.ArrayList;

public class Shape {
    public ArrayList<Point2D> points;

    public Shape() {
        points = new ArrayList<>();
    }
    public void move(double dx, double dy) {
        for (Point2D p : points) {
            p.x += dx;
            p.y += dy;
        }
    }


    public void scale(double ratio) {

        for (Point2D p : points) {
            p.x *= ratio;
            p.y *= ratio;
        }
    }

    public void rotate(double angleInDegree) {
        double rad = Math.toRadians(angleInDegree);

        for (Point2D p : points) {
            //to polar
            double r = Math.sqrt(p.x * p.x + p.y * p.y);
            double a = Math.atan2(p.y, p.x);

            a += rad;

            //to cartesian
            p.x = r * Math.cos(a);
            p.y = r * Math.sin(a);
        }
    }

    public void draw(V_RAM vram, Color color) {

        if(points == null || points.size() <= 1) return;

        if (points.isEmpty()) return;

        Point start = points.getLast().getIntPoint();

        for (int i = 0; i < points.size(); i++) {
            Point end = points.get(i).getIntPoint();

            LineDrawing.draw(vram, start, end, color);

            start = end;
        }
    }

    public Point2D getCenter(){
        Point2D center = new Point2D(0, 0);

        for (Point2D p : points) {
            center.x += p.x;
            center.y += p.y;
        }
        center.x /= points.size();
        center.y /= points.size();
        return center;
    }
}
