package cz.osu;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

// Kubická Bézierova křivka daná čtyřmi řídicími body P0, P1, P2, P3:
//
//     Q(t) = (1-t)^3 P0 + 3t(1-t)^2 P1 + 3t^2(1-t) P2 + t^3 P3,   t z <0, 1>
//
// Body křivky se generují efektivně METODOU DOPŘEDNÝCH DIFERENCÍ (forward differencing).
// Křivku nejprve přepíšeme do polynomiálního tvaru
//
//     Q(t) = a t^3 + b t^2 + c t + P0,   kde
//     a = -P0 + 3P1 - 3P2 + P3
//     b = 3P0 - 6P1 + 3P2
//     c = -3P0 + 3P1
//
// Pro konstantní krok h je třetí diference kubického polynomu konstantní, takže
// každý další bod Q(t + h) získáme jen třemi sčítáními (pro každou souřadnici),
// bez násobení a bez počítání mocnin uvnitř cyklu. Počáteční hodnoty v t = 0:
//
//     D1 = Q(h) - Q(0)              = a h^3 + b h^2 + c h
//     D2 = Q(2h) - 2Q(h) + Q(0)     = 6a h^3 + 2b h^2
//     D3 = (třetí diference)        = 6a h^3          (konstanta)
//
// a v každém kroku:  Q += D1;  D1 += D2;  D2 += D3.
//
// Jako krok h se používá přímo uživatelem zvolený diskretizační krok d.
public class BezierCurve {

    // horní mez počtu úseček na jeden segment (ochrana proti extrémně malému kroku d)
    public static final int MAX_STEPS = 100_000;

    // tolerance pro porovnání hodnot parametru t (potlačí zaokrouhlovací chyby,
    // např. 10 * 0.1 nebo 1 / 0.05 = 19.999999999999996)
    private static final double T_EPS = 1e-9;

    private final Point2D p0;
    private final Point2D p1;
    private final Point2D p2;
    private final Point2D p3;

    public BezierCurve(Point2D p0, Point2D p1, Point2D p2, Point2D p3) {

        if (p0 == null || p1 == null || p2 == null || p3 == null) {
            throw new IllegalArgumentException("Řídicí body Bézierovy křivky nesmí být null.");
        }

        // kopie, aby pozdější změna vstupních bodů nezměnila křivku
        this.p0 = new Point2D(p0.x, p0.y);
        this.p1 = new Point2D(p1.x, p1.y);
        this.p2 = new Point2D(p2.x, p2.y);
        this.p3 = new Point2D(p3.x, p3.y);
    }

    // Počet m celých kroků délky d, které se vejdou do intervalu <0, 1>: m = floor(1/d).
    // Body se generují pro t = 0, d, 2d, ..., m*d. Zároveň kontroluje platnost kroku d.
    public static int fullStepCount(double d) {

        if (Double.isNaN(d) || d <= 0 || d > 1) {
            throw new IllegalArgumentException("Diskretizační krok d musí ležet v intervalu (0, 1>, zadáno: " + d);
        }

        double m = Math.floor(1.0 / d + T_EPS);
        if (m + 1 > MAX_STEPS) {
            throw new IllegalArgumentException("Diskretizační krok d = " + d + " je příliš malý (víc než "
                    + MAX_STEPS + " úseček na segment).");
        }
        return Math.max(1, (int) m);
    }

    // Zbytek parametru 1 - m*d, který po m celých krocích zbývá do t = 1.
    // Pokud d dělí 1 beze zbytku (např. d = 0.1), vrací 0.
    public static double remainder(double d) {

        double r = 1.0 - fullStepCount(d) * d;
        return r > T_EPS ? r : 0.0;
    }

    // Počet úseček lomené čáry na jeden segment: m celých kroků délky d
    // a případně jedna kratší poslední úsečka do t = 1 (např. d = 0.3 -> t = 0; 0.3; 0.6; 0.9; 1).
    public static int lineCount(double d) {

        return fullStepCount(d) + (remainder(d) > 0 ? 1 : 0);
    }

    // Vygeneruje body křivky pro t = 0, d, 2d, ..., m*d metodou dopředných diferencí s krokem h = d.
    // Křivka musí končit přesně v P3 (tam začíná navazující segment splajnu), proto:
    //  - když d dělí 1 beze zbytku, poslední bod (t = m*d = 1) se nastaví přesně na P3,
    //  - jinak se za bod t = m*d přidá ještě koncový bod P3 (t = 1), poslední úsečka je kratší.
    // První bod je vždy přesně P0, poslední vždy přesně P3.
    public List<Point2D> generatePoints(double d) {

        int m = fullStepCount(d);
        boolean hasRemainder = remainder(d) > 0;

        double h = d;
        double h2 = h * h;
        double h3 = h2 * h;

        // koeficienty polynomiálního tvaru
        double ax = -p0.x + 3 * p1.x - 3 * p2.x + p3.x;
        double ay = -p0.y + 3 * p1.y - 3 * p2.y + p3.y;
        double bx = 3 * p0.x - 6 * p1.x + 3 * p2.x;
        double by = 3 * p0.y - 6 * p1.y + 3 * p2.y;
        double cx = 3 * (p1.x - p0.x);
        double cy = 3 * (p1.y - p0.y);

        // počáteční hodnoty dopředných diferencí v t = 0
        double d1x = ax * h3 + bx * h2 + cx * h;
        double d1y = ay * h3 + by * h2 + cy * h;
        double d2x = 6 * ax * h3 + 2 * bx * h2;
        double d2y = 6 * ay * h3 + 2 * by * h2;
        double d3x = 6 * ax * h3;
        double d3y = 6 * ay * h3;

        double x = p0.x;
        double y = p0.y;

        List<Point2D> points = new ArrayList<>(m + 2);
        points.add(new Point2D(x, y));

        // vnitřní body t = d, 2d, ...; bod t = 1 se v cyklu nepočítá, doplní se přesně jako P3
        int lastComputed = hasRemainder ? m : m - 1;

        // v cyklu už jen sčítání
        for (int i = 1; i <= lastComputed; i++) {
            x += d1x;
            y += d1y;
            d1x += d2x;
            d1y += d2y;
            d2x += d3x;
            d2y += d3y;
            points.add(new Point2D(x, y));
        }

        // koncový bod t = 1 přesně v P3: žádná kumulace zaokrouhlovacích chyb
        // a navazující segment splajnu začíná ve stejném pixelu
        points.add(new Point2D(p3.x, p3.y));

        return points;
    }

    // Aproximace křivky lineárně lomenou čarou: sousední body spojí vlastní implementace
    // úsečky (Bresenhamův algoritmus v LineDrawing).
    public void draw(V_RAM vram, Color color, double d) {

        List<Point2D> points = generatePoints(d);

        for (int i = 0; i < points.size() - 1; i++) {
            LineDrawing.draw(vram, points.get(i), points.get(i + 1), color);
        }
    }

    public Point2D getP0() {
        return new Point2D(p0.x, p0.y);
    }

    public Point2D getP1() {
        return new Point2D(p1.x, p1.y);
    }

    public Point2D getP2() {
        return new Point2D(p2.x, p2.y);
    }

    public Point2D getP3() {
        return new Point2D(p3.x, p3.y);
    }
}
