package modelo.GrafoDirigido;

// Clase encargada de representar una ruta dirigida (arista) entre dos nodos del grafo
public class Ruta {
    
    private double distancia;
    private int tiempoEstimado;
    private boolean bloqueada;
    private Nodo nodoOrigen;
    private Nodo nodoDestino;

    public Ruta(Nodo nodoOrigen, Nodo nodoDestino, double distancia) {
        this.nodoOrigen = nodoOrigen;
        this.nodoDestino = nodoDestino;
        this.distancia = distancia;
        this.tiempoEstimado = (int) (distancia / 10);
        this.bloqueada = false;
    }

    // Método encargado de retornar la distancia de esta ruta en kilómetros
    public double getDistancia() {
        // Retorna la distancia entre los dos nodos
        return distancia;
    }

    // Método encargado de retornar el tiempo estimado para recorrer esta ruta
    public int getTiempoEstimado() {
        // Retorna el tiempo estimado en minutos
        return tiempoEstimado;
    }

    // Método encargado de retornar si la ruta está bloqueada o disponible
    public boolean getBloqueada() {
        // Retorna true si está bloqueada, false si está disponible
        return bloqueada;
    }

    // Método encargado de retornar el nodo de origen de esta ruta dirigida
    public Nodo getNodoOrigen() {
        // Retorna el nodo desde donde comienza la ruta
        return nodoOrigen;
    }

    // Método encargado de retornar el nodo de destino de esta ruta dirigida
    public Nodo getNodoDestino() {
        // Retorna el nodo hacia donde va la ruta
        return nodoDestino;
    }
}
