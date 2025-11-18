package modelo.Recursos;

/**
 * Clase Recurso que representa un tipo de recurso con validaciones
 * Validaciones:
 * - La cantidad debe ser un entero (sin decimales)
 * - La cantidad debe estar entre 1 y 9999
 * - El tipo no puede estar vacio
 * - El tipo se normaliza a minusculas
 */
public class Recurso {
    
    private String tipo;
    private int cantidad;

    /**
     * Constructor con validaciones de entrada
     * @param tipo Tipo de recurso (se normaliza a minusculas)
     * @param cantidad Cantidad del recurso (debe estar entre 1 y 9999)
     * @throws IllegalArgumentException Si alguna validacion falla
     */
    public Recurso(String tipo, int cantidad) {
        // Validar que el tipo no este vacio
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de recurso no puede estar vacio.");
        }

        // Validar que la cantidad sea positiva y este en el rango permitido (1-9999)
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1.");
        }
        
        if (cantidad > 9999) {
            throw new IllegalArgumentException("La cantidad no puede exceder 9999 unidades.");
        }

        // Normalizar el tipo a minusculas para evitar duplicados
        this.tipo = tipo.trim().toLowerCase();
        this.cantidad = cantidad;
    }

    public String getTipo() {
        return tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
