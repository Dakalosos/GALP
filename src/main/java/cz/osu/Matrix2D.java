package cz.osu;

public class Matrix2D {
    public double m00;
    public double m01;
    public double m02;

    public double m10;
    public double m11;
    public double m12;

    public double m20;
    public double m21;
    public double m22;

    public Point2D multiply(Point2D p) {
        double x = this.m00 * p.X + this.m01 * p.Y + this.m02 * 1.0;
        double y = this.m10 * p.X + this.m11 * p.Y + this.m12 * 1.0;

        // Pokud má Point2D konstruktor Point2D(double x, double y):
        return new Point2D(x, y);
    }

    public Matrix2D multiply(Matrix2D a) {
        Matrix2D export = new Matrix2D();

        export.m00 = this.m00 * a.m00 + this.m01 * a.m10 + this.m02 * a.m20;
        export.m01 = this.m00 * a.m01 + this.m01 * a.m11 + this.m02 * a.m21;
        export.m02 = this.m00 * a.m02 + this.m01 * a.m12 + this.m02 * a.m22;

        export.m10 = this.m10 * a.m00 + this.m11 * a.m10 + this.m12 * a.m20;
        export.m11 = this.m10 * a.m01 + this.m11 * a.m11 + this.m12 * a.m21;
        export.m12 = this.m10 * a.m02 + this.m11 * a.m12 + this.m12 * a.m22;

        export.m20 = this.m20 * a.m00 + this.m21 * a.m10 + this.m22 * a.m20;
        export.m21 = this.m20 * a.m01 + this.m21 * a.m11 + this.m22 * a.m21;
        export.m22 = this.m20 * a.m02 + this.m21 * a.m12 + this.m22 * a.m22;

        return export;
    }
    public static Matrix2D createIdentity() {
        Matrix2D export = new Matrix2D();
        export.m00 = 1;
        export.m11 = 1;
        export.m22 = 1;

        return export;

    }
    public static Matrix2D creteRotation(double angleInDegree){
        double rad = Math.toRadians(angleInDegree);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);

        Matrix2D export = Matrix2D.createIdentity();
        export.m00 = Math.cos(rad);
        export.m01 = Math.sin(rad);
        export.m10 = -export.m01;
        export.m11 = -export.m00;

        return export;

    }
    public static Matrix2D creteScale(double ratio){
    Matrix2D export = Matrix2D.createIdentity();
    export.m00 = ratio;
    export.m01 = ratio;

    return export;

    }
}


