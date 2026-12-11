package cz.osu;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

// Splajn složený z kubických Bézierových křivek (emulace nástroje „Křivka“ v MS Word).
//
// Postup podle zadání KU2:
//  1. body P1, ..., Pn (n >= 3), kterými splajn prochází,
//  2. rozšíření posloupnosti o body P0 = P1 a Pn+1 = Pn,
//  3. pro i = 1, ..., n:  Li = Pi - (Pi+1 - Pi-1) / 6,   Ri = Pi + (Pi+1 - Pi-1) / 6,
//  4. pro i = 1, ..., n-1 kubická Bézierova křivka na čtveřici Pi, Ri, Li+1, Pi+1.
//
// Proč je spojení hladké: segment i končí v bodě Pi+1 a segment i+1 v něm začíná.
// Tečný vektor kubické Bézierovy křivky je na konci 3(P3 - P2), na začátku 3(P1 - P0).
// V bodě Pi je tedy na konci předchozího segmentu 3(Pi - Li) a na začátku dalšího
// 3(Ri - Pi); oba vektory jsou rovny (Pi+1 - Pi-1) / 2, takže splajn je spojitý včetně
// první derivace (C1).
//
// Pole jsou indexována stejně jako v zadání: p[0] .. p[n+1], left[1] .. left[n],
// right[1] .. right[n] (left[0], left[n+1], right[0], right[n+1] se nepoužívají).
public class BezierSpline {

    // minimální počet bodů P1 .. Pn podle zadání (n >= 3)
    public static final int MIN_POINTS = 3;

    private final int n;
    private final Point2D[] p;
    private final Point2D[] left;
    private final Point2D[] right;
    private final List<BezierCurve> segments;

    public BezierSpline(List<Point2D> points) {

        if (points == null) {
            throw new IllegalArgumentException("Seznam bodů splajnu nesmí být null.");
        }
        if (points.size() < MIN_POINTS) {
            throw new IllegalArgumentException("Splajn potřebuje alespoň " + MIN_POINTS
                    + " body, zadáno: " + points.size());
        }

        n = points.size();

        // krok 1: P1 .. Pn (kopie, aby změna vstupního seznamu nezměnila splajn)
        p = new Point2D[n + 2];
        for (int i = 1; i <= n; i++) {
            Point2D q = points.get(i - 1);
            if (q == null) {
                throw new IllegalArgumentException("Bod P" + i + " splajnu je null.");
            }
            p[i] = new Point2D(q.x, q.y);
        }

        // krok 2: rozšíření o P0 = P1 a Pn+1 = Pn
        p[0] = p[1];
        p[n + 1] = p[n];

        // krok 3: body Li, Ri pro i = 1 .. n
        left = new Point2D[n + 2];
        right = new Point2D[n + 2];
        for (int i = 1; i <= n; i++) {
            Point2D offset = p[i + 1].sub(p[i - 1]).mul(1.0 / 6.0);
            left[i] = p[i].sub(offset);
            right[i] = p[i].add(offset);
        }

        // krok 4: kubické Bézierovy křivky na čtveřicích Pi, Ri, Li+1, Pi+1 pro i = 1 .. n-1
        List<BezierCurve> list = new ArrayList<>(n - 1);
        for (int i = 1; i <= n - 1; i++) {
            list.add(new BezierCurve(p[i], right[i], left[i + 1], p[i + 1]));
        }
        segments = List.copyOf(list);
    }

    // Vykreslí celý splajn: každý segment se aproximuje lomenou čarou s krokem d.
    public void draw(V_RAM vram, Color color, double d) {

        BezierCurve.fullStepCount(d);   // kontrola kroku d ještě před kreslením

        for (BezierCurve segment : segments) {
            segment.draw(vram, color, d);
        }
    }

    // Vykreslí pomocné body Li, Ri a úsečky Li - Pi - Ri (řídicí „tečny“).
    public void drawHandles(V_RAM vram, Color lineColor, Color pointColor) {

        for (int i = 1; i <= n; i++) {
            LineDrawing.draw(vram, left[i], p[i], lineColor);
            LineDrawing.draw(vram, p[i], right[i], lineColor);
            LineDrawing.drawMarker(vram, left[i], 2, pointColor);
            LineDrawing.drawMarker(vram, right[i], 2, pointColor);
        }
    }

    public List<BezierCurve> getSegments() {
        return segments;
    }

    public int getPointCount() {
        return n;
    }
}
