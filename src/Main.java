import modelo.*;
import modelo.GrafoDirigido.GrafoDirigido;
import modelo.GrafoDirigido.ResultadoRuta;
import modelo.GrafoDirigido.*;
import Algoritmos.*;
import java.util.*;
import modelo.Recursos.*;
public class Main {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║    SISTEMA DE GESTIÓN DE DESASTRES NATURALES         ║");
        System.out.println("║    Distribución de Recursos con Algoritmo Dijkstra   ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝\n");

        // ====== CREAR ZONAS (NODOS DEL GRAFO) ======
        System.out.println("--- CREANDO ZONAS AFECTADAS ---");
        Nodo almacenCentral = new Nodo("Almacén Central", 0);
        Nodo zona1 = new Nodo("Zona 1 - Hospital", 9);
        Nodo zona2 = new Nodo("Zona 2 - Residencial", 7);
        Nodo zona3 = new Nodo("Zona 3 - Industrial", 5);
        Nodo zona4 = new Nodo("Zona 4 - Escuelas", 8);
        Nodo zona5 = new Nodo("Zona 5 - Centro Comercial", 6);

        System.out.println("✓ Zona 1 - Hospital (Riesgo: 9)");
        System.out.println("✓ Zona 2 - Residencial (Riesgo: 7)");
        System.out.println("✓ Zona 3 - Industrial (Riesgo: 5)");
        System.out.println("✓ Zona 4 - Escuelas (Riesgo: 8)");
        System.out.println("✓ Zona 5 - Centro Comercial (Riesgo: 6)");
        System.out.println("✓ Almacén Central (Riesgo: 0)\n");

        // ====== CREAR GRAFO Y AGREGAR NODOS ======
        System.out.println("--- CREANDO GRAFO ---");
        GrafoDirigido grafo = new GrafoDirigido();
        grafo.agregarNodo(almacenCentral);
        grafo.agregarNodo(zona1);
        grafo.agregarNodo(zona2);
        grafo.agregarNodo(zona3);
        grafo.agregarNodo(zona4);
        grafo.agregarNodo(zona5);
        System.out.println("✓ Grafo creado con 6 zonas\n");

        // ====== CREAR RUTAS ENTRE ZONAS ======
        System.out.println("--- CREANDO RUTAS ENTRE ZONAS ---");
        grafo.agregarRuta(almacenCentral, zona1, 25.0);
        grafo.agregarRuta(almacenCentral, zona2, 15.0);
        grafo.agregarRuta(zona2, zona3, 20.0);
        grafo.agregarRuta(zona2, zona4, 18.0);
        grafo.agregarRuta(zona3, zona5, 12.0);
        grafo.agregarRuta(zona1, zona4, 22.0);

        System.out.println("✓ Almacén Central → Zona 1: 25 km");
        System.out.println("✓ Almacén Central → Zona 2: 15 km");
        System.out.println("✓ Zona 2 → Zona 3: 20 km");
        System.out.println("✓ Zona 2 → Zona 4: 18 km");
        System.out.println("✓ Zona 3 → Zona 5: 12 km");
        System.out.println("✓ Zona 1 → Zona 4: 22 km\n");

        // ====== CREAR ALMACÉN CENTRAL CON RECURSOS ======
        System.out.println("--- CONFIGURANDO ALMACÉN CENTRAL ---");
        AlmacenCentral almacen = new AlmacenCentral("Almacén Principal", almacenCentral);
        almacen.agregarRecurso(new Recurso("Medicinas", 1000));
        almacen.agregarRecurso(new Recurso("Alimentos", 2000));
        almacen.agregarRecurso(new Recurso("Agua", 1500));
        almacen.agregarRecurso(new Recurso("Tiendas de campaña", 500));

        System.out.println("✓ Almacén cargado con recursos:");
        System.out.println("  - Medicinas: 1000 unidades");
        System.out.println("  - Alimentos: 2000 unidades");
        System.out.println("  - Agua: 1500 unidades");
        System.out.println("  - Tiendas de campaña: 500 unidades\n");

        // ====== CREAR GESTOR DE DESASTRES ======
        System.out.println("--- INICIALIZANDO SISTEMA DE GESTIÓN ---");
        GestionDesastresNaturales gestion = new GestionDesastresNaturales();
        gestion.agregarNodo(almacenCentral);
        gestion.agregarNodo(zona1);
        gestion.agregarNodo(zona2);
        gestion.agregarNodo(zona3);
        gestion.agregarNodo(zona4);
        gestion.agregarNodo(zona5);

        gestion.agregarRuta(almacenCentral, zona1, 25.0);
        gestion.agregarRuta(almacenCentral, zona2, 15.0);
        gestion.agregarRuta(zona2, zona3, 20.0);
        gestion.agregarRuta(zona2, zona4, 18.0);
        gestion.agregarRuta(zona3, zona5, 12.0);
        gestion.agregarRuta(zona1, zona4, 22.0);
        System.out.println("✓ Sistema de gestión inicializado\n");

        // ====== CREAR SIMULADOR ======
        System.out.println("--- CREANDO SIMULADOR DE TRANSPORTE ---");
        SimuladorTransporte simulador = new SimuladorTransporte(gestion, almacen);
        System.out.println("✓ Simulador creado\n");

        // ====== LISTAR ZONAS AFECTADAS ======
        List<Nodo> zonasAfectadas = new ArrayList<>();
        zonasAfectadas.add(zona1);
        zonasAfectadas.add(zona2);
        zonasAfectadas.add(zona3);
        zonasAfectadas.add(zona4);
        zonasAfectadas.add(zona5);

        System.out.println("--- ZONAS AFECTADAS ---");
        for (Nodo zona : zonasAfectadas) {
            System.out.println("• " + zona.getNombreZona() + " (Nivel de Riesgo: " + zona.getNivelRiesgo() + ")");
        }
        System.out.println();

        // ====== EJECUTAR SIMULACIÓN ======
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║         INICIANDO DISTRIBUCIÓN DE RECURSOS           ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝\n");

        simulador.simularDistribucion(zonasAfectadas);

        // ====== MOSTRAR REPORTES ======
        System.out.println(simulador.obtenerUltimoReporte());

        // ====== MOSTRAR ESTADÍSTICAS ======
        System.out.println(simulador.obtenerEstadisticas());

        // ====== PRUEBA DE DIJKSTRA (Rutas específicas) ======
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║     PRUEBAS DE RUTAS MÁS CORTAS (ALGORITMO DIJKSTRA)  ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝\n");

        PlanDijkstra dijkstra = new PlanDijkstra();

        // Calcular rutas desde el almacén a cada zona
        Map<Nodo, ResultadoRuta> rutas = dijkstra.calcularRutasDesdeOrigen(grafo, almacenCentral);

        for (Map.Entry<Nodo, ResultadoRuta> entry : rutas.entrySet()) {
            System.out.println("--- Ruta al: " + entry.getKey().getNombreZona() + " ---");
            System.out.println(entry.getValue().toString());
            System.out.println();
        }

        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║              FIN DE LA SIMULACIÓN                    ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
    }
}
