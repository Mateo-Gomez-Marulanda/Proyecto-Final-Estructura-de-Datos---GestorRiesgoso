package modelo;

// Clase encargada de representar una solicitud de evacuación con cantidad de personas y nivel de prioridad
public class Evacuacion {

    private int cantidadPersonas;
    private int nivelPrioridad;

    private Evacuacion(int cantidadPersonas, int nivelPrioridad) {
        this.cantidadPersonas = cantidadPersonas;
        this.nivelPrioridad = nivelPrioridad;
    }

    // Método encargado de retornar la cantidad de personas a evacuar
    public int getCantidadPersonas() {
        // Retorna el número total de personas en esta evacuación
        return cantidadPersonas;
    }

    // Método encargado de retornar el nivel de prioridad de la evacuación
    public int getNivelPrioridad() {
        // Retorna un valor numérico que indica la urgencia de la evacuación
        return nivelPrioridad;
    }
    
}
