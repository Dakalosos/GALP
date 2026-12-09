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

public class MainWindow extends JPanel {

    private static final int CANVAS_WIDTH = 960;
    private static final int CANVAS_HEIGHT = 600;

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
    private final List<Point2D> points = new ArrayList<>();

    public MainWindow() {

        initialize();
        loadDemo();
    }

    private void initialize() {

        setLayout(null);
        setFocusable(true);

        // ovladaci prvky
        JLabel stepLabel = new JLabel("Krok d:");
        stepLabel.setBounds(10, 10, 55, 30);
        this.add(stepLabel);

        stepSpinner = new JSpinner(new SpinnerNumberModel(0.05, 0.001, 1.0, 0.01));
        stepSpinner.setEditor(new JSpinner.NumberEditor(stepSpinner, "0.000"));
        stepSpinner.setBounds(65, 10, 80, 30);
        stepSpinner.addChangeListener(e -> redraw());
        this.add(stepSpinner);

        handlesCheckBox = new JCheckBox("Zobrazit body L, R");
        handlesCheckBox.setBounds(160, 10, 160, 30);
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

        // platno 1:1 s V_RAM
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

    // leve tlacitko = pridat bod, prave tlacitko = odebrat posledni bod
    private void onCanvasClick(MouseEvent e) {

        if (SwingUtilities.isLeftMouseButton(e)) {
            Point2D p = imagePanel.toImageCoordinates(e.getX(), e.getY());
            if (vram.isInside((int) p.x, (int) p.y)) {
                points.add(p);
            }
        } else if (SwingUtilities.isRightMouseButton(e) && !points.isEmpty()) {
            points.removeLast();
        }
        redraw();
    }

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

    private void redraw() {

        double d = ((Number) stepSpinner.getValue()).doubleValue();

        vram.clear(BACKGROUND);

        if (points.size() >= 3) {
            BezierSpline spline = new BezierSpline(points);

            if (handlesCheckBox.isSelected()) {
                spline.drawHandles(vram, HANDLE_LINE_COLOR, HANDLE_COLOR);
            }
            spline.draw(vram, SPLINE_COLOR, d);

            int segments = spline.getSegments().size();
            int linesPerSegment = BezierCurve.stepCount(d);
            infoLabel.setText(String.format(
                    "Bodů: %d   |   Bézierových segmentů: %d   |   d = %.3f → %d úseček na segment (celkem %d)"
                            + "   |   LTM přidá bod, PTM odebere poslední",
                    points.size(), segments, d, linesPerSegment, segments * linesPerSegment));
        } else {
            infoLabel.setText("Klikněte levým tlačítkem do plochy a přidejte body (potřeba alespoň 3, zbývá "
                    + (3 - points.size()) + ").");
        }

        for (Point2D p : points) {
            LineDrawing.drawMarker(vram, p, 3, POINT_COLOR);
        }

        imagePanel.setImage(vram.getImage());
    }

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
