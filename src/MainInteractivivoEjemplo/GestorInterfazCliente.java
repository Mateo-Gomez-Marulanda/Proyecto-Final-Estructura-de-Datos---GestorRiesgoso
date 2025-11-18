package MainInteractivivoEjemplo;
import javax.swing.*;

import java.awt.*;
import java.util.List;
import Algoritmos.DistributorRecursos;
import modelo.GestionDesastresNaturales;
import modelo.GrafoDirigido.Nodo;
import modelo.AlmacenCentral;
import modelo.AsignacionRecursos;
import modelo.Recursos.*;

/**
 * GestorInterfazCliente.java
 * Interface for clients/operators to execute resource distribution
 */
public class GestorInterfazCliente {
    
    private GestionDesastresNaturales gestion;
    private AlmacenCentral almacen;
    private JFrame frameCliente;
    private JPanel panelPrincipal;
    private JTextArea areaInfo;
    private JList<String> listZonas;
    private JList<String> listRecursos;
    private DistributorRecursos distribuidor;

    public GestorInterfazCliente(GestionDesastresNaturales gestion, AlmacenCentral almacen) {
        this.gestion = gestion;
        this.almacen = almacen;
        this.distribuidor = new DistributorRecursos(almacen);
        crearInterfaz();
    }

    private void crearInterfaz() {
        frameCliente = new JFrame("Interfaz Cliente - Distribución de Recursos");
        frameCliente.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frameCliente.setSize(1100, 750);
        frameCliente.setLocationRelativeTo(null);

        panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel izquierdo con listas
        JPanel panelIzquierdo = crearPanelIzquierdo();

        // Panel central con información
        JPanel panelCentral = crearPanelCentral();

        // Panel inferior con botones
        JPanel panelBotones = crearPanelBotones();

        panelPrincipal.add(panelIzquierdo, BorderLayout.WEST);
        panelPrincipal.add(panelCentral, BorderLayout.CENTER);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        frameCliente.add(panelPrincipal);
        actualizarInfo();
    }

