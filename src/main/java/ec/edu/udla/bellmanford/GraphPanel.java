package ec.edu.udla.bellmanford;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.QuadCurve2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Dibuja el grafo dirigido y resalta la ruta seleccionada o las aristas negativas. */
public final class GraphPanel extends JPanel {
    private static final Color COLOR_FONDO = new Color(248, 250, 252);
    private static final Color COLOR_ARISTA = new Color(100, 116, 139);
    private static final Color COLOR_NEGATIVA = new Color(220, 38, 38);
    private static final Color COLOR_RUTA = new Color(37, 99, 235);
    private static final Color COLOR_NODO = new Color(219, 234, 254);
    private static final Color COLOR_CICLO = new Color(190, 24, 93);

    private Grafo grafo;
    private BellmanFord.Resultado resultado;
    private int destinoSeleccionado = -1;

    public GraphPanel() {
        setBackground(COLOR_FONDO);
        setOpaque(true);
        setToolTipText("Grafo dirigido; rojo: peso negativo, azul: ruta mínima seleccionada.");
    }

    public void mostrar(Grafo grafo, BellmanFord.Resultado resultado, int destinoSeleccionado) {
        this.grafo = grafo;
        this.resultado = resultado;
        this.destinoSeleccionado = destinoSeleccionado;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (grafo == null) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int count = grafo.getCantidadVertices();
            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;
            int radius = Math.max(25, Math.min(getWidth(), getHeight()) / 2 - 46);
            int[] xs = new int[count];
            int[] ys = new int[count];
            for (int i = 0; i < count; i++) {
                double angle = -Math.PI / 2 + 2 * Math.PI * i / count;
                xs[i] = centerX + (int) (radius * Math.cos(angle));
                ys[i] = centerY + (int) (radius * Math.sin(angle));
            }

            Set<Long> ruta = obtenerAristasRuta();
            Set<Arista> activadoras = resultado == null
                    ? Set.of() : new HashSet<>(resultado.getAristasActivadoras());
            for (Arista arista : grafo.getAristas()) {
                boolean enRuta = ruta.contains(clave(arista.getOrigen(), arista.getDestino()));
                dibujarArista(g, arista, xs, ys, enRuta, activadoras.contains(arista));
            }
            for (int i = 0; i < count; i++) {
                dibujarNodo(g, i, xs[i], ys[i]);
            }
        } finally {
            g.dispose();
        }
    }

    private Set<Long> obtenerAristasRuta() {
        if (resultado == null || destinoSeleccionado < 0
                || destinoSeleccionado >= grafo.getCantidadVertices()
                || resultado.estaAfectadoPorCicloNegativo(destinoSeleccionado)
                || resultado.getDistancia(destinoSeleccionado) == Integer.MAX_VALUE) {
            return Set.of();
        }
        int[] padres = resultado.getPadres();
        ArrayList<Integer> vertices = new ArrayList<>();
        boolean[] vistos = new boolean[padres.length];
        int actual = destinoSeleccionado;
        while (actual != -1 && !vistos[actual]) {
            vistos[actual] = true;
            vertices.add(actual);
            if (actual == resultado.getOrigen()) {
                break;
            }
            actual = padres[actual];
        }
        if (vertices.get(vertices.size() - 1) != resultado.getOrigen()) {
            return Set.of();
        }
        Collections.reverse(vertices);
        Set<Long> aristasRuta = new HashSet<>();
        for (int i = 1; i < vertices.size(); i++) {
            aristasRuta.add(clave(vertices.get(i - 1), vertices.get(i)));
        }
        return aristasRuta;
    }

    private void dibujarArista(Graphics2D g, Arista arista, int[] xs, int[] ys, boolean enRuta,
                               boolean activadora) {
        int origen = arista.getOrigen();
        int destino = arista.getDestino();
        Color color = activadora ? COLOR_CICLO : enRuta ? COLOR_RUTA
                : arista.getPeso() < 0 ? COLOR_NEGATIVA : COLOR_ARISTA;
        Color colorPeso = arista.getPeso() < 0 ? COLOR_NEGATIVA : color;
        g.setColor(color);
        g.setStroke(new BasicStroke(enRuta || activadora ? 3f : 1.5f));
        if (origen == destino) {
            int x = xs[origen] - 15;
            int y = ys[origen] - 36;
            g.drawArc(x, y, 30, 30, 0, 300);
            dibujarFlecha(g, x + 7, y + 3, x + 12, y + 1);
            dibujarPeso(g, Integer.toString(arista.getPeso()), x + 15, y - 3, colorPeso);
            return;
        }

        double dx = xs[destino] - xs[origen];
        double dy = ys[destino] - ys[origen];
        double length = Math.max(1, Math.hypot(dx, dy));
        double nx = -dy / length;
        double ny = dx / length;
        int offset = contieneReversa(arista) ? (origen < destino ? 14 : -14) : 0;
        double startX = xs[origen] + dx / length * 18;
        double startY = ys[origen] + dy / length * 18;
        double endX = xs[destino] - dx / length * 21;
        double endY = ys[destino] - dy / length * 21;
        double controlX = (startX + endX) / 2 + nx * offset;
        double controlY = (startY + endY) / 2 + ny * offset;
        QuadCurve2D curve = new QuadCurve2D.Double(startX, startY, controlX, controlY, endX, endY);
        g.draw(curve);
        double arrowX = curve.getX2() * 0.8 + curve.getCtrlX() * 0.2;
        double arrowY = curve.getY2() * 0.8 + curve.getCtrlY() * 0.2;
        dibujarFlecha(g, (int) arrowX, (int) arrowY, (int) endX, (int) endY);
        int labelX = (int) ((startX + endX) / 2 + nx * (offset + 10));
        int labelY = (int) ((startY + endY) / 2 + ny * (offset + 10));
        dibujarPeso(g, Integer.toString(arista.getPeso()), labelX, labelY, colorPeso);
    }

    private boolean contieneReversa(Arista buscada) {
        for (Arista arista : grafo.getAristas()) {
            if (arista.getOrigen() == buscada.getDestino() && arista.getDestino() == buscada.getOrigen()) {
                return true;
            }
        }
        return false;
    }

    private void dibujarFlecha(Graphics2D g, int x1, int y1, int x2, int y2) {
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int size = 8;
        int xA = x2 - (int) (size * Math.cos(angle - Math.PI / 6));
        int yA = y2 - (int) (size * Math.sin(angle - Math.PI / 6));
        int xB = x2 - (int) (size * Math.cos(angle + Math.PI / 6));
        int yB = y2 - (int) (size * Math.sin(angle + Math.PI / 6));
        g.drawLine(x2, y2, xA, yA);
        g.drawLine(x2, y2, xB, yB);
    }

    private void dibujarPeso(Graphics2D g, String texto, int x, int y, Color color) {
        FontMetrics metrics = g.getFontMetrics();
        int width = metrics.stringWidth(texto);
        g.setColor(COLOR_FONDO);
        g.fillRoundRect(x - width / 2 - 4, y - metrics.getAscent(), width + 8, metrics.getHeight(), 7, 7);
        g.setColor(color);
        g.drawString(texto, x - width / 2, y);
    }

    private void dibujarNodo(Graphics2D g, int indice, int x, int y) {
        int diameter = 38;
        g.setColor(COLOR_NODO);
        g.fillOval(x - diameter / 2, y - diameter / 2, diameter, diameter);
        g.setColor(new Color(37, 99, 235));
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(x - diameter / 2, y - diameter / 2, diameter, diameter);
        String etiqueta = grafo.getEtiquetaVertice(indice);
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(new Color(15, 23, 42));
        g.drawString(etiqueta, x - metrics.stringWidth(etiqueta) / 2, y + metrics.getAscent() / 2 - 2);
    }

    private static long clave(int origen, int destino) {
        return ((long) origen << 32) | (destino & 0xffffffffL);
    }
}
