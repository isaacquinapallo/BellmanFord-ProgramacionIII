package ec.edu.udla.bellmanford;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/** Ejecuta Bellman-Ford y conserva el detalle educativo de cada relajación. */
public final class BellmanFord {
    private final Grafo grafo;

    public BellmanFord(Grafo grafo) {
        this.grafo = Objects.requireNonNull(grafo, "El grafo no puede ser null.");
    }

    public Resultado ejecutar(int origen) {
        grafo.validarVertice(origen);
        int cantidadVertices = grafo.getCantidadVertices();
        int[] distancias = new int[cantidadVertices];
        int[] padres = new int[cantidadVertices];
        Arrays.fill(distancias, Integer.MAX_VALUE);
        Arrays.fill(padres, -1);
        distancias[origen] = 0;

        ArrayList<Paso> historial = new ArrayList<>();
        List<Arista> aristas = grafo.getAristas();
        for (int iteracion = 1; iteracion < cantidadVertices; iteracion++) {
            for (Arista arista : aristas) {
                relajar(iteracion, arista, distancias, padres, historial);
            }
        }

        boolean[] afectadosPorCiclo = new boolean[cantidadVertices];
        ArrayList<Arista> aristasActivadoras = new ArrayList<>();
        for (Arista arista : aristas) {
            int distanciaOrigen = distancias[arista.getOrigen()];
            if (distanciaOrigen == Integer.MAX_VALUE) {
                historial.add(Paso.sinRelajacion(cantidadVertices, arista,
                        "Vértice de origen inalcanzable; no se puede relajar."));
                continue;
            }
            int candidata = sumarSeguro(distanciaOrigen, arista.getPeso());
            boolean mejora = candidata < distancias[arista.getDestino()];
            historial.add(new Paso(cantidadVertices, arista, mejora, candidata,
                    mejora ? "La arista todavía reduce la distancia: activa un ciclo negativo."
                            : "La arista no reduce la distancia en la comprobación final."));
            if (mejora) {
                aristasActivadoras.add(arista);
                afectadosPorCiclo[arista.getDestino()] = true;
            }
        }
        propagarAfectacion(afectadosPorCiclo, aristas);

        return new Resultado(grafo, origen, distancias, padres, historial,
                aristasActivadoras, afectadosPorCiclo);
    }

    private void relajar(int iteracion, Arista arista, int[] distancias, int[] padres, List<Paso> historial) {
        int distanciaOrigen = distancias[arista.getOrigen()];
        if (distanciaOrigen == Integer.MAX_VALUE) {
            historial.add(Paso.sinRelajacion(iteracion, arista,
                    "Vértice de origen inalcanzable; no se puede relajar."));
            return;
        }
        int candidata = sumarSeguro(distanciaOrigen, arista.getPeso());
        int distanciaAnterior = distancias[arista.getDestino()];
        boolean mejora = candidata < distanciaAnterior;
        if (mejora) {
            distancias[arista.getDestino()] = candidata;
            padres[arista.getDestino()] = arista.getOrigen();
        }
        historial.add(new Paso(iteracion, arista, mejora, candidata,
                mejora ? "Relajada: " + distanciaAnterior + " -> " + candidata
                        : "Sin cambio: la distancia actual es " + distanciaAnterior + "."));
    }

    private static int sumarSeguro(int distancia, int peso) {
        long suma = (long) distancia + peso;
        if (suma < Integer.MIN_VALUE || suma >= Integer.MAX_VALUE) {
            throw new ArithmeticException("La distancia excede el rango representable sin colisionar con infinito.");
        }
        return (int) suma;
    }

    private static void propagarAfectacion(boolean[] afectados, List<Arista> aristas) {
        Queue<Integer> pendientes = new ArrayDeque<>();
        for (int vertice = 0; vertice < afectados.length; vertice++) {
            if (afectados[vertice]) {
                pendientes.add(vertice);
            }
        }
        while (!pendientes.isEmpty()) {
            int actual = pendientes.remove();
            for (Arista arista : aristas) {
                if (arista.getOrigen() == actual && !afectados[arista.getDestino()]) {
                    afectados[arista.getDestino()] = true;
                    pendientes.add(arista.getDestino());
                }
            }
        }
    }

