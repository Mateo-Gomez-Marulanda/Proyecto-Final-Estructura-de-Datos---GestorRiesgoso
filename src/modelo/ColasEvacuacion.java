package modelo;
import java.util.ArrayList;
import java.util.List;

// Clase encargada de gestionar una estructura de colas de evacuación ordenadas por nivel de prioridad
public class ColasEvacuacion {
    
    private List<Evacuacion> listaEvacuaciones;

    public ColasEvacuacion() {
        this.listaEvacuaciones = new ArrayList<Evacuacion>();
    }

    // Método encargado de añadir una nueva evacuación a la cola y ordenarla por prioridad
    public void agregarEvacuacion(Evacuacion nuevaEvacuacion) {
        // Añade la nueva evacuación a la lista
        listaEvacuaciones.add(nuevaEvacuacion);
        // Realiza ordenamiento por burbuja para mantener la cola ordenada por nivel de prioridad descendente
        for (int i = 0; i < listaEvacuaciones.size() - 1; i++) {
            for (int j = i + 1; j < listaEvacuaciones.size(); j++) {
                // Compara el nivel de prioridad e intercambia si es necesario
                if (listaEvacuaciones.get(i).getNivelPrioridad() < listaEvacuaciones.get(j).getNivelPrioridad()) {
                    Evacuacion temp = listaEvacuaciones.get(i);
                    listaEvacuaciones.set(i, listaEvacuaciones.get(j));
                    listaEvacuaciones.set(j, temp);
                }
            }
        }
    }

    // Método encargado de obtener y remover la evacuación con mayor prioridad de la cola
    public Evacuacion obtenerSiguienteEvacuacion(){
        // Verifica si hay evacuaciones en la lista
        if (listaEvacuaciones.size() > 0){
            // Obtiene la primera evacuación (mayor prioridad)
            Evacuacion primera = listaEvacuaciones.get(0);
            // Remueve la evacuación de la lista
            listaEvacuaciones.remove(0);
            // Retorna la evacuación con mayor prioridad
            return primera;
        }
        // Retorna null si no hay evacuaciones
        return null;
    }

    // Método encargado de retornar la lista completa de evacuaciones en la cola
    public List<Evacuacion> getListaEvacuaciones() {
        // Retorna la lista de todas las evacuaciones ordenadas por prioridad
        return listaEvacuaciones;
    }
}