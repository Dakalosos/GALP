package cz.osu;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

// Panel, který zobrazuje obrázek z V_RAM. Obrázek se zmenší/zvětší se zachováním poměru
// stran a vycentruje; metoda toImageCoordinates převádí souřadnice myši zpět do obrázku.
public class ImagePanel extends JPanel {

    private BufferedImage image;

    public ImagePanel() {

        setOpaque(true);
        setBackground(new Color(179, 187, 203, 255));
    }

    public BufferedImage getImage() {

        return image;
    }

    // Nastaví zobrazovaný obrázek a vyvolá překreslení panelu.
    public void setImage(BufferedImage image) {

        this.image = image;
        this.repaint();
    }

    // Měřítko zobrazení: největší zvětšení, při kterém se celý obrázek vejde do panelu.
    private double getRatio() {

        double ratioX = 1.0 * this.getWidth() / image.getWidth();
        double ratioY = 1.0 * this.getHeight() / image.getHeight();

        return Math.min(ratioX, ratioY);
    }

    // Převede souřadnice v panelu (např. pozici kliknutí myši) na souřadnice v obrázku:
    // odečte posun vycentrovaného obrázku a vydělí měřítkem zobrazení.
    public Point2D toImageCoordinates(int panelX, int panelY) {

        if (image == null) return new Point2D(panelX, panelY);

        double ratio = getRatio();
        int w = (int) (image.getWidth() * ratio);
        int h = (int) (image.getHeight() * ratio);
        int offsetX = (this.getWidth() - w) / 2;
        int offsetY = (this.getHeight() - h) / 2;

        return new Point2D((panelX - offsetX) / ratio, (panelY - offsetY) / ratio);
    }

    // Vykreslí obrázek v měřítku getRatio() doprostřed panelu.
    @Override
    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        if (image != null) {

            double ratio = getRatio();

            int w = (int) (image.getWidth() * ratio);
            int h = (int) (image.getHeight() * ratio);

            g.drawImage(image, (this.getWidth() - w) / 2, (this.getHeight() - h) / 2, w, h, Color.WHITE, null);
        }
    }
}
