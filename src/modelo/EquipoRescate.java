package modelo;

// Clase encargada de representar un equipo de rescate con su tipo y ubicación actual
public class EquipoRescate {

    private String tipo;
    private String ubicacion;

    public EquipoRescate(String tipo, String ubicacion) {
        this.tipo = tipo;
        this.ubicacion = ubicacion;
    }

    // Método encargado de retornar el tipo de equipo de rescate
    public String getTipo() {
        // Retorna la clasificación del equipo (ambulancia, cuerpo de bomberos, etc.)
        return tipo;
    }

    // Método encargado de retornar la ubicación actual del equipo de rescate
    public String getUbicacion() {
        // Retorna la zona o ubicación donde se encuentra desplegado el equipo
        return ubicacion;
    }

    // Método encargado de actualizar la ubicación del equipo de rescate
    public void setUbicacion(String ubicacion) {
        // Actualiza la ubicación del equipo a una nueva posición
        this.ubicacion = ubicacion;
    }   
}
