package cz.osu;

import java.awt.*;

public class LineDrawing {

    public static void drawLine(Point start, Point end, Color color, V_RAM vram){
        //start X < end X
        //start Y < end Y
        //dY < dX (d -> o kolik vztoupa)
        /*
        int dx = end.x - start.x;
        int dy = end.y - start.y;

        int p = 2 * dy - dx;

        int y = start.y;
        int rgb = color.getRGB();

        for (int x = start.x; x <= end.x; x++) {
            vram.setPixel(x, y, rgb);

            if (p > 0) {
                y++;
                p += 2 * (dy - dx);
            } else {
                p += 2 * dy;
            }
        }*/
        int dX = end.x - start.x;
        int dY = end.y - start.y;

        double a = 1.0 * dY / dX;
        double y = start.y;

        for (int i= 0; i <= dX; i++){
            y += a;

            vram.setPixel(start.x + i, (int)Math.round(y), color.getRGB());
        }
        //metoda drawline, ifovy strom a pak par privatnich metodecek, ktere delaji konktretni vec
        //napsat kod, ktery vykresli line do vsech stran
        //test = vykresli vsechny hodiny jako body + clovek zada body opacne v libovolnem poradi
    }



}
