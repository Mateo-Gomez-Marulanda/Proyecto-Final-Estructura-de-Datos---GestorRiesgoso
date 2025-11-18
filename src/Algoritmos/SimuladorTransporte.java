package Algoritmos;

import modelo.*;
import modelo.GrafoDirigido.Nodo;

import java.util.*;

// Clase encargada de simular el transporte de recursos a zonas afectadas
public class SimuladorTransporte {

    private GestionDesastresNaturales gestion;
    private DistributorRecursos distribuidor;
    private List<SimulacionTransporte> simulaciones;

    // Constructor encargado de inicializar el simulador con un gestor de desastres y almacén
    public SimuladorTransporte(GestionDesastresNaturales gestion, AlmacenCentral almacen) {
        // Asigna el gestor de desastres
        this.gestion = gestion;
        // Crea un distribuidor de recursos con el almacén proporcionado
        this.distribuidor = new DistributorRecursos(almacen);
        // Inicializa la lista para almacenar las simulaciones
        this.simulaciones = new ArrayList<>();
    }

    // Método encargado de simular la distribución de todos los tipos de recursos a las zonas afectadas
    public void simularDistribucion(List<Nodo> zonasAfectadas) {
        // Distribuye todos los recursos a las zonas afectadas usando el distribuidor
        List<AsignacionRecursos> asignaciones = distribuidor.distribuirRecursos(
                gestion.getGrafo(),
                zonasAfectadas
        );

        // Crea un nuevo registro de simulación con la fecha actual
        SimulacionTransporte sim = new SimulacionTransporte(
                new Date(),
                zonasAfectadas,
                asignaciones
        );

        // Añade la simulación a la lista de simulaciones realizadas
        simulaciones.add(sim);
    }

    // Método encargado de simular la distribución de un tipo específico de recurso a las zonas afectadas
    public void simularDistribucionEspecifica(List<Nodo> zonasAfectadas, String tipoRecurso) {
        // Distribuye únicamente el tipo de recurso especificado
        List<AsignacionRecursos> asignaciones = distribuidor.distribuirRecursoEspecifico(
                gestion.getGrafo(),
                zonasAfectadas,
                tipoRecurso
        );

        // Crea un nuevo registro de simulación específica con el tipo de recurso
        SimulacionTransporte sim = new SimulacionTransporte(
                new Date(),
                zonasAfectadas,
                asignaciones,
                tipoRecurso
        );

        // Añade la simulación a la lista de simulaciones realizadas
        simulaciones.add(sim);
    }

    // Método encargado de obtener un reporte completo de todas las simulaciones realizadas
    public String obtenerReporteCompleto() {
        // Crea un constructor de cadenas para almacenar el reporte
        StringBuilder sb = new StringBuilder();
        // Añade el encabezado del reporte
        sb.append("\n╔════════════════════════════════════════════════════════╗\n");
        sb.append("║         REPORTE COMPLETO DE SIMULACIONES             ║\n");
        sb.append("╚════════════════════════════════════════════════════════╝\n");

        // Itera en cada simulación almacenada para incluir su información
        for (int i = 0; i < simulaciones.size(); i++) {
            // Añade el número de la simulación
            sb.append("\n--- SIMULACIÓN #").append(i + 1).append(" ---\n");
            // Obtiene el reporte de la simulación actual
            sb.append(simulaciones.get(i).obtenerReporte());
        }

        // Retorna el reporte completo formateado
        return sb.toString();
    }

    // Método encargado de obtener el reporte de la última simulación realizada
    public String obtenerUltimoReporte() {
        // Valida que existan simulaciones registradas
        if (simulaciones.isEmpty()) {
            return "No hay simulaciones registradas";
        }
        // Obtiene y retorna el reporte de la última simulación
        return simulaciones.get(simulaciones.size() - 1).obtenerReporte();
    }

