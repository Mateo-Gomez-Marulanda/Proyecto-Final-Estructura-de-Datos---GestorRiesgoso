package modelo;
import java.util.List;

import modelo.GrafoDirigido.GrafoDirigido;
import modelo.GrafoDirigido.Nodo;

import java.util.ArrayList;

// Clase encargada de gestionar todos los aspectos de las operaciones de rescate en casos de desastres naturales
public class GestionDesastresNaturales {

    private List<EquipoRescate> listaEquiposRescate;
    private ColasEvacuacion listaEvacuaciones;
    private GrafoDirigido grafo;

    public GestionDesastresNaturales() {
        this.listaEquiposRescate = new ArrayList<EquipoRescate>();
        this.listaEvacuaciones = new ColasEvacuacion();
        this.grafo = new GrafoDirigido();
    }

    // Método encargado de añadir un equipo de rescate a la lista de equipos disponibles
    public void agregarEquipo(EquipoRescate equipo) {
        // Agrega el equipo a la lista de equipos de rescate
        listaEquiposRescate.add(equipo);
    }

    // Método encargado de añadir un nodo (zona afectada) al grafo del sistema
    public void agregarNodo(Nodo nodo) {
        // Añade el nodo al grafo dirigido de zonas
        grafo.agregarNodo(nodo);
    }

    // Método encargado de crear una ruta (arista) entre dos nodos con una distancia específica
    public void agregarRuta(Nodo origen, Nodo destino, double distancia) {
        // Crea una conexión dirigida entre dos zonas con la distancia indicada
        grafo.agregarRuta(origen, destino, distancia);
    }

    // Método encargado de retornar la lista de todos los equipos de rescate registrados
    public List<EquipoRescate> getListaEquiposRescate() {
        // Retorna la lista con todos los equipos de rescate disponibles
        return listaEquiposRescate;
    }

    // Método encargado de retornar la estructura de colas de evacuación del sistema
    public ColasEvacuacion getListaEvacuaciones() {
        // Retorna la estructura de colas de evacuación ordenadas por prioridad
        return listaEvacuaciones;
    }

    // Método encargado de retornar el grafo dirigido que representa la red de zonas del sistema
    public GrafoDirigido getGrafo() {
        // Retorna el grafo con todos los nodos y rutas del sistema
        return grafo;
    }
}