package ec.edu.udla.bellmanford;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto de entrada de la aplicación de escritorio. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configurarApariencia();
            JFrame ventana = new JFrame("Algoritmo Bellman-Ford");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setContentPane(new BellmanFordForm().getPanelPrincipal());
            ventana.setSize(1180, 820);
            ventana.setMinimumSize(new java.awt.Dimension(900, 650));
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }

    private static void configurarApariencia() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException exception) {
            System.err.println("No se pudo aplicar la apariencia del sistema: " + exception.getMessage());
        }
    }
}
