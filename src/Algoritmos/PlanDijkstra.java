package Algoritmos;

import modelo.GrafoDirigido.GrafoDirigido;
import modelo.GrafoDirigido.ResultadoRuta;
import modelo.GrafoDirigido.Ruta;
import modelo.GrafoDirigido.Nodo;

import java.util.*;

// Clase encargada de implementar el algoritmo Dijkstra para encontrar rutas más cortas
public class PlanDijkstra implements IPlanRuta {

    // Método encargado de calcular la ruta más corta usando el algoritmo Dijkstra entre dos nodos
    public ResultadoRuta calcularRutaDijkstra(GrafoDirigido grafo, Nodo origen, Nodo destino) {
        // Valida que los parámetros no sean nulos
        if (origen == null || destino == null || grafo == null) {
            return null;
        }

        // Obtiene la lista de nodos del grafo
        List<Nodo> nodos = grafo.getListaNodos();
        // Obtiene la lista de rutas (aristas) del grafo
        List<Ruta> rutas = grafo.getListaRutas();

        // Crea un mapa para almacenar la distancia más corta a cada nodo
        Map<Nodo, Double> distancias = new HashMap<>();
        // Crea un mapa para almacenar el nodo anterior en la ruta óptima
        Map<Nodo, Nodo> predecesores = new HashMap<>();
        // Crea una cola de prioridad para procesar nodos en orden de menor distancia
        PriorityQueue<Nodo> cola = new PriorityQueue<>(
            Comparator.comparingDouble(distancias::get)
        );

        // Itera en cada nodo para inicializar distancias en infinito
        for (Nodo nodo : nodos) {
            // Asigna distancia infinita a todos los nodos inicialmente
            distancias.put(nodo, Double.MAX_VALUE);
            // Asigna sin predecesor inicialmente
            predecesores.put(nodo, null);
        }

        // Asigna distancia 0 al nodo origen
        distancias.put(origen, 0.0);
        // Añade el origen a la cola de prioridad
        cola.add(origen);

        // Crea un conjunto para almacenar los nodos ya visitados
        Set<Nodo> visitados = new HashSet<>();

        // Ejecuta el algoritmo Dijkstra iterando mientras haya nodos en la cola
        while (!cola.isEmpty()) {
            // Obtiene el nodo con menor distancia de la cola
            Nodo nodoActual = cola.poll();

            // Salta si el nodo ya fue visitado
            if (visitados.contains(nodoActual)) {
                continue;
            }

            // Marca el nodo como visitado
            visitados.add(nodoActual);

            // Termina la búsqueda si llegamos al destino
            if (nodoActual.equals(destino)) {
                break;
            }

            // Itera en cada ruta para examinar los vecinos del nodo actual
            for (Ruta ruta : rutas) {
                // Valida que la ruta comience en el nodo actual
                if (ruta.getNodoOrigen().equals(nodoActual)) {
                    // Obtiene el nodo destino de la ruta
                    Nodo vecino = ruta.getNodoDestino();
                    
                    // Procesa solo vecinos no visitados
                    if (!visitados.contains(vecino)) {
                        // Obtiene la distancia al nodo actual
                        double distanciaActual = distancias.get(nodoActual);
                        // Calcula la nueva distancia potencial
                        double nuevaDistancia = distanciaActual + ruta.getDistancia();

                        // Valida si encontramos una ruta más corta
                        if (nuevaDistancia < distancias.get(vecino)) {
                            // Actualiza la distancia al vecino
                            distancias.put(vecino, nuevaDistancia);
                            // Registra el nodo anterior en la ruta óptima
                            predecesores.put(vecino, nodoActual);
                            // Remueve la entrada antigua de la cola
                            cola.remove(vecino);
                            // Añade el vecino con la nueva distancia
                            cola.add(vecino);
                        }
                    }
                }
            }
        }

        // Crea una lista para almacenar la ruta final
        List<Nodo> rutaFinal = new ArrayList<>();
        // Comienza desde el nodo destino
        Nodo nodoActual = destino;

        // Valida que el destino sea alcanzable
        if (distancias.get(destino) == Double.MAX_VALUE) {
            // Retorna null si el destino es inalcanzable
            return null;
        }

        // Reconstruye la ruta hacia atrás desde destino hasta origen
        while (nodoActual != null) {
            // Añade el nodo al inicio de la lista para construir la ruta en orden correcto
            rutaFinal.add(0, nodoActual);
            // Se mueve al nodo anterior en la ruta
            nodoActual = predecesores.get(nodoActual);
        }

        // Obtiene la distancia total del camino más corto
        double distanciaTotal = distancias.get(destino);
        // Calcula el tiempo estimado total para recorrer la ruta
        int tiempoEstimadoTotal = calcularTiempoEstimado(rutas, rutaFinal);

        // Retorna el resultado con la ruta, distancia y tiempo
        return new ResultadoRuta(rutaFinal, distanciaTotal, tiempoEstimadoTotal);
    }

    // Método encargado de calcular el tiempo estimado total para recorrer una ruta sumando tiempos de aristas
    private int calcularTiempoEstimado(List<Ruta> rutas, List<Nodo> ruta) {
        // Inicializa el acumulador del tiempo total en cero
        int tiempoTotal = 0;
        // Itera en pares consecutivos de nodos en la ruta
        for (int i = 0; i < ruta.size() - 1; i++) {
            // Obtiene el nodo origen del par
            Nodo origen = ruta.get(i);
            // Obtiene el nodo destino del par
            Nodo destino = ruta.get(i + 1);

            // Itera en cada ruta para buscar la arista que conecta estos nodos
            for (Ruta r : rutas) {
                // Valida que la arista comience en el origen y termine en el destino
                if (r.getNodoOrigen().equals(origen) && r.getNodoDestino().equals(destino)) {
                    // Suma el tiempo de esta arista al total
                    tiempoTotal += r.getTiempoEstimado();
                    // Sale del loop interno una vez encontrada la arista
                    break;
                }
            }
        }
        // Retorna el tiempo total acumulado
        return tiempoTotal;
    }

    // Método encargado de implementar la interfaz IPlanRuta retornando la ruta
    @Override
    public List<Nodo> calcularRuta(Nodo origen, Nodo destino) {
        // Retorna una lista vacía por ahora ya que requeriría acceso al grafo
        return new ArrayList<>();
    }

    // Método encargado de calcular todas las rutas desde un nodo origen a todos los demás nodos
    public Map<Nodo, ResultadoRuta> calcularRutasDesdeOrigen(GrafoDirigido grafo, Nodo origen) {
        // Crea un mapa para almacenar las rutas calculadas con su destino como clave
        Map<Nodo, ResultadoRuta> resultados = new HashMap<>();
        
        // Itera en cada nodo del grafo como posible destino
        for (Nodo destino : grafo.getListaNodos()) {
            // Solo calcula rutas a destinos diferentes del origen
            if (!destino.equals(origen)) {
                // Calcula la ruta más corta del origen a este destino
                ResultadoRuta ruta = calcularRutaDijkstra(grafo, origen, destino);
                // Valida que la ruta exista (no sea nula)
                if (ruta != null) {
                    // Almacena la ruta en el mapa
                    resultados.put(destino, ruta);
                }
            }
        }
        
        // Retorna el mapa completo con todas las rutas calculadas
        return resultados;
    }
}