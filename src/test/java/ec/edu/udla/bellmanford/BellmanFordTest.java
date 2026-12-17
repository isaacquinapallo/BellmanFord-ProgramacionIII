package ec.edu.udla.bellmanford;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BellmanFordTest {
    @Test
    void normalExampleFindsShortestDistancesAndRoutes() {
        BellmanFord.Resultado resultado = new BellmanFord(Ejemplos.grafoNormal()).ejecutar(0);

        assertFalse(resultado.hayCicloNegativo());
        assertArrayEquals(new int[]{0, -1, 2, -2, 1}, resultado.getDistancias());
        assertEquals("A -> B -> E -> D", resultado.reconstruirCamino(3));
        assertEquals("A -> B -> C", resultado.reconstruirCamino(2));
    }

    @Test
    void unreachableVerticesRemainInfiniteAndIndexesAreValidated() {
        Grafo grafo = new Grafo(3);
        grafo.agregarArista(0, 1, 7);
        BellmanFord.Resultado resultado = new BellmanFord(grafo).ejecutar(0);

        assertEquals(Integer.MAX_VALUE, resultado.getDistancia(2));
        assertEquals("Inalcanzable", resultado.reconstruirCamino(2));
        assertThrows(IndexOutOfBoundsException.class, () -> resultado.getDistancia(3));
        assertThrows(IndexOutOfBoundsException.class, () -> new BellmanFord(grafo).ejecutar(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> grafo.agregarArista(0, 3, 1));
    }

    @Test
    void negativeCycleIsReportedAndAffectedRoutesAreUndefined() {
        Grafo grafo = Ejemplos.grafoConCicloNegativo();
        BellmanFord.Resultado resultado = new BellmanFord(grafo).ejecutar(0);

        assertTrue(resultado.hayCicloNegativo());
        assertNotNull(resultado.getAristaActivadora());
        assertTrue(grafo.getAristas().contains(resultado.getAristaActivadora()));
        assertTrue(resultado.estaAfectadoPorCicloNegativo(1));
        assertTrue(resultado.estaAfectadoPorCicloNegativo(3));
        assertEquals("No definido (afectado por ciclo negativo)", resultado.reconstruirCamino(2));
    }

    @Test
    void historyRecordsEveryEdgeInAllRelaxationPassesAndTheFinalCheck() {
        Grafo grafo = Ejemplos.grafoNormal();
        BellmanFord.Resultado resultado = new BellmanFord(grafo).ejecutar(0);
        List<BellmanFord.Paso> pasos = resultado.getHistorial();

        assertEquals(grafo.getCantidadVertices() * grafo.getAristas().size(), pasos.size());
        assertEquals(grafo.getCantidadVertices(), pasos.get(pasos.size() - 1).getIteracion());
        assertEquals(grafo.getAristas().size(), pasos.stream()
                .filter(paso -> paso.getIteracion() == grafo.getCantidadVertices()).count());
    }

    @Test
    void swingFallbackBuildsWithoutIntellijGeneratedCode() {
        BellmanFordForm form = new BellmanFordForm();

        assertNotNull(form.getPanelPrincipal());
    }
}
