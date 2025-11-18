package Algoritmos;

import modelo.GrafoDirigido.GrafoDirigido;
import modelo.GrafoDirigido.ResultadoRuta;
import modelo.GrafoDirigido.Nodo;
import modelo.AlmacenCentral;
import modelo.AsignacionRecursos;

import java.util.*;
import modelo.Recursos.Recurso;

public class DistributorRecursos {
    
    private AlmacenCentral almacen;
    private PlanDijkstra planDijkstra;
    private List<AsignacionRecursos> asignaciones;

    // Constructor encargado de inicializar el distribuidor con un almacén central
    public DistributorRecursos(AlmacenCentral almacen) {
        this.almacen = almacen;
        // Inicializa el planificador de rutas con Dijkstra
        this.planDijkstra = new PlanDijkstra();
        // Crea una lista para almacenar las asignaciones de recursos
        this.asignaciones = new ArrayList<>();
    }

    // Método encargado de distribuir todos los tipos de recursos a las zonas afectadas de forma proporcional según su riesgo
    public List<AsignacionRecursos> distribuirRecursos(GrafoDirigido grafo, List<Nodo> zonasAfectadas) {
        // Limpia las asignaciones anteriores
        asignaciones.clear();

        // Calcula el riesgo total sumando los niveles de riesgo de todas las zonas
        int riesgoTotal = 0;
        for (Nodo zona : zonasAfectadas) {
            riesgoTotal += zona.getNivelRiesgo();
        }

        // Valida que exista riesgo total
        if (riesgoTotal == 0) {
            System.out.println("Error: Riesgo total es 0");
            return asignaciones;
        }

        // Ordena las zonas por nivel de riesgo de mayor a menor
        List<Nodo> zonasOrdenadas = new ArrayList<>(zonasAfectadas);
        zonasOrdenadas.sort((z1, z2) -> Integer.compare(z2.getNivelRiesgo(), z1.getNivelRiesgo()));

        // Obtiene todos los tipos de recursos disponibles en el almacén
        Map<String, Recurso> recursosAlmacen = almacen.getInventario().getListaRecursos();

        // Itera en cada zona ordenada para distribuir recursos
        for (Nodo zona : zonasOrdenadas) {
            // Calcula la ruta más corta desde el almacén hasta la zona usando Dijkstra
            ResultadoRuta ruta = planDijkstra.calcularRutaDijkstra(grafo, almacen.getUbicacion(), zona);

            // Valida que exista una ruta disponible a la zona
            if (ruta == null) {
                System.out.println("Advertencia: No hay ruta a " + zona.getNombreZona());
                continue;
            }

            // Crea un nuevo registro de asignación para esta zona
            AsignacionRecursos asignacion = new AsignacionRecursos(zona, ruta);

            // Calcula la proporción de recursos que le corresponde a esta zona
            double proporcion = (double) zona.getNivelRiesgo() / riesgoTotal;

            // Itera en cada tipo de recurso disponible para distribuirlo
            for (Map.Entry<String, Recurso> entry : recursosAlmacen.entrySet()) {
                String tipoRecurso = entry.getKey();
                int cantidadDisponible = entry.getValue().getCantidad();

                // Calcula la cantidad a asignar multiplicando por la proporción
                int cantidadAsignada = (int) Math.round(cantidadDisponible * proporcion);

                // Valida que la cantidad sea mayor que cero para asignar
                if (cantidadAsignada > 0) {
                    // Asigna el recurso a la zona
                    asignacion.asignarRecurso(tipoRecurso, cantidadAsignada);
                    // Actualiza el inventario del almacén restando los recursos
                    almacen.restarRecurso(tipoRecurso, cantidadAsignada);
                }
            }

            // Añade la asignación a la lista de asignaciones realizadas
            asignaciones.add(asignacion);
        }

        return asignaciones;
    }

    // Método encargado de distribuir un tipo específico de recurso a las zonas afectadas de forma proporcional
    public List<AsignacionRecursos> distribuirRecursoEspecifico(
            GrafoDirigido grafo, 
            List<Nodo> zonasAfectadas, 
            String tipoRecurso) {
        
        // Limpia las asignaciones anteriores
        asignaciones.clear();

        // Obtiene la cantidad total disponible del recurso específico
        int cantidadTotal = almacen.obtenerCantidadRecurso(tipoRecurso);
        // Valida que exista cantidad disponible del recurso
        if (cantidadTotal == 0) {
            System.out.println("Error: No hay " + tipoRecurso + " disponible en el almacén");
            return asignaciones;
        }

        // Calcula el riesgo total de todas las zonas
        int riesgoTotal = 0;
        for (Nodo zona : zonasAfectadas) {
            riesgoTotal += zona.getNivelRiesgo();
        }

        // Ordena las zonas por nivel de riesgo de mayor a menor
        List<Nodo> zonasOrdenadas = new ArrayList<>(zonasAfectadas);
        zonasOrdenadas.sort((z1, z2) -> Integer.compare(z2.getNivelRiesgo(), z1.getNivelRiesgo()));

        // Itera en cada zona para distribuir el recurso específico
        for (Nodo zona : zonasOrdenadas) {
            // Calcula la ruta más corta desde el almacén hasta la zona
            ResultadoRuta ruta = planDijkstra.calcularRutaDijkstra(grafo, almacen.getUbicacion(), zona);

            // Valida que exista una ruta disponible
            if (ruta == null) {
                continue;
            }

            // Crea un nuevo registro de asignación para esta zona
            AsignacionRecursos asignacion = new AsignacionRecursos(zona, ruta);

            // Calcula la proporción de recurso para esta zona basada en su riesgo
            double proporcion = (double) zona.getNivelRiesgo() / riesgoTotal;
            // Calcula la cantidad específica del recurso a asignar
            int cantidadAsignada = (int) Math.round(cantidadTotal * proporcion);

            // Valida que la cantidad sea mayor que cero
            if (cantidadAsignada > 0) {
                // Asigna el recurso a la zona
                asignacion.asignarRecurso(tipoRecurso, cantidadAsignada);
                // Actualiza el inventario del almacén
                almacen.restarRecurso(tipoRecurso, cantidadAsignada);
            }

            // Añade la asignación a la lista de asignaciones realizadas
            asignaciones.add(asignacion);
        }

        return asignaciones;
    }

    // Método encargado de retornar todas las asignaciones de recursos realizadas
    public List<AsignacionRecursos> getAsignaciones() {
        return asignaciones;
    }

    // Método encargado de generar un reporte completo de todas las distribuciones realizadas
    public String generarReporte() {
        // Crea un constructor de cadenas para almacenar el reporte
        StringBuilder sb = new StringBuilder();
        // Añade el encabezado del reporte
        sb.append("=== REPORTE DE DISTRIBUCIÓN DE RECURSOS ===\n");
        // Añade el nombre del almacén central
        sb.append("Almacén Central: ").append(almacen.getNombre()).append("\n");
        // Añade la ubicación del almacén
        sb.append("Ubicación: ").append(almacen.getUbicacion().getNombreZona()).append("\n");
        // Añade el total de asignaciones realizadas
        sb.append("Total de asignaciones: ").append(asignaciones.size()).append("\n");

        // Itera en cada asignación para agregar su información al reporte
        for (AsignacionRecursos asignacion : asignaciones) {
            // Convierte cada asignación a String y la añade al reporte
            sb.append(asignacion.toString());
        }

        // Añade el cierre del reporte
        sb.append("\n=== FIN DEL REPORTE ===\n");
        // Retorna el reporte completo formateado
        return sb.toString();
    }
}
