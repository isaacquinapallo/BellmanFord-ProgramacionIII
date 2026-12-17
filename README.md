# Bellman-Ford educativo

Aplicación de escritorio en Java 17+ para construir grafos dirigidos y estudiar paso a paso el algoritmo de Bellman-Ford. El proyecto separa el modelo (`Arista`, `Grafo`), el algoritmo y la interfaz Swing; incluye ejemplos, visualización del grafo y pruebas unitarias.

## Requisitos

- JDK 17 o superior.
- Maven 3.8 o superior.
- IntelliJ IDEA (opcional, para editar el formulario visual).

## Compilar, probar y ejecutar

Desde la raíz del proyecto:

```shell
mvn clean test
mvn exec:java
```

La aplicación inicia con cinco nodos. Para crear una arista, ingresa los índices de origen y destino (desde `0`) y el peso entero; se aceptan pesos positivos, cero y negativos. Las etiquetas visibles comienzan en `A`, por lo que `A` corresponde al índice `0`. Se puede eliminar la arista seleccionada de la tabla.

Selecciona el nodo de origen y destino para consultar las rutas, y pulsa **Ejecutar Bellman-Ford**. La tabla presenta distancia mínima, ruta y predecesor; el historial detalla cada arista revisada en las V−1 iteraciones y la comprobación V. Los nodos afectados por un ciclo negativo alcanzable se indican como sin distancia mínima definida. El dibujo circular resalta la ruta elegida, las aristas con peso negativo y la arista que activa la detección del ciclo.

Los botones **Cargar ejemplo normal** y **Cargar ciclo negativo** muestran, respectivamente, un grafo de cinco nodos con pesos negativos pero sin ciclo negativo, y un grafo de cuatro nodos con ciclo negativo. **Limpiar** elimina aristas, resultados e historial sin cambiar la cantidad actual de nodos.

## IntelliJ IDEA y formulario

Abre el `pom.xml` como proyecto Maven y configura un Project SDK de Java 17 o superior. El archivo visual está en `src/main/java/ec/edu/udla/bellmanford/BellmanFordForm.form`, asociado a `BellmanFordForm.java`; su raíz y binding principal se llaman `panelPrincipal`.

Para que IntelliJ genere la inicialización de la interfaz desde el formulario, habilita **Settings | Editor | GUI Designer | Generate GUI into: Java source code**. El proyecto conserva en `BellmanFordForm.java` una construcción Swing manual de respaldo, por lo que Maven puede compilar y ejecutar la aplicación sin generación del diseñador. La dependencia pequeña `forms_rt` permite compilar las clases de layout de IntelliJ si se utiliza el código generado.

## Estructura principal

```text
src/main/java/ec/edu/udla/bellmanford/
  Arista.java
  Grafo.java
  BellmanFord.java
  BellmanFordForm.java
  BellmanFordForm.form
  GraphPanel.java
  Ejemplos.java
  Main.java
src/test/java/ec/edu/udla/bellmanford/
  BellmanFordTest.java
```
