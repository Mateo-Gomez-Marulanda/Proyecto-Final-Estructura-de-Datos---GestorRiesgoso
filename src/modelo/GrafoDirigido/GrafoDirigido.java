package modelo.GrafoDirigido;

import java.util.List;

import java.util.ArrayList;

// Clase encargada de representar un grafo dirigido con nodos y rutas para modelar la red de zonas
public class GrafoDirigido {

    private List<Nodo> listaNodos;
    private List<Ruta> listaRutas;

    public GrafoDirigido() {
        this.listaNodos = new ArrayList<Nodo>();
        this.listaRutas = new ArrayList<Ruta>();
    }

    // Método encargado de agregar un nuevo nodo (zona) al grafo
    public void agregarNodo(Nodo nuevoNodo) {
        // Añade el nodo a la lista de nodos del grafo
        listaNodos.add(nuevoNodo);
    }

    // Método encargado de crear una nueva ruta dirigida entre dos nodos y agregarla al grafo
    public void agregarRuta(Nodo origen, Nodo destino, double distancia) {
        // Crea una nueva ruta con los nodos especificados y la distancia
        Ruta nuevaRuta = new Ruta(origen, destino, distancia);
        // Añade la ruta a la lista de rutas del grafo
        listaRutas.add(nuevaRuta);
    }

    // Método encargado de retornar la lista completa de nodos del grafo
    public List<Nodo> getListaNodos() {
        // Retorna la lista de todos los nodos
        return listaNodos;
    }

    // Método encargado de retornar la lista completa de rutas del grafo
    public List<Ruta> getListaRutas() {
        // Retorna la lista de todas las rutas
        return listaRutas;
    }
}
