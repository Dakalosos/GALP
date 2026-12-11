package cz.osu;

import java.awt.Color;
import java.awt.Point;

// Vlastní implementace rasterizace úsečky (Bresenhamův algoritmus) a pomocné kreslení značek.
public class LineDrawing {

    // pomocná třída se statickými metodami, instance se nevytvářejí
    private LineDrawing() {
    }

    // Úsečka z bodu start do bodu end Bresenhamovým algoritmem ve verzi pro všechny oktanty.
    //
    // Pracuje jen s celými čísly (bez dělení a bez desetinných čísel):
    //  - dx, dy jsou absolutní délky průmětů úsečky do os x a y,
    //  - sx, sy jsou směry kroku (+1 nebo -1), takže není nutné rozlišovat oktanty zvlášť,
    //  - err je chybový člen. Po kx krocích v ose x a ky krocích v ose y platí
    //        err = (dx - dy) + dx*ky - dy*kx,
    //    kde dx*ky - dy*kx je (až na měřítko) odchylka aktuálního pixelu od ideální přímky.
    //
    // V každém kroku se porovná 2*err s hodnotami -dy a dx:
    //  - je-li 2*err > -dy, udělá se krok v ose x (a od chyby se odečte dy),
    //  - je-li 2*err <  dx, udělá se krok v ose y (a k chybě se přičte dx),
    //  - platí-li obě podmínky, jde o diagonální krok.
    // Tím se vždy vybere sousední pixel, který leží nejblíže ideální přímce.
    // Vykreslí se oba koncové body; cyklus končí po dosažení bodu end.
    public static void draw(V_RAM vram, Point start, Point end, Color color) {

        int rgb = color.getRGB();

        int x = start.x;
        int y = start.y;

        int dx = Math.abs(end.x - start.x);
        int dy = Math.abs(end.y - start.y);
        int sx = start.x < end.x ? 1 : -1;
        int sy = start.y < end.y ? 1 : -1;

        int err = dx - dy;

        while (true) {
            vram.setPixel(x, y, rgb);

            if (x == end.x && y == end.y) break;

            int e2 = 2 * err;
            if (e2 > -dy) {     // krok v ose x
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {      // krok v ose y
                err += dx;
                y += sy;
            }
        }
    }

    // Úsečka mezi body s desetinnými souřadnicemi: koncové body se zaokrouhlí na nejbližší pixel.
    public static void draw(V_RAM vram, Point2D start, Point2D end, Color color) {

        draw(vram, start.getIntPoint(), end.getIntPoint(), color);
    }

    // Čtvercová značka bodu se stranou 2*size + 1 pixelů se středem v bodě center.
    public static void drawMarker(V_RAM vram, Point2D center, int size, Color color) {

        Point c = center.getIntPoint();
        vram.fill(c.x - size, c.x + size, c.y - size, c.y + size, color);
    }
}
