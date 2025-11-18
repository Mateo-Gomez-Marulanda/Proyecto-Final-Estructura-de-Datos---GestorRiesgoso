package modelo.Recursos;

import java.util.Map;
import java.util.HashMap;

/**
 * Clase InventarioRecursos que gestiona el almacenamiento de recursos
 * Caracteristicas:
 * - Si un recurso ya existe, suma las cantidades
 * - Valida que la cantidad total no exceeda 9999
 * - Utiliza minusculas para evitar duplicados
 */
public class InventarioRecursos {
    
    private Map<String, Recurso> listaRecursos;

    public InventarioRecursos() {
        this.listaRecursos = new HashMap<String, Recurso>();
    }

    /**
     * Agrega un recurso al inventario
     * Si el recurso ya existe, suma las cantidades
     * @param nuevoRecurso Recurso a agregar
     * @throws IllegalArgumentException Si la suma de cantidades excede 9999
     */
    public void agregarRecurso(Recurso nuevoRecurso) {
        // Obtener la clave normalizada a minusculas
        String tipoNormalizado = nuevoRecurso.getTipo().toLowerCase();
        
        // Verificar si el recurso ya existe
        if (listaRecursos.containsKey(tipoNormalizado)) {
            // El recurso ya existe, sumar las cantidades
            Recurso recursoExistente = listaRecursos.get(tipoNormalizado);
            int cantidadActual = recursoExistente.getCantidad();
            int nuevaCantidad = cantidadActual + nuevoRecurso.getCantidad();
            
            // Validar que no se exceda el limite maximo
            if (nuevaCantidad > 9999) {
                throw new IllegalArgumentException(
                    "No se pueden agregar " + nuevoRecurso.getCantidad() + " unidades de '" + tipoNormalizado + "'.\n" +
                    "Cantidad actual: " + cantidadActual + " unidades.\n" +
                    "Cantidad total resultaria: " + nuevaCantidad + " unidades.\n" +
                    "Limite maximo permitido: 9999 unidades."
                );
            }
            
            // Actualizar la cantidad
            recursoExistente.setCantidad(nuevaCantidad);
        } else {
            // El recurso no existe, agregarlo al inventario
            listaRecursos.put(tipoNormalizado, nuevoRecurso);
        }
    }

    public Map<String, Recurso> getListaRecursos() {
        return listaRecursos;
    }
}
