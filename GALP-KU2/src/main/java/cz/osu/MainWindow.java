package cz.osu;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Hlavní okno aplikace: ovládací prvky, kreslicí plocha a stavový řádek.
//
// Ovládání:
//  - levé tlačítko myši přidá bod Pi (na konec posloupnosti),
//  - pravé tlačítko myši odebere poslední přidaný bod,
//  - spinner „Krok d“ nastaví diskretizační krok d v parametru t,
//  - zaškrtávací pole zobrazí pomocné body Li, Ri,
//  - tlačítka načtou ukázkové body, vymažou body, nebo uloží obrázek do PNG.
// Po každé změně se celý obraz překreslí do V_RAM a zobrazí v ImagePanel.
public class MainWindow extends JPanel {

    // rozměry kreslicí plochy (V_RAM) v pixelech
    private static final int CANVAS_WIDTH = 960;
    private static final int CANVAS_HEIGHT = 600;

    // výchozí, minimální a maximální hodnota kroku d a krok šipek spinneru
    private static final double STEP_DEFAULT = 0.05;
    private static final double STEP_MIN = 0.001;
    private static final double STEP_MAX = 1.0;
    private static final double STEP_SPINNER_INCREMENT = 0.001;

    // barvy kreslení
    private static final Color BACKGROUND = Color.WHITE;
    private static final Color SPLINE_COLOR = new Color(30, 80, 170);
    private static final Color POINT_COLOR = new Color(200, 40, 40);
    private static final Color HANDLE_LINE_COLOR = new Color(170, 170, 170);
    private static final Color HANDLE_COLOR = new Color(40, 150, 60);

    private ImagePanel imagePanel;
    private JLabel infoLabel;
    private JSpinner stepSpinner;
    private JCheckBox handlesCheckBox;

    private final V_RAM vram = new V_RAM(CANVAS_WIDTH, CANVAS_HEIGHT);

    // body P1 .. Pn zadané uživatelem (v souřadnicích obrázku)
    private final List<Point2D> points = new ArrayList<>();

    public MainWindow() {

        initialize();
        loadDemo();
    }

