package cz.osu;

import java.awt.Color;
import java.awt.Point;

public class LineDrawing {

    private LineDrawing() {
    }

    // Bresenhamuv algoritmus usecky pro vsechny smery (celociselna aritmetika).
    // Pixely mimo V_RAM se preskoci.
    public static void draw(V_RAM vram, Point start, Point end, Color color) {

        int rgb = color.getRGB();

        int x = start.x;
        int y = start.y;

        int dx = Math.abs(end.x - start.x);
        int dy = Math.abs(end.y - start.y);
        int sx = start.x < end.x ? 1 : -1;   // smer kroku v x
        int sy = start.y < end.y ? 1 : -1;   // smer kroku v y

        int err = dx - dy;

        while (true) {
            vram.setPixel(x, y, rgb);

            if (x == end.x && y == end.y) break;

            int e2 = 2 * err;
            if (e2 > -dy) {   // krok v x
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {    // krok v y
                err += dx;
                y += sy;
            }
        }
    }

    public static void draw(V_RAM vram, Point2D start, Point2D end, Color color) {

        draw(vram, start.getIntPoint(), end.getIntPoint(), color);
    }

    // ctvercova znacka bodu o "polomeru" size
    public static void drawMarker(V_RAM vram, Point2D center, int size, Color color) {

        Point c = center.getIntPoint();
        vram.fill(c.x - size, c.x + size, c.y - size, c.y + size, color);
    }
}
