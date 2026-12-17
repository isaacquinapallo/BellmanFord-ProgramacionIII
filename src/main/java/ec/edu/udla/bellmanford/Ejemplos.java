package ec.edu.udla.bellmanford;

import java.util.List;

/** Grafos precargados para explorar casos representativos del algoritmo. */
public final class Ejemplos {
    private Ejemplos() {
    }

    public static Grafo grafoNormal() {
        Grafo grafo = new Grafo(5, List.of("A", "B", "C", "D", "E"));
        grafo.agregarArista(0, 1, -1);
        grafo.agregarArista(0, 2, 4);
        grafo.agregarArista(1, 2, 3);
        grafo.agregarArista(1, 3, 2);
        grafo.agregarArista(1, 4, 2);
        grafo.agregarArista(3, 2, 5);
        grafo.agregarArista(3, 1, 1);
        grafo.agregarArista(4, 3, -3);
        return grafo;
    }

    public static Grafo grafoConCicloNegativo() {
        Grafo grafo = new Grafo(4, List.of("A", "B", "C", "D"));
        grafo.agregarArista(0, 1, 1);
        grafo.agregarArista(1, 2, -1);
        grafo.agregarArista(2, 3, -1);
        grafo.agregarArista(3, 1, -1);
        grafo.agregarArista(0, 3, 5);
        return grafo;
    }
}
