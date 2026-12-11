package cz.osu;

import java.awt.Color;
import java.awt.image.BufferedImage;

// Videopaměť: dvourozměrné pole pixelů (ARGB), do kterého se kreslí; getImage() z něj vytvoří obrázek.
public class V_RAM {

    private final int width;
    private final int height;
    private final int[][] rawData;

    public V_RAM(int width, int height) {

        this.width = width;
        this.height = height;
        rawData = new int[height][width];
    }

    public int getWidth() {

        return width;
    }

    public int getHeight() {

        return height;
    }

    public boolean isInside(int x, int y) {

        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public int getPixel(int x, int y) {

        return rawData[y][x];
    }

    public Color getPixelColor(int x, int y) {

        return new Color(rawData[y][x]);
    }

    // pixely mimo plochu se ignorují
    public void setPixel(int x, int y, int rgb) {

        if (!isInside(x, y)) return;
        rawData[y][x] = rgb;
    }

    public void setPixel(int x, int y, int red, int green, int blue) {

        setPixel(x, y, 255 << 24 | ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF));
    }

    public void setPixel(int x, int y, Color color) {

        setPixel(x, y, color.getRGB());
    }

    // vyplní obdélník <xMin, xMax> x <yMin, yMax>, ořízne se na rozměry V_RAM
    public void fill(int xMin, int xMax, int yMin, int yMax, Color color) {

        xMin = Math.max(0, xMin);
        yMin = Math.max(0, yMin);
        xMax = Math.min(width - 1, xMax);
        yMax = Math.min(height - 1, yMax);

        int rgb = color.getRGB();
        for (int y = yMin; y <= yMax; y++) {
            for (int x = xMin; x <= xMax; x++) {
                rawData[y][x] = rgb;
            }
        }
    }

    public void clear(Color color) {

        fill(0, width - 1, 0, height - 1, color);
    }

    public V_RAM copy() {

        V_RAM export = new V_RAM(width, height);
        for (int y = 0; y < height; y++) {
            System.arraycopy(rawData[y], 0, export.rawData[y], 0, width);
        }
        return export;
    }

    public static V_RAM createFrom(BufferedImage sampleImage) {

        V_RAM export = new V_RAM(sampleImage.getWidth(), sampleImage.getHeight());

        for (int row = 0; row < export.height; row++) {
            for (int col = 0; col < export.width; col++) {
                export.rawData[row][col] = sampleImage.getRGB(col, row);
            }
        }
        return export;
    }

    public BufferedImage getImage() {

        int[] rgbArray = new int[width * height];

        for (int y = 0; y < height; y++) {
            System.arraycopy(rawData[y], 0, rgbArray, y * width, width);
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, width, height, rgbArray, 0, width);

        return image;
    }
}
