package modelo.GrafoDirigido;
import modelo.Recursos.InventarioRecursos;

// Clase encargada de representar un nodo en el grafo que representa una zona afectada en el desastre
public class Nodo {
    
    private String nombreZona;
    private int nivelRiesgo;
    private InventarioRecursos inventario;

    public Nodo(String nombreZona, int nivelRiesgo) {
        this.nombreZona = nombreZona;
        this.nivelRiesgo = nivelRiesgo;
        this.inventario = new InventarioRecursos();
    }

    // Método encargado de retornar el nombre de la zona que representa este nodo
    public String getNombreZona() {
        // Retorna el identificador de la zona
        return nombreZona;
    }

    // Método encargado de retornar el nivel de riesgo de la zona
    public int getNivelRiesgo() {
        // Retorna el nivel de riesgo que indica la prioridad de la zona
        return nivelRiesgo;
    }

    // Método encargado de retornar el inventario de recursos disponibles en la zona
    public InventarioRecursos getInventario() {
        // Retorna el inventario con los recursos de la zona
        return inventario;
    }
    
}