    public static final class Paso {
        private final int iteracion;
        private final Arista arista;
        private final boolean relajada;
        private final Integer distanciaCandidata;
        private final String detalle;

        private Paso(int iteracion, Arista arista, boolean relajada, Integer distanciaCandidata, String detalle) {
            this.iteracion = iteracion;
            this.arista = arista;
            this.relajada = relajada;
            this.distanciaCandidata = distanciaCandidata;
            this.detalle = detalle;
        }

        private static Paso sinRelajacion(int iteracion, Arista arista, String detalle) {
            return new Paso(iteracion, arista, false, null, detalle);
        }

        public int getIteracion() {
            return iteracion;
        }

        public Arista getArista() {
            return arista;
        }

        public boolean isRelajada() {
            return relajada;
        }

        public Integer getDistanciaCandidata() {
            return distanciaCandidata;
        }

        public String getDetalle() {
            return detalle;
        }
    }

    public static final class Resultado {
        private final Grafo grafo;
        private final int origen;
        private final int[] distancias;
        private final int[] padres;
        private final List<Paso> historial;
        private final List<Arista> aristasActivadoras;
        private final boolean[] afectadosPorCiclo;

        private Resultado(Grafo grafo, int origen, int[] distancias, int[] padres, List<Paso> historial,
                          List<Arista> aristasActivadoras, boolean[] afectadosPorCiclo) {
            this.grafo = grafo;
            this.origen = origen;
            this.distancias = Arrays.copyOf(distancias, distancias.length);
            this.padres = Arrays.copyOf(padres, padres.length);
            this.historial = List.copyOf(historial);
            this.aristasActivadoras = List.copyOf(aristasActivadoras);
            this.afectadosPorCiclo = Arrays.copyOf(afectadosPorCiclo, afectadosPorCiclo.length);
        }

        public int getOrigen() {
            return origen;
        }

        public int[] getDistancias() {
            return Arrays.copyOf(distancias, distancias.length);
        }

        public int[] getPadres() {
            return Arrays.copyOf(padres, padres.length);
        }

        public int getDistancia(int vertice) {
            grafo.validarVertice(vertice);
            return distancias[vertice];
        }

        public int getPredecesor(int vertice) {
            grafo.validarVertice(vertice);
            return padres[vertice];
        }

        public List<Paso> getHistorial() {
            return Collections.unmodifiableList(historial);
        }

        public boolean hayCicloNegativo() {
            return !aristasActivadoras.isEmpty();
        }

        public List<Arista> getAristasActivadoras() {
            return aristasActivadoras;
        }

        public Arista getAristaActivadora() {
            return aristasActivadoras.isEmpty() ? null : aristasActivadoras.get(0);
        }

        public boolean estaAfectadoPorCicloNegativo(int vertice) {
            grafo.validarVertice(vertice);
            return afectadosPorCiclo[vertice];
        }

        public String reconstruirCamino(int destino) {
            grafo.validarVertice(destino);
            if (afectadosPorCiclo[destino]) {
                return "No definido (afectado por ciclo negativo)";
            }
            if (distancias[destino] == Integer.MAX_VALUE) {
                return "Inalcanzable";
            }
            ArrayList<String> camino = new ArrayList<>();
            boolean[] visitados = new boolean[padres.length];
            int actual = destino;
            while (actual != -1) {
                if (visitados[actual]) {
                    return "No definido (ciclo en predecesores)";
                }
                visitados[actual] = true;
                camino.add(grafo.getEtiquetaVertice(actual));
                if (actual == origen) {
                    break;
                }
                actual = padres[actual];
            }
            if (!camino.get(camino.size() - 1).equals(grafo.getEtiquetaVertice(origen))) {
                return "Inalcanzable";
            }
            Collections.reverse(camino);
            return String.join(" -> ", camino);
        }

        public String getDistanciaFormateada(int vertice) {
            int distancia = getDistancia(vertice);
            return distancia == Integer.MAX_VALUE ? "∞" : Integer.toString(distancia);
        }
    }
}
