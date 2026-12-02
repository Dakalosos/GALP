package cz.osu;

import java.awt.*;
import java.util.ArrayList;

public class Shape {
    public ArrayList<Point2D> points;

    public void draw(V_RAM vram, Color color) {
        for (int i = 1; i < points.size(); i++) {
            Point2D from = points.get(i - 1);
            Point2D to = points.get(i);

            //TODO
        }
    }
}
