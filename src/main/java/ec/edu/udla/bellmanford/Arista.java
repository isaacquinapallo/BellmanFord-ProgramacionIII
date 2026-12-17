package ec.edu.udla.bellmanford;

import java.util.Objects;

/** Una arista dirigida con peso entero. */
public final class Arista {
    private final int origen;
    private final int destino;
    private final int peso;

    public Arista(int origen, int destino, int peso) {
        if (origen < 0 || destino < 0) {
            throw new IllegalArgumentException("Los índices de los vértices no pueden ser negativos.");
        }
        this.origen = origen;
        this.destino = destino;
        this.peso = peso;
    }

    public int getOrigen() {
        return origen;
    }

    public int getDestino() {
        return destino;
    }

    public int getPeso() {
        return peso;
    }

    @Override
    public String toString() {
        return origen + " -> " + destino + " (" + peso + ")";
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Arista otra)) {
            return false;
        }
        return origen == otra.origen && destino == otra.destino && peso == otra.peso;
    }

    @Override
    public int hashCode() {
        return Objects.hash(origen, destino, peso);
    }
}
