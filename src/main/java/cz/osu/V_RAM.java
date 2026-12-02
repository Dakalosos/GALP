package cz.osu;

import java.awt.*;
import java.awt.image.BufferedImage;

public class V_RAM {

    private int width;
    private int height;
    private int[][] rawData;

    public V_RAM(int width, int height){

        this.width = width;
        this.height = height;
        rawData = new int[height][width];
    }

    public int getWidth(){

        return width;
    }

    public int getHeight(){

        return height;
    }

    public int getPixel(int x, int y){

        return rawData[y][x];
    }

    public void fill(int xMin, int xMax, int yMin, int yMax, int red, int green, int blue) {
        xMin = Math.max(0, xMin);
        yMin = Math.max(0, yMin);
        xMax = Math.min(this.width - 1, xMax);
        yMax = Math.min(this.height - 1, yMax);

        for (int y = yMin; y <= yMax; y++) {
            for (int x = xMin; x <= xMax; x++) {
                setPixel(x, y, red, green, blue);
            }
        }
    }

    public Color getPixelColor(int x, int y) {
        return new Color(rawData[y][x]);
    }

    public void setPixel(int x, int y, int argb){
        rawData[y][x] = argb;
    }

    public void setPixel(int x, int y, int red, int green, int blue){
        if (x < 0) return;
        if (x >= width) return;
        if (y < 0) return;
        if (y >= height) return;

        rawData[y][x] = 255 << 24 | ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF);
    }

    public V_RAM copy(){
        V_RAM export = new V_RAM(width, height);

        for (int y = 0; y < height; y++){
            for (int x = 0; x <width; x++){
                return null;
            }
        } return null;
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

    public BufferedImage getImage(){

        int[] rgbArray = new int[width * height];
        int counter = 0;
        int value;

        for(int y = 0; y < height; y++){
            for(int x = 0; x < width; x++){

                rgbArray[counter++] = rawData[y][x];
            }
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, width, height, rgbArray, 0, width);

        return image;
    }


}
