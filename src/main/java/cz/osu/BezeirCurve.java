package cz.osu;

import java.awt.*;

public class BezeirCurve {

    public Point2D p0;
    public Point2D p1;
    public Point2D p2;
    public Point2D p3;

    public BezeirCurve(Point2D p0, Point2D p1, Point2D p2, Point2D p3) {
        this.p0 = p0;
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
    }

    public Point getPoint (double t) {
        /*
        double u = 1.0 - t;

        double b0 = u * u * u;          // (1-t)^3
        double b1 = 3.0 * u * u * t;    // 3(1-t)^2 t
        double b2 = 3.0 * u * t * t;    // 3(1-t) t^2
        double b3 = t * t * t;          // t^3

        double x = b0 * p0.x + b1 * p1.x + b2 * p2.x + b3 * p3.x;
        double y = b0 * p0.y + b1 * p1.y + b2 * p2.y + b3 * p3.y;

        return new Point((int) Math.round(x), (int) Math.round(y));
         */

        double mt = 1 - t;
        double mtt = mt * mt;
        double mttt = mtt * mt;

        double tt = t * t;
        double ttt = tt * t;

        double x = mttt * p0.x +
                3 * mtt * t * p1.x +
                3 * mt * tt * p2.x +
                ttt * p3.x;

        double y = mttt * p0.y +
                3 * mtt * t * p1.y +
                3 * mt * tt * p2.y +
                ttt * p3.y;

        return new Point((int) Math.round(x), (int) Math.round(y));
    }
}
