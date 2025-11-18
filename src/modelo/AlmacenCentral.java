package modelo;
import modelo.GrafoDirigido.Nodo;
import modelo.Recursos.InventarioRecursos;
import modelo.Recursos.Recurso;
/**
 * Representa el almacén central desde el cual se distribuyen recursos
 */
public class AlmacenCentral {
    
    private String nombre;
    private Nodo ubicacion;
    private InventarioRecursos inventario;

    public AlmacenCentral(String nombre, Nodo ubicacion) {
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.inventario = new InventarioRecursos();
    }

    public String getNombre() {
        return nombre;
    }

    public Nodo getUbicacion() {
        return ubicacion;
    }

    public InventarioRecursos getInventario() {
        return inventario;
    }

    public void agregarRecurso(Recurso recurso) {
        try {
            inventario.agregarRecurso(recurso);
        } catch (IllegalArgumentException ex) {
            // Propagar la excepcion hacia la interfaz para mostrar el mensaje de error
            throw ex;
        }
    }

    public int obtenerCantidadRecurso(String tipo) {
        Recurso recurso = inventario.getListaRecursos().get(tipo.toLowerCase());
        if (recurso != null) {
            return recurso.getCantidad();
        }
        return 0;
    }

    public void restarRecurso(String tipo, int cantidad) {
        Recurso recurso = inventario.getListaRecursos().get(tipo.toLowerCase());
        if (recurso != null) {
            int nuevaCantidad = recurso.getCantidad() - cantidad;
            if (nuevaCantidad >= 0) {
                recurso.setCantidad(nuevaCantidad);
            }
        }
    }

    @Override
    public String toString() {
        return "AlmacenCentral{" +
                "nombre='" + nombre + '\'' +
                ", ubicacion=" + ubicacion.getNombreZona() +
                '}';
    }
}
