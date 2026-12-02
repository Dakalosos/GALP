package cz.osu;

import java.awt.*;

public class Filters {

    public static void grayscale(V_RAM vram){
        for (int y = 0; y < vram.getHeight(); y++){
            for (int x = 0; x < vram.getWidth(); x++){

               Color color = vram.getPixelColor(x, y);

               int l = (int)Math.round((color.getRed() + color.getGreen() + color.getBlue()) / 3.0);
               l = Math.min(255, Math.max(0, l));

               vram.setPixel(x,y,l, l, l);
            }
        }
    }
/*
    public static void saturation(V_RAM vram){
        float factor = 1.5f;
        for (int y = 0; y < vram.getHeight(); y++){
            for (int x = 0; x < vram.getWidth(); x++){
                //prevod do HSL/HSV
                //uprava saturace
                //prevod zpet do RGB -> VRAM

                Color color = vram.getPixelColor(x, y);

                float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);

                hsb[1] = Math.min(1.0f, Math.max(0.0f, hsb[1] * factor));

                int rgb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
                Color newColor = new Color(rgb);

                vram.setPixel(x, y, newColor.getRed(), newColor.getGreen(), newColor.getBlue());
            }
        }
    }
    */

    public static void saturation(V_RAM vram, float multiplier){
        for (int y = 0; y < vram.getHeight(); y++){
            for (int x = 0; x < vram.getWidth(); x++){
                //prevod do HSL/HSV
                //uprava saturace
                //prevod zpet do RGB -> VRAM
                Color color = vram.getPixelColor(x, y);

                float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);

                hsb[1] *= multiplier;
                hsb[1] = Math.max(0, Math.min(1, hsb[1]));

                //hsb[0] = Math.ceilMod(((int)(hsb[0] + 30, 360));

                int argb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);

                vram.setPixel(x,y, argb);
            }
        }
    }

    public static void blur(V_RAM vram){
        //3x3 obsahuje same jednicky
        float[][] kernel = new float[3][3];
        kernel[0][0] = 1;
        kernel[1][0] = 1;
        kernel[2][0] = 1;

        kernel[0][1] = 1;
        kernel[1][1] = 1;
        kernel[2][1] = 1;

        kernel[0][2] = 1;
        kernel[1][2] = 1;
        kernel[2][2] = 1;

        for (int y = 0; y < vram.getHeight() - 1; y++){
            for (int x = 0; x < vram.getWidth() - 1; x++){
                int r = 0;
                int g = 0;
                int b = 0;

                //kernel
                for (int yK = 0; yK < 3; yK++) {
                    for (int xK = 0; xK < 3; xK++) {
                        Color color = vram.getPixelColor(x + xK - 1, y + yK - 1);

                        r += color.getRed() * kernel[yK][xK];
                        g += color.getGreen() * kernel[yK][xK];
                        b += color.getBlue() * kernel[yK][xK];
                    }
                }

                r /= 9;
                g /= 9;
                b /= 9;

                vram.setPixel(x,y,r,g,b);
            }
        }

    }

    //metoda jak detekovat hrany
    public static void edgeDetect(V_RAM vram){
        V_RAM temp = vram.copy();
        float[][] kernel = new float[3][3];
        kernel[0][0] = 1;
        kernel[1][0] = 1;
        kernel[2][0] = 1;

        kernel[0][1] = 0;
        kernel[1][1] = 0;
        kernel[2][1] = 1;

        kernel[0][2] = -1;
        kernel[1][2] = -1;
        kernel[2][2] = -1;

        for (int y = 0; y < vram.getHeight() - 1; y++){
            for (int x = 0; x < vram.getWidth() - 1; x++){
                int r = 0;
                int g = 0;
                int b = 0;

                //kernel
                for (int yK = 0; yK < 3; yK++) {
                    for (int xK = 0; xK < 3; xK++) {
                        Color color = temp.getPixelColor(x + xK - 1, y + yK - 1);

                        r += color.getRed() * kernel[yK][xK];
                        g += color.getGreen() * kernel[yK][xK];
                        b += color.getBlue() * kernel[yK][xK];
                    }
                }

                r = Math.clamp(Math.abs(r), 0, 255);
                g = Math.clamp(Math.abs(g), 0, 255);
                b = Math.clamp(Math.abs(b), 0, 255);

                vram.setPixel(x,y,r,g,b);
                //HW- vram, ktera vstupuje do hodnoty je pouze pro cteni, vysledky se ukladaji do jine vramy, nesmi nbyt public static V_RAM atd...
            }
        }
    }

    //metoda, ktera udela scale down            ratio - 100, v procentech
    public static V_RAM resize(V_RAM vram, float ratio){
        /*
        if (ratio <= 0) {
            throw new IllegalArgumentException("Ratio musí být větší než 0.");
        }

        float scale = ratio / 100.0f;

        int oldWidth = vram.getWidth();
        int oldHeight = vram.getHeight();

        int newWidth = Math.max(1, Math.round(oldWidth * scale));
        int newHeight = Math.max(1, Math.round(oldHeight * scale));

        V_RAM result = new V_RAM(newWidth, newHeight);

        for (int y = 0; y < newHeight; y++) {
            for (int x = 0; x < newWidth; x++) {
                int srcX = Math.min((int) (x / scale), oldWidth - 1);
                int srcY = Math.min((int) (y / scale), oldHeight - 1);

                int pixel = vram.getPixel(srcX, srcY);
                result.setPixel(x, y, pixel);
            }
        }

        return result;

         */
        V_RAM export = new V_RAM((int)(vram.getWidth() * ratio / 100), (int)(vram.getHeight() * ratio / 100));

        for (int y = 0; y < export.getHeight(); y++){
            for (int x = 0; x < export.getWidth(); x++) {
                    double nX = 1.0 * x / export.getWidth();
                    double nY = 1.0 * y / export.getHeight();

                    int sX = (int)(nX * vram.getWidth());
                    int sY = (int)(nY * vram.getHeight());

                    export.setPixel(x,y, vram.getPixel(sX, sY));
                }
            }
        return export;

    }

}
