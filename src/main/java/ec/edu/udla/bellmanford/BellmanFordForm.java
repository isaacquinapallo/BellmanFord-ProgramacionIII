package ec.edu.udla.bellmanford;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.JSplitPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Formulario Swing; la construcción manual permite ejecutarlo directamente con Maven. */
public final class BellmanFordForm {
    private JPanel panelPrincipal;
    private JSpinner spinnerCantidadNodos;
    private JTextField campoOrigenArista;
    private JTextField campoDestinoArista;
    private JTextField campoPesoArista;
    private JButton botonAgregarArista;
    private JButton botonEliminarArista;
    private JComboBox<VerticeOpcion> selectorOrigen;
    private JComboBox<VerticeOpcion> selectorDestino;
    private JButton botonEjecutar;
    private JButton botonEjemploNormal;
    private JButton botonCicloNegativo;
    private JButton botonLimpiar;
    private JTable tablaAristas;
    private JTable tablaResultados;
    private JTextArea areaLog;
    private GraphPanel panelGrafo;

    private DefaultTableModel modeloAristas;
    private DefaultTableModel modeloResultados;
    private Grafo grafo;
    private BellmanFord.Resultado resultado;
    private boolean ajustandoSpinner;

    public BellmanFordForm() {
        construirInterfazFallback();
        grafo = new Grafo((Integer) spinnerCantidadNodos.getValue());
        configurarModelos();
        configurarEventos();
        actualizarSelectores();
        actualizarTablaAristas();
        registrar("Bellman-Ford: agrega aristas dirigidas, elige origen y destino, y ejecuta el algoritmo.");
    }

    public JPanel getPanelPrincipal() {
        return panelPrincipal;
    }

