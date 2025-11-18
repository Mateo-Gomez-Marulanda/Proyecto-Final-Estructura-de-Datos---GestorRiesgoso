package modelo;
import java.util.Map;

import modelo.GrafoDirigido.ResultadoRuta;
import modelo.GrafoDirigido.Nodo;

import java.util.HashMap;

// Clase encargada de registrar y gestionar la asignación de recursos a una zona específica afectada
public class AsignacionRecursos {
    
    private Nodo zonaDestino;
    private Map<String, Integer> recursosAsignados;
    private double distancia;
    private ResultadoRuta ruta;

    // Constructor encargado de inicializar una asignación de recursos con una zona destino y su ruta
    public AsignacionRecursos(Nodo zonaDestino, ResultadoRuta ruta) {
        // Asigna la zona destino donde se enviarán los recursos
        this.zonaDestino = zonaDestino;
        // Asigna la ruta calculada para llegar a la zona
        this.ruta = ruta;
        // Extrae y asigna la distancia total de la ruta calculada
        this.distancia = ruta.getDistanciaTotal();
        // Inicializa el mapa vacío para almacenar los recursos asignados por tipo
        this.recursosAsignados = new HashMap<>();
    }

    // Método encargado de retornar la zona destino donde se asignan los recursos
    public Nodo getZonaDestino() {
        return zonaDestino;
    }

    // Método encargado de retornar el mapa completo de recursos asignados por tipo
    public Map<String, Integer> getRecursosAsignados() {
        return recursosAsignados;
    }

    // Método encargado de asignar una cantidad específica de un tipo de recurso a la zona
    public void asignarRecurso(String tipo, int cantidad) {
        // Añade o actualiza la cantidad del recurso en el mapa de asignaciones
        recursosAsignados.put(tipo, cantidad);
    }

    // Método encargado de retornar la distancia total desde el almacén a la zona destino
    public double getDistancia() {
        return distancia;
    }

    // Método encargado de retornar la ruta completa calculada hacia la zona destino
    public ResultadoRuta getRuta() {
        return ruta;
    }

    // Método encargado de retornar la cantidad de un tipo específico de recurso asignado
    public int getRecursoAsignado(String tipo) {
        // Retorna la cantidad del recurso o 0 si no existe en la asignación
        return recursosAsignados.getOrDefault(tipo, 0);
    }

    // Método encargado de generar una representación textual formateada de la asignación de recursos
    @Override
    public String toString() {
        // Crea un constructor de cadenas para almacenar la información formateada
        StringBuilder sb = new StringBuilder();
        // Añade el nombre de la zona destino como encabezado
        sb.append("\n--- Asignación a Zona: ").append(zonaDestino.getNombreZona()).append(" ---");
        // Añade el nivel de riesgo de la zona
        sb.append("\nNivel de Riesgo: ").append(zonaDestino.getNivelRiesgo());
        // Añade la distancia total en kilómetros
        sb.append("\nDistancia: ").append(distancia).append(" km");
        // Añade el encabezado de la sección de recursos
        sb.append("\nRecursos Asignados:");
        // Itera en cada tipo de recurso y su cantidad asignada
        for (Map.Entry<String, Integer> entry : recursosAsignados.entrySet()) {
            // Añade el nombre del recurso y su cantidad
            sb.append("\n  - ").append(entry.getKey()).append(": ").append(entry.getValue());
        }
        // Retorna la cadena completa formateada
        return sb.toString();
    }
}
