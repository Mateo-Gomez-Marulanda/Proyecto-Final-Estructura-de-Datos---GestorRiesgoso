package modelo.GrafoDirigido;
import modelo.Recursos.InventarioRecursos;

// Clase encargada de representar un nodo en el grafo que representa una zona afectada en el desastre
public class Nodo {
    
    private String nombreZona;
    private int nivelRiesgo;
    private InventarioRecursos inventario;

    // Constantes de validación para el nivel de riesgo
    public static final int NIVEL_RIESGO_MINIMO = 1;
    public static final int NIVEL_RIESGO_MAXIMO = 10;

    public Nodo(String nombreZona, int nivelRiesgo) {
        this.nombreZona = nombreZona;
        this.nivelRiesgo = validarNivelRiesgo(nivelRiesgo);
        this.inventario = new InventarioRecursos();
    }

    // Método privado encargado de validar el nivel de riesgo
    private int validarNivelRiesgo(int nivel) {
        // Verifica que el nivel no sea negativo
        if (nivel < NIVEL_RIESGO_MINIMO) {
            throw new IllegalArgumentException(
                "Error: El nivel de riesgo no puede ser menor a " + NIVEL_RIESGO_MINIMO + 
                ". Valor ingresado: " + nivel
            );
        }
        // Verifica que el nivel no exceda el máximo
        if (nivel > NIVEL_RIESGO_MAXIMO) {
            throw new IllegalArgumentException(
                "Error: El nivel de riesgo no puede ser mayor a " + NIVEL_RIESGO_MAXIMO + 
                ". Valor ingresado: " + nivel
            );
        }
        return nivel;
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
