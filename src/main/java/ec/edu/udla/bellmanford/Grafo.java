package ec.edu.udla.bellmanford;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Grafo dirigido con vértices indexados desde cero y aristas dinámicas. */
public final class Grafo {
    private final int cantidadVertices;
    private final ArrayList<Arista> aristas = new ArrayList<>();
    private final ArrayList<String> etiquetas = new ArrayList<>();

    public Grafo(int cantidadVertices) {
        if (cantidadVertices < 1) {
            throw new IllegalArgumentException("El grafo debe tener al menos un vértice.");
        }
        this.cantidadVertices = cantidadVertices;
        for (int i = 0; i < cantidadVertices; i++) {
            etiquetas.add(etiquetaPorDefecto(i));
        }
    }

    public Grafo(int cantidadVertices, List<String> etiquetas) {
        this(cantidadVertices);
        Objects.requireNonNull(etiquetas, "Las etiquetas no pueden ser null.");
        if (etiquetas.size() != cantidadVertices) {
            throw new IllegalArgumentException("Debe proporcionarse una etiqueta por cada vértice.");
        }
        for (int i = 0; i < etiquetas.size(); i++) {
            setEtiquetaVertice(i, etiquetas.get(i));
        }
    }

    public int getCantidadVertices() {
        return cantidadVertices;
    }

    public List<Arista> getAristas() {
        return List.copyOf(aristas);
    }

    public void agregarArista(int origen, int destino, int peso) {
        validarVertice(origen);
        validarVertice(destino);
        aristas.add(new Arista(origen, destino, peso));
    }

    public void agregarArista(Arista arista) {
        Objects.requireNonNull(arista, "La arista no puede ser null.");
        agregarArista(arista.getOrigen(), arista.getDestino(), arista.getPeso());
    }

    public void eliminarArista(int indice) {
        if (indice < 0 || indice >= aristas.size()) {
            throw new IndexOutOfBoundsException("No existe una arista en la posición " + indice + ".");
        }
        aristas.remove(indice);
    }

    public String getEtiquetaVertice(int vertice) {
        validarVertice(vertice);
        return etiquetas.get(vertice);
    }

    public List<String> getEtiquetas() {
        return List.copyOf(etiquetas);
    }

    public void setEtiquetaVertice(int vertice, String etiqueta) {
        validarVertice(vertice);
        String normalizada = Objects.requireNonNull(etiqueta, "La etiqueta no puede ser null.").trim();
        if (normalizada.isEmpty()) {
            throw new IllegalArgumentException("La etiqueta del vértice no puede estar vacía.");
        }
        for (int i = 0; i < etiquetas.size(); i++) {
            if (i != vertice && etiquetas.get(i).equals(normalizada)) {
                throw new IllegalArgumentException("Las etiquetas de vértices deben ser únicas.");
            }
        }
        etiquetas.set(vertice, normalizada);
    }

    public void validarVertice(int vertice) {
        if (vertice < 0 || vertice >= cantidadVertices) {
            throw new IndexOutOfBoundsException(
                    "El vértice " + vertice + " está fuera del rango 0.." + (cantidadVertices - 1) + ".");
        }
    }

    private static String etiquetaPorDefecto(int indice) {
        StringBuilder etiqueta = new StringBuilder();
        int numero = indice + 1;
        while (numero > 0) {
            numero--;
            etiqueta.insert(0, (char) ('A' + numero % 26));
            numero /= 26;
        }
        return etiqueta.toString();
    }
}