    // Vytvoří ovládací prvky, kreslicí plochu a okno aplikace.
    private void initialize() {

        setLayout(null);
        setFocusable(true);

        JLabel stepLabel = new JLabel("Krok d:");
        stepLabel.setBounds(10, 10, 55, 30);
        this.add(stepLabel);

        stepSpinner = new JSpinner(new SpinnerNumberModel(STEP_DEFAULT, STEP_MIN, STEP_MAX, STEP_SPINNER_INCREMENT));
        JSpinner.NumberEditor stepEditor = new JSpinner.NumberEditor(stepSpinner, "0.000");
        // zarovnání na střed: u výchozího zarovnání doprava se poslední číslice dotýká šipek
        stepEditor.getTextField().setHorizontalAlignment(JTextField.CENTER);
        stepSpinner.setEditor(stepEditor);
        stepSpinner.setBounds(65, 10, 95, 30);
        stepSpinner.addChangeListener(e -> redraw());
        this.add(stepSpinner);

        handlesCheckBox = new JCheckBox("Zobrazit body L, R");
        handlesCheckBox.setBounds(170, 10, 155, 30);
        handlesCheckBox.addActionListener(e -> redraw());
        this.add(handlesCheckBox);

        JButton demoButton = new JButton("Ukázka");
        demoButton.setBounds(330, 10, 110, 30);
        demoButton.addActionListener(e -> loadDemo());
        this.add(demoButton);

        JButton clearButton = new JButton("Vymazat");
        clearButton.setBounds(450, 10, 110, 30);
        clearButton.addActionListener(e -> {
            points.clear();
            redraw();
        });
        this.add(clearButton);

        JButton saveButton = new JButton("Uložit PNG");
        saveButton.setBounds(570, 10, 120, 30);
        saveButton.addActionListener(e -> saveImageAsPNG());
        this.add(saveButton);

        imagePanel = new ImagePanel();
        imagePanel.setBounds(10, 50, CANVAS_WIDTH, CANVAS_HEIGHT);
        imagePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                onCanvasClick(e);
            }
        });
        this.add(imagePanel);

        infoLabel = new JLabel();
        infoLabel.setBounds(10, 55 + CANVAS_HEIGHT, CANVAS_WIDTH, 25);
        this.add(infoLabel);

        JFrame frame = new JFrame("KU2 – Splajn z kubických Bézierových křivek");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(this);
        frame.getContentPane().setPreferredSize(new Dimension(CANVAS_WIDTH + 20, CANVAS_HEIGHT + 90));
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Levé tlačítko přidá bod (jen uvnitř plochy a ne ve stejném pixelu jako předchozí bod,
    // aby nevznikl segment nulové délky), pravé tlačítko odebere poslední bod.
    private void onCanvasClick(MouseEvent e) {

        if (SwingUtilities.isLeftMouseButton(e)) {
            Point2D p = imagePanel.toImageCoordinates(e.getX(), e.getY());
            Point pixel = p.getIntPoint();
            boolean duplicate = !points.isEmpty()
                    && points.get(points.size() - 1).getIntPoint().equals(pixel);
            if (vram.isInside(pixel.x, pixel.y) && !duplicate) {
                points.add(p);
            }
        } else if (SwingUtilities.isRightMouseButton(e) && !points.isEmpty()) {
            points.remove(points.size() - 1);
        }
        redraw();
    }

    // Načte ukázkovou posloupnost sedmi bodů.
    private void loadDemo() {

        points.clear();
        points.add(new Point2D(80, 450));
        points.add(new Point2D(200, 160));
        points.add(new Point2D(360, 420));
        points.add(new Point2D(470, 120));
        points.add(new Point2D(620, 480));
        points.add(new Point2D(760, 200));
        points.add(new Point2D(880, 380));
        redraw();
    }

    // Překreslí celý obraz: pozadí, případně body Li, Ri, splajn, body Pi a stavový řádek.
    private void redraw() {

        double d = ((Number) stepSpinner.getValue()).doubleValue();

        vram.clear(BACKGROUND);

        if (points.size() >= BezierSpline.MIN_POINTS) {
            BezierSpline spline = new BezierSpline(points);

            if (handlesCheckBox.isSelected()) {
                spline.drawHandles(vram, HANDLE_LINE_COLOR, HANDLE_COLOR);
            }
            spline.draw(vram, SPLINE_COLOR, d);

            // m úseček s krokem d, případně + 1 kratší poslední úsečka do t = 1
            int segments = spline.getSegments().size();
            int linesPerSegment = BezierCurve.lineCount(d);
            double rest = BezierCurve.remainder(d);
            String split = rest > 0
                    ? String.format(" (%d × d + zbytek %.3f)", BezierCurve.fullStepCount(d), rest)
                    : "";
            infoLabel.setText(String.format(
                    "Bodů: %d  |  Segmentů: %d  |  d = %.3f → %d %s na segment%s, celkem %d"
                            + "  |  LTM přidá bod, PTM odebere poslední",
                    points.size(), segments, d, linesPerSegment, linesWord(linesPerSegment), split,
                    segments * linesPerSegment));
        } else {
            infoLabel.setText("Klikněte levým tlačítkem do plochy a přidejte body (potřeba alespoň "
                    + BezierSpline.MIN_POINTS + ", zbývá " + (BezierSpline.MIN_POINTS - points.size()) + ").");
        }

        for (Point2D p : points) {
            LineDrawing.drawMarker(vram, p, 3, POINT_COLOR);
        }

        imagePanel.setImage(vram.getImage());
    }

    // Správný tvar slova „úsečka“ po číslovce (1 úsečka, 2–4 úsečky, 5 a více úseček).
    private static String linesWord(int count) {

        if (count == 1) return "úsečka";
        if (count >= 2 && count <= 4) return "úsečky";
        return "úseček";
    }

    // Uloží aktuální obraz do souboru PNG zvoleného v dialogu.
    private void saveImageAsPNG() {

        String userDir = System.getProperty("user.home");
        JFileChooser fc = new JFileChooser(userDir + "/Desktop");
        fc.setDialogTitle("Uložit jako PNG");

        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {

            File file = fc.getSelectedFile();
            String fname = file.getAbsolutePath();
            if (!fname.endsWith(".png")) file = new File(fname + ".png");

            try {
                ImageIO.write(imagePanel.getImage(), "png", file);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Obrázek se nepodařilo uložit: " + ex.getMessage(),
                        "Chyba", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
