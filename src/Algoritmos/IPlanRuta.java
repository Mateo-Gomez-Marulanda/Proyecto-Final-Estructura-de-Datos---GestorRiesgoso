package Algoritmos;

import java.util.List;

import modelo.GrafoDirigido.Nodo;

// Interfaz encargada de definir el contrato para los algoritmos de planificación de rutas
public interface IPlanRuta {

    // Método encargado de calcular la ruta más corta u óptima entre dos nodos
    List<Nodo> calcularRuta(Nodo origen, Nodo destino);
}