    private void construirInterfazFallback() {
        panelPrincipal = new JPanel(new BorderLayout(8, 8));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        spinnerCantidadNodos = new JSpinner(new SpinnerNumberModel(5, 1, 100, 1));
        campoOrigenArista = new JTextField(4);
        campoDestinoArista = new JTextField(4);
        campoPesoArista = new JTextField(5);
        botonAgregarArista = new JButton("Agregar arista");
        botonEliminarArista = new JButton("Eliminar arista seleccionada");
        selectorOrigen = new JComboBox<>();
        selectorDestino = new JComboBox<>();
        botonEjecutar = new JButton("Ejecutar Bellman-Ford");
        botonEjemploNormal = new JButton("Cargar ejemplo normal");
        botonCicloNegativo = new JButton("Cargar ciclo negativo");
        botonLimpiar = new JButton("Limpiar");
        tablaAristas = new JTable();
        tablaResultados = new JTable();
        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setLineWrap(true);
        areaLog.setWrapStyleWord(true);
        panelGrafo = new GraphPanel();
        panelGrafo.setPreferredSize(new Dimension(420, 360));

        JPanel panelEntradas = new JPanel(new GridBagLayout());
        panelEntradas.setBorder(BorderFactory.createTitledBorder("Definición del grafo"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        agregar(panelEntradas, new JLabel("Cantidad de nodos:"), c, 0, 0, 1, 1, 0);
        agregar(panelEntradas, spinnerCantidadNodos, c, 1, 0, 1, 1, 0);
        agregar(panelEntradas, new JLabel("Origen arista (índice):"), c, 2, 0, 1, 1, 0);
        agregar(panelEntradas, campoOrigenArista, c, 3, 0, 1, 1, 0);
        agregar(panelEntradas, new JLabel("Destino arista (índice):"), c, 0, 1, 1, 1, 0);
        agregar(panelEntradas, campoDestinoArista, c, 1, 1, 1, 1, 0);
        agregar(panelEntradas, new JLabel("Peso:"), c, 2, 1, 1, 1, 0);
        agregar(panelEntradas, campoPesoArista, c, 3, 1, 1, 1, 0);

        JPanel panelAccionesArista = new JPanel();
        panelAccionesArista.add(botonAgregarArista);
        panelAccionesArista.add(botonEliminarArista);
        panelAccionesArista.add(botonEjecutar);
        panelAccionesArista.add(botonEjemploNormal);
        panelAccionesArista.add(botonCicloNegativo);
        panelAccionesArista.add(botonLimpiar);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 4;
        c.weightx = 1;
        panelEntradas.add(panelAccionesArista, c);

        tablaAristas.setFillsViewportHeight(true);
        JScrollPane scrollAristas = new JScrollPane(tablaAristas);
        scrollAristas.setPreferredSize(new Dimension(700, 105));
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 4;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        panelEntradas.add(scrollAristas, c);
        panelPrincipal.add(panelEntradas, BorderLayout.NORTH);

        JPanel panelSelectores = new JPanel(new GridBagLayout());
        panelSelectores.setBorder(BorderFactory.createTitledBorder("Consulta de ruta"));
        GridBagConstraints s = new GridBagConstraints();
        s.insets = new Insets(4, 5, 4, 5);
        s.anchor = GridBagConstraints.WEST;
        panelSelectores.add(new JLabel("Origen:"), s);
        panelSelectores.add(selectorOrigen, s);
        panelSelectores.add(new JLabel("Destino:"), s);
        panelSelectores.add(selectorDestino, s);

        tablaResultados.setFillsViewportHeight(true);
        JScrollPane scrollResultados = new JScrollPane(tablaResultados);
        JPanel panelResultados = new JPanel(new BorderLayout(4, 4));
        panelResultados.add(panelSelectores, BorderLayout.NORTH);
        panelResultados.add(scrollResultados, BorderLayout.CENTER);

        JSplitPane panelSuperior = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelGrafo, panelResultados);
        panelSuperior.setResizeWeight(0.52);
        panelSuperior.setContinuousLayout(true);

        areaLog.setText("");
        JScrollPane scrollLog = new JScrollPane(areaLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Historial de relajaciones"));
        scrollLog.setPreferredSize(new Dimension(700, 165));
        JSplitPane contenido = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelSuperior, scrollLog);
        contenido.setResizeWeight(0.68);
        contenido.setContinuousLayout(true);
        panelPrincipal.add(contenido, BorderLayout.CENTER);
    }

    private void configurarModelos() {
        modeloAristas = modeloNoEditable("Origen", "Destino", "Peso");
        tablaAristas.setModel(modeloAristas);
        modeloResultados = modeloNoEditable("Nodo", "Distancia mínima", "Ruta desde origen", "Predecesor");
        tablaResultados.setModel(modeloResultados);
    }

    private void configurarEventos() {
        botonAgregarArista.addActionListener(evento -> agregarArista());
        botonEliminarArista.addActionListener(evento -> eliminarAristaSeleccionada());
        botonEjecutar.addActionListener(evento -> ejecutarAlgoritmo());
        botonEjemploNormal.addActionListener(evento ->
                cargarGrafo(Ejemplos.grafoNormal(), "Ejemplo normal: 5 nodos, arista negativa y sin ciclo negativo."));
        botonCicloNegativo.addActionListener(evento ->
                cargarGrafo(Ejemplos.grafoConCicloNegativo(), "Ejemplo cargado: ciclo de peso negativo alcanzable desde A."));
        botonLimpiar.addActionListener(evento -> limpiarGrafo());
        spinnerCantidadNodos.addChangeListener(this::cambiarCantidadNodos);
        selectorDestino.addActionListener(evento -> actualizarGrafico());
        selectorOrigen.addActionListener(evento -> {
            if (resultado != null && obtenerSeleccion(selectorOrigen) != resultado.getOrigen()) {
                resultado = null;
                modeloResultados.setRowCount(0);
                registrar("Cambió el origen; ejecuta de nuevo para calcular las rutas.");
            }
            actualizarGrafico();
        });
    }

    private void agregarArista() {
        final int origen;
        final int destino;
        final int peso;
        try {
            origen = Integer.parseInt(campoOrigenArista.getText().trim());
            destino = Integer.parseInt(campoDestinoArista.getText().trim());
            peso = Integer.parseInt(campoPesoArista.getText().trim());
        } catch (NumberFormatException exception) {
            mostrarError("Ingresa índices de vértice y un peso usando números enteros.");
            return;
        }
        try {
            grafo.agregarArista(origen, destino, peso);
        } catch (IndexOutOfBoundsException exception) {
            mostrarError(exception.getMessage());
            return;
        }
        actualizarTablaAristas();
        invalidarResultado("Se agregó " + grafo.getEtiquetaVertice(origen) + " -> "
                + grafo.getEtiquetaVertice(destino) + " con peso " + peso + ".");
    }

    private void eliminarAristaSeleccionada() {
        int fila = tablaAristas.getSelectedRow();
        if (fila < 0) {
            mostrarError("Selecciona una arista de la tabla para eliminarla.");
            return;
        }
        int indiceModelo = tablaAristas.convertRowIndexToModel(fila);
        grafo.eliminarArista(indiceModelo);
        actualizarTablaAristas();
        invalidarResultado("Se eliminó la arista seleccionada.");
    }

    private void cambiarCantidadNodos(ChangeEvent evento) {
        if (ajustandoSpinner || grafo == null) {
            return;
        }
        int cantidad = (Integer) spinnerCantidadNodos.getValue();
        if (cantidad == grafo.getCantidadVertices()) {
            return;
        }
        if (!grafo.getAristas().isEmpty()) {
            int confirmacion = JOptionPane.showConfirmDialog(panelPrincipal,
                    "Cambiar la cantidad de nodos eliminará las aristas actuales. ¿Continuar?",
                    "Confirmar cambio", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirmacion != JOptionPane.YES_OPTION) {
                ajustandoSpinner = true;
                spinnerCantidadNodos.setValue(grafo.getCantidadVertices());
                ajustandoSpinner = false;
                return;
            }
        }
        grafo = new Grafo(cantidad);
        resultado = null;
        modeloResultados.setRowCount(0);
        actualizarSelectores();
        actualizarTablaAristas();
        registrar("Grafo reiniciado con " + cantidad + " nodos.");
        actualizarGrafico();
    }

    private void ejecutarAlgoritmo() {
        int origen = obtenerSeleccion(selectorOrigen);
        int destino = obtenerSeleccion(selectorDestino);
        try {
            resultado = new BellmanFord(grafo).ejecutar(origen);
        } catch (ArithmeticException exception) {
            mostrarError("No se pudo representar una distancia con enteros: " + exception.getMessage());
            return;
        }
        llenarTablaResultados();
        registrarPasos();
        actualizarGrafico();
        if (resultado.hayCicloNegativo()) {
            Arista arista = resultado.getAristaActivadora();
            String mensaje = "Se detectó un ciclo de peso negativo alcanzable desde "
                    + grafo.getEtiquetaVertice(origen) + ". La arista "
                    + grafo.getEtiquetaVertice(arista.getOrigen()) + " -> "
                    + grafo.getEtiquetaVertice(arista.getDestino()) + " (peso " + arista.getPeso()
                    + ") aún permite reducir una distancia. Las rutas de los nodos afectados no tienen mínimo.";
            registrar("¡CICLO NEGATIVO! " + mensaje);
            JOptionPane.showMessageDialog(panelPrincipal, mensaje, "Ciclo de peso negativo",
                    JOptionPane.WARNING_MESSAGE);
        } else {
            registrar("No se detectaron ciclos negativos alcanzables desde "
                    + grafo.getEtiquetaVertice(origen) + ".");
        }
        selectorDestino.setSelectedIndex(destino);
    }

    private void llenarTablaResultados() {
        modeloResultados.setRowCount(0);
        for (int vertice = 0; vertice < grafo.getCantidadVertices(); vertice++) {
            String distancia;
            if (resultado.estaAfectadoPorCicloNegativo(vertice)) {
                distancia = "−∞ (ciclo negativo)";
            } else {
                distancia = resultado.getDistanciaFormateada(vertice);
            }
            int padre = resultado.getPredecesor(vertice);
            String predecesor = padre < 0 ? "—" : grafo.getEtiquetaVertice(padre);
            modeloResultados.addRow(new Object[]{
                    grafo.getEtiquetaVertice(vertice),
                    distancia,
                    resultado.reconstruirCamino(vertice),
                    predecesor
            });
        }
    }

    private void registrarPasos() {
        registrar("Inicio: origen " + grafo.getEtiquetaVertice(resultado.getOrigen()) + " = 0; "
                + "resto = ∞. Se muestran las " + (grafo.getCantidadVertices() - 1)
                + " iteraciones y la comprobación V.");
        for (BellmanFord.Paso paso : resultado.getHistorial()) {
            Arista arista = paso.getArista();
            String prefijo = paso.getIteracion() == grafo.getCantidadVertices()
                    ? "Comprobación V" : "Iteración " + paso.getIteracion();
            registrar(prefijo + ": " + grafo.getEtiquetaVertice(arista.getOrigen()) + " -> "
                    + grafo.getEtiquetaVertice(arista.getDestino()) + " (peso " + arista.getPeso()
                    + ") — " + paso.getDetalle());
        }
    }

    private void cargarGrafo(Grafo nuevoGrafo, String mensaje) {
        grafo = nuevoGrafo;
        ajustandoSpinner = true;
        spinnerCantidadNodos.setValue(grafo.getCantidadVertices());
        ajustandoSpinner = false;
        resultado = null;
        actualizarSelectores();
        actualizarTablaAristas();
        modeloResultados.setRowCount(0);
        areaLog.setText("");
        registrar(mensaje);
        actualizarGrafico();
    }

    private void limpiarGrafo() {
        int cantidad = (Integer) spinnerCantidadNodos.getValue();
        grafo = new Grafo(cantidad);
        resultado = null;
        actualizarSelectores();
        actualizarTablaAristas();
        modeloResultados.setRowCount(0);
        areaLog.setText("");
        registrar("Grafo, resultados e historial limpiados.");
        actualizarGrafico();
    }

    private void actualizarSelectores() {
        int cantidad = grafo.getCantidadVertices();
        selectorOrigen.removeAllItems();
        selectorDestino.removeAllItems();
        for (int i = 0; i < cantidad; i++) {
            VerticeOpcion opcion = new VerticeOpcion(i, grafo.getEtiquetaVertice(i));
            selectorOrigen.addItem(opcion);
            selectorDestino.addItem(opcion);
        }
        selectorOrigen.setSelectedIndex(0);
        selectorDestino.setSelectedIndex(cantidad - 1);
    }

    private void actualizarTablaAristas() {
        modeloAristas.setRowCount(0);
        for (Arista arista : grafo.getAristas()) {
            modeloAristas.addRow(new Object[]{
                    grafo.getEtiquetaVertice(arista.getOrigen()) + " (" + arista.getOrigen() + ")",
                    grafo.getEtiquetaVertice(arista.getDestino()) + " (" + arista.getDestino() + ")",
                    arista.getPeso()
            });
        }
    }

    private void invalidarResultado(String mensaje) {
        resultado = null;
        modeloResultados.setRowCount(0);
        registrar(mensaje);
        actualizarGrafico();
    }

    private void actualizarGrafico() {
        if (panelGrafo != null && grafo != null) {
            panelGrafo.mostrar(grafo, resultado, obtenerSeleccion(selectorDestino));
        }
    }

    private int obtenerSeleccion(JComboBox<VerticeOpcion> selector) {
        VerticeOpcion seleccion = (VerticeOpcion) selector.getSelectedItem();
        return seleccion == null ? 0 : seleccion.indice();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(panelPrincipal, mensaje, "Entrada no válida", JOptionPane.ERROR_MESSAGE);
    }

    private void registrar(String mensaje) {
        areaLog.append(mensaje + System.lineSeparator());
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }

    private static DefaultTableModel modeloNoEditable(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private static void agregar(JPanel panel, java.awt.Component componente, GridBagConstraints base,
                                int x, int y, int ancho, int alto, double pesoX) {
        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = ancho;
        c.gridheight = alto;
        c.weightx = pesoX;
        panel.add(componente, c);
    }

    private record VerticeOpcion(int indice, String etiqueta) {
        @Override
        public String toString() {
            return etiqueta + " (" + indice + ")";
        }
    }
}