    private JPanel crearPanelIzquierdo() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(5, 5));
        panel.setPreferredSize(new Dimension(250, 0));

        // Zonas
        JPanel panelZonas = new JPanel();
        panelZonas.setLayout(new BorderLayout());
        panelZonas.setBorder(BorderFactory.createTitledBorder("Zonas Afectadas"));
        
        listZonas = new JList<>();
        actualizarListaZonas();
        JScrollPane scrollZonas = new JScrollPane(listZonas);
        panelZonas.add(scrollZonas, BorderLayout.CENTER);

        // Recursos
        JPanel panelRecursos = new JPanel();
        panelRecursos.setLayout(new BorderLayout());
        panelRecursos.setBorder(BorderFactory.createTitledBorder("Recursos Disponibles"));
        
        listRecursos = new JList<>();
        actualizarListaRecursos();
        JScrollPane scrollRecursos = new JScrollPane(listRecursos);
        panelRecursos.add(scrollRecursos, BorderLayout.CENTER);

        panel.add(panelZonas, BorderLayout.NORTH);
        panel.add(panelRecursos, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());

        areaInfo = new JTextArea();
        areaInfo.setEditable(false);
        areaInfo.setFont(new Font("Courier New", Font.PLAIN, 11));
        areaInfo.setLineWrap(true);
        areaInfo.setWrapStyleWord(true);

        JScrollPane scrollInfo = new JScrollPane(areaInfo);
        scrollInfo.setBorder(BorderFactory.createTitledBorder("Información del Sistema"));

        panel.add(scrollInfo, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnVisualizar = new JButton("Visualizar Grafo");
        btnVisualizar.addActionListener(e -> {
            new VisualizadorGrafo(gestion.getGrafo());
        });

        JButton btnDistribuirTodo = new JButton("Distribuir Todos los Recursos");
        btnDistribuirTodo.addActionListener(e -> ejecutarDistribucionCompleta());

        JButton btnDistribuirEspecifico = new JButton("Distribuir Recurso Específico");
        btnDistribuirEspecifico.addActionListener(e -> ejecutarDistribucionEspecifica());

        JButton btnVerReporte = new JButton("Ver Reporte de Distribución");
        btnVerReporte.addActionListener(e -> mostrarReporte());

        JButton btnVolver = new JButton("Volver");
        btnVolver.addActionListener(e -> {
            frameCliente.dispose();
            GestorInterfazAdministrador admin = new GestorInterfazAdministrador(gestion, almacen);
            admin.mostrar();
        });

        JButton btnSalir = new JButton("Salir");
        btnSalir.addActionListener(e -> System.exit(0));

        panel.add(btnVisualizar);
        panel.add(btnDistribuirTodo);
        panel.add(btnDistribuirEspecifico);
        panel.add(btnVerReporte);
        panel.add(btnVolver);
        panel.add(btnSalir);

        return panel;
    }

    private void ejecutarDistribucionCompleta() {
        if (gestion.getGrafo().getListaNodos().size() < 2) {
            JOptionPane.showMessageDialog(frameCliente, 
                "Se necesitan al menos 2 zonas para distribuir.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (almacen.getInventario().getListaRecursos().isEmpty()) {
            JOptionPane.showMessageDialog(frameCliente, 
                "No hay recursos disponibles para distribuir.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Get all nodes except the central warehouse - CREAR UNA COPIA para no modificar la lista original
            List<Nodo> zonasAfectadas = new java.util.ArrayList<>(gestion.getGrafo().getListaNodos());
            zonasAfectadas.remove(almacen.getUbicacion());

            if (zonasAfectadas.isEmpty()) {
                JOptionPane.showMessageDialog(frameCliente, 
                    "No hay zonas afectadas para distribuir.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<AsignacionRecursos> asignaciones = distribuidor.distribuirRecursos(
                gestion.getGrafo(), 
                zonasAfectadas
            );

            String mensaje = "Distribucion completada!\n";
            mensaje += "Asignaciones realizadas: " + asignaciones.size();

            JOptionPane.showMessageDialog(frameCliente, mensaje, "Exito", JOptionPane.INFORMATION_MESSAGE);
            actualizarInfo();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(frameCliente, 
                "Error de validación: " + ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frameCliente, 
                "Error durante la distribución: " + ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ejecutarDistribucionEspecifica() {
        if (listRecursos.getSelectedValue() == null) {
            JOptionPane.showMessageDialog(frameCliente, 
                "Seleccione un recurso para distribuir.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String recursoSeleccionado = listRecursos.getSelectedValue();
        String tipoRecurso = recursoSeleccionado.split(":")[0].trim();

        try {
            // CREAR UNA COPIA para no modificar la lista original del grafo
            List<Nodo> zonasAfectadas = new java.util.ArrayList<>(gestion.getGrafo().getListaNodos());
            zonasAfectadas.remove(almacen.getUbicacion());

            if (zonasAfectadas.isEmpty()) {
                JOptionPane.showMessageDialog(frameCliente, 
                    "No hay zonas afectadas para distribuir.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<AsignacionRecursos> asignaciones = distribuidor.distribuirRecursoEspecifico(
                gestion.getGrafo(), 
                zonasAfectadas, 
                tipoRecurso
            );

            String mensaje = "Distribucion de '" + tipoRecurso + "' completada!\n";
            mensaje += "Asignaciones realizadas: " + asignaciones.size();

            JOptionPane.showMessageDialog(frameCliente, mensaje, "Exito", JOptionPane.INFORMATION_MESSAGE);
            actualizarInfo();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(frameCliente, 
                "Error de validación: " + ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frameCliente, 
                "Error durante la distribución: " + ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarReporte() {
        String reporte = distribuidor.generarReporte();

        JDialog dialogReporte = new JDialog(frameCliente, "Reporte de Distribución", true);
        dialogReporte.setSize(600, 500);
        dialogReporte.setLocationRelativeTo(frameCliente);

        JTextArea areaReporte = new JTextArea(reporte);
        areaReporte.setEditable(false);
        areaReporte.setFont(new Font("Courier New", Font.PLAIN, 10));

        JScrollPane scrollReporte = new JScrollPane(areaReporte);

        dialogReporte.add(scrollReporte);
        dialogReporte.setVisible(true);
    }

    private void actualizarListaZonas() {
        DefaultListModel<String> modelZonas = new DefaultListModel<>();
        for (Nodo nodo : gestion.getGrafo().getListaNodos()) {
            if (!nodo.equals(almacen.getUbicacion())) {
                modelZonas.addElement(nodo.getNombreZona() + " (Riesgo: " + nodo.getNivelRiesgo() + ")");
            }
        }
        listZonas.setModel(modelZonas);
    }

    private void actualizarListaRecursos() {
        DefaultListModel<String> modelRecursos = new DefaultListModel<>();
        for (String tipo : almacen.getInventario().getListaRecursos().keySet()) {
            Recurso r = almacen.getInventario().getListaRecursos().get(tipo);
            modelRecursos.addElement(tipo + ": " + r.getCantidad() + " unidades");
        }
        listRecursos.setModel(modelRecursos);
    }

    private void actualizarInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== INFORMACIÓN DE DISTRIBUCIÓN ===\n\n");

        sb.append("Almacén Central: ").append(almacen.getNombre()).append("\n");
        sb.append("Ubicación: ").append(almacen.getUbicacion().getNombreZona()).append("\n\n");

        sb.append("--- ZONAS AFECTADAS ---\n");
        // CREAR UNA COPIA para no modificar la lista original
        List<Nodo> zonasAfectadas = new java.util.ArrayList<>(gestion.getGrafo().getListaNodos());
        zonasAfectadas.remove(almacen.getUbicacion());
        
        if (zonasAfectadas.isEmpty()) {
            sb.append("No hay zonas afectadas registradas.\n");
        } else {
            for (Nodo zona : zonasAfectadas) {
                sb.append("• ").append(zona.getNombreZona())
                  .append(" - Riesgo: ").append(zona.getNivelRiesgo()).append("\n");
            }
        }

        sb.append("\n--- RECURSOS DISPONIBLES ---\n");
        if (almacen.getInventario().getListaRecursos().isEmpty()) {
            sb.append("Sin recursos en el almacén.\n");
        } else {
            for (String tipo : almacen.getInventario().getListaRecursos().keySet()) {
                Recurso r = almacen.getInventario().getListaRecursos().get(tipo);
                sb.append("• ").append(tipo).append(": ").append(r.getCantidad()).append(" unidades\n");
            }
        }

        sb.append("\n--- RUTAS DISPONIBLES ---\n");
        if (gestion.getGrafo().getListaRutas().isEmpty()) {
            sb.append("Sin rutas registradas.\n");
        } else {
            for (modelo.GrafoDirigido.Ruta ruta : gestion.getGrafo().getListaRutas()) {
                sb.append("• ").append(ruta.getNodoOrigen().getNombreZona())
                  .append(" → ").append(ruta.getNodoDestino().getNombreZona())
                  .append(" (").append(String.format("%.1f", ruta.getDistancia())).append(" km)\n");
            }
        }

        areaInfo.setText(sb.toString());

        actualizarListaZonas();
        actualizarListaRecursos();
    }

    public void mostrar() {
        frameCliente.setVisible(true);
    }
}