    // Método encargado de obtener estadísticas generales de todas las simulaciones
    public String obtenerEstadisticas() {
        // Crea un constructor de cadenas para las estadísticas
        StringBuilder sb = new StringBuilder();
        // Añade el encabezado de estadísticas
        sb.append("\n╔════════════════════════════════════════════════════════╗\n");
        sb.append("║              ESTADÍSTICAS DE SIMULACIONES             ║\n");
        sb.append("╚════════════════════════════════════════════════════════╝\n");
        // Añade el total de simulaciones ejecutadas
        sb.append("Total de simulaciones: ").append(simulaciones.size()).append("\n");

        // Inicializa acumuladores para las estadísticas totales
        int totalZonasAfectadas = 0;
        int totalAsignaciones = 0;

        // Itera en cada simulación para calcular los totales
        for (SimulacionTransporte sim : simulaciones) {
            // Suma las zonas afectadas de esta simulación
            totalZonasAfectadas += sim.getZonasAfectadas().size();
            // Suma las asignaciones de esta simulación
            totalAsignaciones += sim.getAsignaciones().size();
        }

        // Añade el total de zonas afectadas
        sb.append("Total de zonas afectadas (todas las simulaciones): ").append(totalZonasAfectadas).append("\n");
        // Añade el total de asignaciones
        sb.append("Total de asignaciones (todas las simulaciones): ").append(totalAsignaciones).append("\n");

        // Retorna las estadísticas formateadas
        return sb.toString();
    }

    // Clase interna encargada de registrar los detalles de una simulación de transporte
    public static class SimulacionTransporte {
        private Date fecha;
        private List<Nodo> zonasAfectadas;
        private List<AsignacionRecursos> asignaciones;
        private String tipoRecursoEspecifico;

        // Constructor encargado de inicializar una simulación general
        public SimulacionTransporte(Date fecha, List<Nodo> zonasAfectadas,
                List<AsignacionRecursos> asignaciones) {
            // Asigna la fecha de la simulación
            this.fecha = fecha;
            // Asigna las zonas afectadas
            this.zonasAfectadas = zonasAfectadas;
            // Asigna las asignaciones de recursos
            this.asignaciones = asignaciones;
            // No hay recurso específico en este tipo de simulación
            this.tipoRecursoEspecifico = null;
        }

        // Constructor encargado de inicializar una simulación específica de recurso
        public SimulacionTransporte(Date fecha, List<Nodo> zonasAfectadas,
                List<AsignacionRecursos> asignaciones,
                String tipoRecursoEspecifico) {
            // Asigna la fecha de la simulación
            this.fecha = fecha;
            // Asigna las zonas afectadas
            this.zonasAfectadas = zonasAfectadas;
            // Asigna las asignaciones de recursos
            this.asignaciones = asignaciones;
            // Almacena el tipo de recurso específico distribuido
            this.tipoRecursoEspecifico = tipoRecursoEspecifico;
        }

        // Método encargado de retornar la fecha de la simulación
        public Date getFecha() {
            return fecha;
        }

        // Método encargado de retornar la lista de zonas afectadas en la simulación
        public List<Nodo> getZonasAfectadas() {
            return zonasAfectadas;
        }

        // Método encargado de retornar la lista de asignaciones de recursos
        public List<AsignacionRecursos> getAsignaciones() {
            return asignaciones;
        }

        // Método encargado de generar un reporte detallado de la simulación
        public String obtenerReporte() {
            // Crea un constructor de cadenas para el reporte
            StringBuilder sb = new StringBuilder();
            // Añade la fecha de la simulación
            sb.append("Fecha: ").append(fecha).append("\n");
            // Si fue una distribución específica, añade el tipo de recurso
            if (tipoRecursoEspecifico != null) {
                sb.append("Distribución específica de: ").append(tipoRecursoEspecifico).append("\n");
            }
            // Añade el número de zonas afectadas
            sb.append("Zonas afectadas: ").append(zonasAfectadas.size()).append("\n");
            // Añade el número de asignaciones realizadas
            sb.append("Asignaciones realizadas: ").append(asignaciones.size()).append("\n\n");

            // Itera en cada asignación para agregar sus detalles al reporte
            for (AsignacionRecursos asignacion : asignaciones) {
                // Convierte la asignación a String y la añade al reporte
                sb.append(asignacion.toString()).append("\n");
            }

            // Retorna el reporte completo
            return sb.toString();
        }
    }
}