package cz.osu;
import javax.swing.SwingUtilities;

// KU2 – Splajn na základě kubické Bézierovy křivky.
// Vstupní bod programu: okno se vytvoří ve vlákně pro obsluhu událostí Swingu (EDT).
public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(MainWindow::new);
    }
}
