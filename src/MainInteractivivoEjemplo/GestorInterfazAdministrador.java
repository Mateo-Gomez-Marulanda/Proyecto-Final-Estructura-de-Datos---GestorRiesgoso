package MainInteractivivoEjemplo;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.*;
import Algoritmos.PlanDijkstra;
import modelo.GestionDesastresNaturales;
import modelo.GrafoDirigido.Nodo;
import modelo.GrafoDirigido.ResultadoRuta;
import modelo.AlmacenCentral;
import modelo.Recursos.*;

/**
 * GestorInterfazAdministrador.java
 * Interfaz para administradores gestionar zonas, rutas y recursos
 */
public class GestorInterfazAdministrador {
    
    private GestionDesastresNaturales gestion;
    private AlmacenCentral almacen;
    private JFrame frameAdmin;
    private JPanel panelPrincipal;
    private JTextArea areaInfo;
    private JComboBox<String> comboZonas;
    private JComboBox<String> comboDestino;
    
    // Cache para rutas más cortas - se invalida cuando cambian nodos/rutas
    private Map<Nodo, ResultadoRuta> cacheRutasCortas;
    private int ultimaCountZonas = -1;
    private int ultimaCountRutas = -1;

    public GestorInterfazAdministrador(GestionDesastresNaturales gestion, AlmacenCentral almacen) {
        this.gestion = gestion;
        this.almacen = almacen;
        this.cacheRutasCortas = new HashMap<>();
        crearInterfaz();
    }

    private void crearInterfaz() {
        frameAdmin = new JFrame("Interfaz Administrador - Gestión de Desastres");
        frameAdmin.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frameAdmin.setSize(1200, 800);
        frameAdmin.setLocationRelativeTo(null);

        panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel superior con opciones - usando BoxLayout para mejor distribución
        JPanel panelOpciones = new JPanel();
        panelOpciones.setLayout(new BoxLayout(panelOpciones, BoxLayout.Y_AXIS));

        // Panel de zonas
        JPanel panelZonas = crearPanelZonas();
        panelOpciones.add(panelZonas);

        // Panel de rutas y recursos
        JPanel panelRutasRecursos = crearPanelRutasRecursos();
        panelOpciones.add(panelRutasRecursos);

        // Panel central con información
        JPanel panelCentral = new JPanel();
        panelCentral.setLayout(new BorderLayout());
        areaInfo = new JTextArea();
        areaInfo.setEditable(false);
        areaInfo.setFont(new Font("Courier New", Font.PLAIN, 11));
        JScrollPane scrollInfo = new JScrollPane(areaInfo);
        panelCentral.add(new JLabel("Estado del Sistema:"), BorderLayout.NORTH);
        panelCentral.add(scrollInfo, BorderLayout.CENTER);

        // Panel inferior con botones de acción
        JPanel panelBotones = crearPanelBotones();

        panelPrincipal.add(panelOpciones, BorderLayout.NORTH);
        panelPrincipal.add(panelCentral, BorderLayout.CENTER);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        frameAdmin.add(panelPrincipal);
        actualizarInfo();
    }

    private JPanel crearPanelZonas() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Gestion de Zonas"));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));

        JLabel labelNombre = new JLabel("Nombre de Zona:");
        JTextField textNombre = new JTextField(15);

        JLabel labelRiesgo = new JLabel("Nivel de Riesgo (1-10):");
        JSpinner spinnerRiesgo = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        
        // Configurar editor personalizado para validar entrada manual
        JSpinner.NumberEditor editorRiesgo = new JSpinner.NumberEditor(spinnerRiesgo, "#");
        spinnerRiesgo.setEditor(editorRiesgo);
        
        // Agregar DocumentListener para validar mientras se escribe
        editorRiesgo.getTextField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                validarNivelRiesgoSpinner(editorRiesgo, spinnerRiesgo, frameAdmin);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                validarNivelRiesgoSpinner(editorRiesgo, spinnerRiesgo, frameAdmin);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                validarNivelRiesgoSpinner(editorRiesgo, spinnerRiesgo, frameAdmin);
            }
        });

        JButton btnAgregarZona = new JButton("Agregar Zona");
        btnAgregarZona.addActionListener(e -> {
            String nombre = textNombre.getText().trim();
            int riesgo = (int) spinnerRiesgo.getValue();

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(frameAdmin, "Por favor ingrese un nombre de zona.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validación del nivel de riesgo
            if (riesgo < Nodo.NIVEL_RIESGO_MINIMO || riesgo > Nodo.NIVEL_RIESGO_MAXIMO) {
                JOptionPane.showMessageDialog(frameAdmin, 
                    "ERROR DE VALIDACIÓN\n\n" +
                    "El nivel de riesgo debe estar entre " + Nodo.NIVEL_RIESGO_MINIMO + " y " + Nodo.NIVEL_RIESGO_MAXIMO + ".\n" +
                    "Valor ingresado: " + riesgo + "\n\n" +
                    "Por favor, seleccione un valor válido.", 
                    "Validación de Nivel de Riesgo", JOptionPane.ERROR_MESSAGE);
                spinnerRiesgo.setValue(5); // Restaurar a valor por defecto
                return;
            }

            try {
                Nodo nuevoNodo = new Nodo(nombre, riesgo);
                gestion.agregarNodo(nuevoNodo);
                
                JOptionPane.showMessageDialog(frameAdmin, "Zona '" + nombre + "' agregada exitosamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
                
                textNombre.setText("");
                spinnerRiesgo.setValue(5);
                actualizarComboZonas();
                invalidarCacheRutas();
                actualizarInfo();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(frameAdmin, 
                    "ERROR: " + ex.getMessage(), 
                    "Error de Validación", JOptionPane.ERROR_MESSAGE);
            }
        });

        JLabel labelEliminar = new JLabel("Eliminar Zona:");
        JTextField textEliminar = new JTextField(15);

        JButton btnEliminarZona = new JButton("Eliminar");
        btnEliminarZona.addActionListener(e -> {
            String nombre = textEliminar.getText().trim().toLowerCase();
            
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(frameAdmin, "Ingrese el nombre de la zona a eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Nodo nodoAEliminar = null;
            for (Nodo nodo : gestion.getGrafo().getListaNodos()) {
                if (nodo.getNombreZona().toLowerCase().equals(nombre)) {
                    nodoAEliminar = nodo;
                    break;
                }
            }

            if (nodoAEliminar == null) {
                JOptionPane.showMessageDialog(frameAdmin, "La zona '" + nombre + "' no existe.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            gestion.getGrafo().getListaNodos().remove(nodoAEliminar);
            
            // Eliminar rutas asociadas
            java.util.Iterator<modelo.GrafoDirigido.Ruta> it = gestion.getGrafo().getListaRutas().iterator();
            while (it.hasNext()) {
                modelo.GrafoDirigido.Ruta ruta = it.next();
                if (ruta.getNodoOrigen().equals(nodoAEliminar) || ruta.getNodoDestino().equals(nodoAEliminar)) {
                    it.remove();
                }
            }

            JOptionPane.showMessageDialog(frameAdmin, "Zona '" + nombre + "' eliminada exitosamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            textEliminar.setText("");
            actualizarComboZonas();
            invalidarCacheRutas();
            actualizarInfo();
        });

        panel.add(labelNombre);
        panel.add(textNombre);
        panel.add(labelRiesgo);
        panel.add(spinnerRiesgo);
        panel.add(btnAgregarZona);
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(labelEliminar);
        panel.add(textEliminar);
        panel.add(btnEliminarZona);

        return panel;
    }

    private JPanel crearPanelRutasRecursos() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2, 1, 10, 10));

        // Panel de rutas - aumentado para mejor espacio
        JPanel panelRutas = new JPanel();
        panelRutas.setBorder(BorderFactory.createTitledBorder("Agregar Rutas"));
        panelRutas.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));

        comboZonas = new JComboBox<>();
        actualizarComboZonas();

        comboDestino = new JComboBox<>();

        JLabel labelDistancia = new JLabel("Distancia (km):");
        JTextField textDistancia = new JTextField(12);

        JButton btnAgregarRuta = new JButton("Agregar Ruta");
        btnAgregarRuta.addActionListener(e -> {
            if (comboZonas.getItemCount() == 0 || comboDestino.getItemCount() == 0) {
                JOptionPane.showMessageDialog(frameAdmin, "Debe haber al menos 2 zonas.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                String origen = (String) comboZonas.getSelectedItem();
                String destino = (String) comboDestino.getSelectedItem();
                double distancia = Double.parseDouble(textDistancia.getText());

                Nodo nodoOrigen = buscarNodo(origen);
                Nodo nodoDestino = buscarNodo(destino);

                if (nodoOrigen != null && nodoDestino != null) {
                    gestion.agregarRuta(nodoOrigen, nodoDestino, distancia);
                    JOptionPane.showMessageDialog(frameAdmin, "Ruta agregada exitosamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
                    textDistancia.setText("");
                    invalidarCacheRutas();
                    actualizarInfo();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frameAdmin, "Ingrese una distancia valida.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(frameAdmin, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Action listener para actualizar destinos cuando cambia origen
        comboZonas.addActionListener(e -> {
            comboDestino.removeAllItems();
            for (Nodo nodo : gestion.getGrafo().getListaNodos()) {
                comboDestino.addItem(nodo.getNombreZona());
            }
        });

        panelRutas.add(new JLabel("Origen:"));
        panelRutas.add(comboZonas);
        panelRutas.add(new JLabel("Destino:"));
        panelRutas.add(comboDestino);
        panelRutas.add(labelDistancia);
        panelRutas.add(textDistancia);
        panelRutas.add(btnAgregarRuta);

        // Panel de recursos
        JPanel panelRecursos = new JPanel();
        panelRecursos.setBorder(BorderFactory.createTitledBorder("Agregar/Restock Recursos"));
        panelRecursos.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));

        JLabel labelTipo = new JLabel("Tipo de Recurso:");
        JTextField textTipo = new JTextField(12);

        JLabel labelCantidad = new JLabel("Cantidad (1-9999):");
        JSpinner spinnerCantidad = new JSpinner(new SpinnerNumberModel(10, 1, 9999, 10));
        
        // Configurar editor personalizado para validar entrada manual de cantidad
        JSpinner.NumberEditor editorCantidad = new JSpinner.NumberEditor(spinnerCantidad, "#");
        spinnerCantidad.setEditor(editorCantidad);
        
        // Agregar DocumentListener para validar mientras se escribe
        editorCantidad.getTextField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                validarCantidadSpinner(editorCantidad, spinnerCantidad, frameAdmin);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                validarCantidadSpinner(editorCantidad, spinnerCantidad, frameAdmin);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                validarCantidadSpinner(editorCantidad, spinnerCantidad, frameAdmin);
            }
        });

        JButton btnAgregarRecurso = new JButton("Agregar");
        btnAgregarRecurso.addActionListener(e -> {
            String tipo = textTipo.getText().trim();
            int cantidad = (int) spinnerCantidad.getValue();

            // Validar que el tipo no este vacio
            if (tipo.isEmpty()) {
                JOptionPane.showMessageDialog(frameAdmin, 
                    "Ingrese un tipo de recurso.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Intentar crear el recurso con validaciones
                Recurso recurso = new Recurso(tipo, cantidad);
                
                // Intentar agregarlo al almacen
                almacen.agregarRecurso(recurso);
                
                // Si todo fue exitoso, mostrar mensaje de exito
                JOptionPane.showMessageDialog(frameAdmin, 
                    cantidad + " unidades de '" + tipo.toLowerCase() + "' agregadas exitosamente.", 
                    "Exito", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                textTipo.setText("");
                spinnerCantidad.setValue(10);
                actualizarInfo();
            } catch (IllegalArgumentException ex) {
                // Capturar la excepcion y mostrar el mensaje de error
                JOptionPane.showMessageDialog(frameAdmin, 
                    "ERROR AL AGREGAR RECURSO:\n\n" + ex.getMessage(), 
                    "Error de Validacion", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        panelRecursos.add(labelTipo);
        panelRecursos.add(textTipo);
        panelRecursos.add(labelCantidad);
        panelRecursos.add(spinnerCantidad);
        panelRecursos.add(btnAgregarRecurso);

        panel.add(panelRutas);
        panel.add(panelRecursos);

        return panel;
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnVisualizar = new JButton("Visualizar Grafo");
        btnVisualizar.addActionListener(e -> {
            if (gestion.getGrafo().getListaNodos().isEmpty()) {
                JOptionPane.showMessageDialog(frameAdmin, "Agregue al menos una zona antes de visualizar.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new VisualizadorGrafo(gestion.getGrafo());
        });

        JButton btnInventario = new JButton("Ver Inventario");
        btnInventario.addActionListener(e -> mostrarInventario());

        JButton btnCaminosCortos = new JButton("Ver Caminos Más Cortos");
        btnCaminosCortos.addActionListener(e -> mostrarCaminosMasCortos());

        JButton btnDistribuir = new JButton("Proceder a Distribución");
        btnDistribuir.addActionListener(e -> {
            if (gestion.getGrafo().getListaNodos().size() < 2) {
                JOptionPane.showMessageDialog(frameAdmin, "Necesita al menos 2 zonas.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (almacen.getInventario().getListaRecursos().isEmpty()) {
                JOptionPane.showMessageDialog(frameAdmin, "Agregue recursos al almacén.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            JOptionPane.showMessageDialog(frameAdmin, 
                "Pasando a la interfaz de cliente para ejecutar distribución.", 
                "Información", JOptionPane.INFORMATION_MESSAGE);
            frameAdmin.dispose();
            GestorInterfazCliente cliente = new GestorInterfazCliente(gestion, almacen);
            cliente.mostrar();
        });

        JButton btnCaminoEspecifico = new JButton("Camino a Zona Específica");
        btnCaminoEspecifico.addActionListener(e -> mostrarCaminoEspecifico());

        JButton btnSalir = new JButton("Salir");
        btnSalir.addActionListener(e -> {
            System.exit(0);
        });

        panel.add(btnVisualizar);
        panel.add(btnCaminosCortos);
        panel.add(btnCaminoEspecifico);
        panel.add(btnInventario);
        panel.add(btnDistribuir);
        panel.add(btnSalir);

        return panel;
    }

    private void mostrarInventario() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== INVENTARIO DEL ALMACÉN CENTRAL ===\n\n");
        
        if (almacen.getInventario().getListaRecursos().isEmpty()) {
            sb.append("El inventario está vacío.\n");
        } else {
            for (String tipo : almacen.getInventario().getListaRecursos().keySet()) {
                Recurso r = almacen.getInventario().getListaRecursos().get(tipo);
                sb.append(tipo).append(": ").append(r.getCantidad()).append(" unidades\n");
            }
        }

        JDialog dialogInventario = new JDialog(frameAdmin, "Inventario", true);
        dialogInventario.setSize(400, 300);
        dialogInventario.setLocationRelativeTo(frameAdmin);

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Courier New", Font.PLAIN, 11));

        dialogInventario.add(new JScrollPane(area));
        dialogInventario.setVisible(true);
    }

    private void mostrarCaminosMasCortos() {
        if (gestion.getGrafo().getListaNodos().size() < 2) {
            JOptionPane.showMessageDialog(frameAdmin, 
                "Se necesitan al menos 2 zonas para calcular caminos.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Calcular rutas si el caché está inválido
        if (debeRecalcularRutas()) {
            calcularRutasDesdeAlmacen();
        }

        // Crear diálogo para mostrar resultados
        JDialog dialogCaminos = new JDialog(frameAdmin, "Caminos Más Cortos desde el Almacén Central", true);
        dialogCaminos.setSize(700, 600);
        dialogCaminos.setLocationRelativeTo(frameAdmin);

        // Crear área de texto con resultados
        JTextArea areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        areaResultados.setFont(new Font("Courier New", Font.PLAIN, 10));
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);

        StringBuilder sb = generarReporteRutas();
        areaResultados.setText(sb.toString());

        JScrollPane scrollResultados = new JScrollPane(areaResultados);
        scrollResultados.setBorder(BorderFactory.createTitledBorder("Rutas Calculadas"));

        // Panel con botones
        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnExportar = new JButton("Exportar Reporte");
        btnExportar.addActionListener(e -> exportarReporteRutas(sb.toString()));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dialogCaminos.dispose());

        panelBotones.add(btnExportar);
        panelBotones.add(btnCerrar);

        // Agregar componentes al diálogo
        dialogCaminos.add(scrollResultados, BorderLayout.CENTER);
        dialogCaminos.add(panelBotones, BorderLayout.SOUTH);

        dialogCaminos.setVisible(true);
    }

    private void mostrarCaminoEspecifico() {
        if (gestion.getGrafo().getListaNodos().size() < 2) {
            JOptionPane.showMessageDialog(frameAdmin, 
                "Se necesitan al menos 2 zonas para calcular caminos.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Dialog para pedir el nombre de la zona destino
        String destinoIngresado = JOptionPane.showInputDialog(frameAdmin,
            "Ingrese el nombre de la zona destino:",
            "Consultar Camino a Zona Específica",
            JOptionPane.QUESTION_MESSAGE);

        if (destinoIngresado == null || destinoIngresado.trim().isEmpty()) {
            return; // Usuario canceló
        }

        // Buscar la zona con coincidencia case-insensitive
        String destinoNormalizado = destinoIngresado.trim().toLowerCase();
        Nodo nodoDestino = null;
        
        for (Nodo nodo : gestion.getGrafo().getListaNodos()) {
            if (nodo.getNombreZona().toLowerCase().equals(destinoNormalizado)) {
                nodoDestino = nodo;
                break;
            }
        }

        if (nodoDestino == null) {
            JOptionPane.showMessageDialog(frameAdmin,
                "La zona '" + destinoIngresado + "' no existe.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (nodoDestino.equals(almacen.getUbicacion())) {
            JOptionPane.showMessageDialog(frameAdmin,
                "La zona destino no puede ser el almacén central.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Calcular rutas si el caché está inválido
        if (debeRecalcularRutas()) {
            calcularRutasDesdeAlmacen();
        }

        // Buscar la ruta hacia la zona específica
        ResultadoRuta rutaDestino = cacheRutasCortas.get(nodoDestino);

        if (rutaDestino == null) {
            JOptionPane.showMessageDialog(frameAdmin,
                "La zona '" + destinoIngresado + "' es INALCANZABLE desde el almacén.\n" +
                "Verifique la conectividad de rutas.",
                "Zona Inalcanzable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Crear diálogo para mostrar la ruta específica
        JDialog dialogRutaEspecifica = new JDialog(frameAdmin, "Camino a " + nodoDestino.getNombreZona(), true);
        dialogRutaEspecifica.setSize(600, 400);
        dialogRutaEspecifica.setLocationRelativeTo(frameAdmin);

        // Crear área de texto con resultados
        JTextArea areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        areaResultados.setFont(new Font("Courier New", Font.PLAIN, 11));
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);

        // Generar reporte para zona específica
        StringBuilder sb = new StringBuilder();
        sb.append("╔═════════════════════════════════════════════════════╗\n");
        sb.append("║  CAMINO MAS CORTO A ZONA ESPECIFICA (Dijkstra)\n");
        sb.append("╚═════════════════════════════════════════════════════╝\n\n");
        
        sb.append("Origen: ").append(almacen.getNombre()).append(" → ")
          .append(almacen.getUbicacion().getNombreZona()).append("\n");
        sb.append("Destino: ").append(nodoDestino.getNombreZona())
          .append(" (Riesgo: ").append(nodoDestino.getNivelRiesgo()).append(")\n\n");
        
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("DETALLES DEL CAMINO:\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");

        // Mostrar la secuencia de rutas
        java.util.List<Nodo> ruta = rutaDestino.getRuta();
        sb.append("Secuencia de Zonas:\n");
        for (int i = 0; i < ruta.size(); i++) {
            sb.append(String.format("  %d. %s (Riesgo: %s)\n", 
                i + 1, ruta.get(i).getNombreZona(), ruta.get(i).getNivelRiesgo()));
        }

        sb.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("ESTADÍSTICAS:\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        
        sb.append("Distancia Total: ").append(String.format("%.2f", rutaDestino.getDistanciaTotal())).append(" km\n");
        sb.append("Tiempo Estimado: ").append(rutaDestino.getTiempoEstimadoTotal()).append(" minutos\n");
        sb.append("Total de Tramos: ").append(ruta.size() - 1).append("\n\n");

        // Detalles de cada tramo
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("DETALLE POR TRAMO:\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");

        double distanciaAcumulada = 0;
        for (int i = 0; i < ruta.size() - 1; i++) {
            Nodo desde = ruta.get(i);
            Nodo hacia = ruta.get(i + 1);
            
            // Buscar la distancia de este tramo
            double distanciaTramo = 0;
            for (modelo.GrafoDirigido.Ruta r : gestion.getGrafo().getListaRutas()) {
                if (r.getNodoOrigen().equals(desde) && r.getNodoDestino().equals(hacia)) {
                    distanciaTramo = r.getDistancia();
                    break;
                }
            }
            
            distanciaAcumulada += distanciaTramo;
            int minutos = (int) (distanciaTramo * 2); // Asumir 2 minutos por km
            
            sb.append(String.format("Tramo %d: %s → %s\n", i + 1, desde.getNombreZona(), hacia.getNombreZona()));
            sb.append(String.format("  Distancia: %.2f km | Tiempo: %d minutos\n", distanciaTramo, minutos));
            sb.append(String.format("  Acumulado: %.2f km\n\n", distanciaAcumulada));
        }

        areaResultados.setText(sb.toString());

        JScrollPane scrollResultados = new JScrollPane(areaResultados);

        // Panel con botones
        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dialogRutaEspecifica.dispose());

        panelBotones.add(btnCerrar);

        // Agregar componentes al diálogo
        dialogRutaEspecifica.add(scrollResultados, BorderLayout.CENTER);
        dialogRutaEspecifica.add(panelBotones, BorderLayout.SOUTH);

        dialogRutaEspecifica.setVisible(true);
    }

    private void calcularRutasDesdeAlmacen() {
        PlanDijkstra dijkstra = new PlanDijkstra();
        Nodo nodoAlmacen = almacen.getUbicacion();

        // Calcular todas las rutas desde el almacén
        Map<Nodo, ResultadoRuta> rutasCalculadas = dijkstra.calcularRutasDesdeOrigen(
            gestion.getGrafo(), 
            nodoAlmacen
        );

        // Guardar en caché
        cacheRutasCortas = rutasCalculadas;
        ultimaCountZonas = gestion.getGrafo().getListaNodos().size();
        ultimaCountRutas = gestion.getGrafo().getListaRutas().size();
    }

    private boolean debeRecalcularRutas() {
        return cacheRutasCortas.isEmpty() || 
               ultimaCountZonas != gestion.getGrafo().getListaNodos().size() || 
               ultimaCountRutas != gestion.getGrafo().getListaRutas().size();
    }

    private StringBuilder generarReporteRutas() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔═══════════════════════════════════════════════════════════════╗\n");
        sb.append("║  CAMINOS MÁS CORTOS DESDE EL ALMACÉN CENTRAL  (Algoritmo Dijkstra)\n");
        sb.append("╚═══════════════════════════════════════════════════════════════╝\n\n");

        sb.append("Almacén: ").append(almacen.getNombre()).append(" → ")
          .append(almacen.getUbicacion().getNombreZona()).append("\n");
        sb.append("Zonas Totales: ").append(gestion.getGrafo().getListaNodos().size()).append("\n");
        sb.append("Rutas Disponibles: ").append(gestion.getGrafo().getListaRutas().size()).append("\n\n");

        if (cacheRutasCortas.isEmpty()) {
            sb.append("ADVERTENCIA: No hay rutas disponibles desde el almacén.\n");
            sb.append("   Zonas inalcanzables detectadas.\n");
            
            // Mostrar zonas inalcanzables
            java.util.List<Nodo> nodosAlcanzables = new ArrayList<>(cacheRutasCortas.keySet());
            java.util.List<Nodo> nodosInalcanzables = new ArrayList<>();
            
            for (Nodo nodo : gestion.getGrafo().getListaNodos()) {
                if (!nodo.equals(almacen.getUbicacion()) && !nodosAlcanzables.contains(nodo)) {
                    nodosInalcanzables.add(nodo);
                }
            }
            
            if (!nodosInalcanzables.isEmpty()) {
                sb.append("\n   Zonas Inalcanzables:\n");
                for (Nodo nodo : nodosInalcanzables) {
                    sb.append("   [INALCANZABLE] ").append(nodo.getNombreZona())
                      .append(" (Riesgo: ").append(nodo.getNivelRiesgo()).append(")\n");
                }
            }
        } else {
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");

            // Ordenar por distancia
            java.util.List<Map.Entry<Nodo, ResultadoRuta>> rutasOrdenadas = new ArrayList<>(cacheRutasCortas.entrySet());
            rutasOrdenadas.sort((a, b) -> Double.compare(a.getValue().getDistanciaTotal(), b.getValue().getDistanciaTotal()));

            int contador = 1;
            for (Map.Entry<Nodo, ResultadoRuta> entrada : rutasOrdenadas) {
                ResultadoRuta ruta = entrada.getValue();
                sb.append(String.format("%2d. ", contador++)).append(ruta.getRuta().get(ruta.getRuta().size()-1).getNombreZona());
                sb.append(" (Riesgo: ").append(ruta.getRuta().get(ruta.getRuta().size()-1).getNivelRiesgo()).append(")\n");
                sb.append("    Distancia: ").append(String.format("%.2f", ruta.getDistanciaTotal())).append(" km\n");
                sb.append("    Tiempo estimado: ").append(ruta.getTiempoEstimadoTotal()).append(" minutos\n");
                
                sb.append("    Ruta: ");
                java.util.List<Nodo> rutaNodos = ruta.getRuta();
                for (int i = 0; i < rutaNodos.size(); i++) {
                    sb.append(rutaNodos.get(i).getNombreZona());
                    if (i < rutaNodos.size() - 1) {
                        sb.append(" → ");
                    }
                }
                sb.append("\n\n");
            }

            // Mostrar advertencias de zonas inalcanzables
            java.util.List<Nodo> nodosAlcanzables = new ArrayList<>(cacheRutasCortas.keySet());
            java.util.List<Nodo> nodosInalcanzables = new ArrayList<>();
            
            for (Nodo nodo : gestion.getGrafo().getListaNodos()) {
                if (!nodo.equals(almacen.getUbicacion()) && !nodosAlcanzables.contains(nodo)) {
                    nodosInalcanzables.add(nodo);
                }
            }
            
            if (!nodosInalcanzables.isEmpty()) {
                sb.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                sb.append("ADVERTENCIA: Zonas Inalcanzables\n\n");
                for (Nodo nodo : nodosInalcanzables) {
                    sb.append("[INALCANZABLE] ").append(nodo.getNombreZona())
                      .append(" (Riesgo: ").append(nodo.getNivelRiesgo()).append(")\n");
                }
                sb.append("\nAcciones recomendadas:\n");
                sb.append("• Verificar conexiones de rutas\n");
                sb.append("• Agregar nuevas rutas hacia estas zonas\n");
                sb.append("• Considerar rutas alternativas\n");
            }
        }

        return sb;
    }

    private void exportarReporteRutas(String reporte) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Reporte de Rutas");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        if (fileChooser.showSaveDialog(frameAdmin) == JFileChooser.APPROVE_OPTION) {
            try {
                String ruta = fileChooser.getSelectedFile().getAbsolutePath();
                if (!ruta.endsWith(".txt")) {
                    ruta += ".txt";
                }

                java.nio.file.Files.write(java.nio.file.Paths.get(ruta), reporte.getBytes());
                JOptionPane.showMessageDialog(frameAdmin, 
                    "Reporte exportado exitosamente a:\n" + ruta, 
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frameAdmin, 
                    "Error al exportar: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void invalidarCacheRutas() {
        cacheRutasCortas.clear();
        ultimaCountZonas = -1;
        ultimaCountRutas = -1;
    }

    private void actualizarComboZonas() {
        comboZonas.removeAllItems();
        for (Nodo nodo : gestion.getGrafo().getListaNodos()) {
            comboZonas.addItem(nodo.getNombreZona());
        }
    }

    private Nodo buscarNodo(String nombre) {
        for (Nodo nodo : gestion.getGrafo().getListaNodos()) {
            if (nodo.getNombreZona().equals(nombre)) {
                return nodo;
            }
        }
        return null;
    }

    private void actualizarInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ESTADO DEL SISTEMA ===\n\n");
        sb.append("Zonas Registradas: ").append(gestion.getGrafo().getListaNodos().size()).append("\n");
        
        for (Nodo nodo : gestion.getGrafo().getListaNodos()) {
            sb.append("  - ").append(nodo.getNombreZona()).append(" (Riesgo: ").append(nodo.getNivelRiesgo()).append(")\n");
        }

        sb.append("\nRutas Registradas: ").append(gestion.getGrafo().getListaRutas().size()).append("\n");
        
        for (modelo.GrafoDirigido.Ruta ruta : gestion.getGrafo().getListaRutas()) {
            sb.append("  - ").append(ruta.getNodoOrigen().getNombreZona()).append(" -> ")
              .append(ruta.getNodoDestino().getNombreZona()).append(" (").append(String.format("%.1f", ruta.getDistancia())).append(" km)\n");
        }

        sb.append("\nRecursos en Almacén:\n");
        if (almacen.getInventario().getListaRecursos().isEmpty()) {
            sb.append("  - Sin recursos\n");
        } else {
            for (String tipo : almacen.getInventario().getListaRecursos().keySet()) {
                Recurso r = almacen.getInventario().getListaRecursos().get(tipo);
                sb.append("  - ").append(tipo).append(": ").append(r.getCantidad()).append(" unidades\n");
            }
        }

        areaInfo.setText(sb.toString());
    }

    private void validarCantidadSpinner(JSpinner.NumberEditor editor, JSpinner spinner, JFrame frame) {
        SwingUtilities.invokeLater(() -> {
            try {
                String texto = editor.getTextField().getText().trim();
                
                if (texto.isEmpty()) {
                    return;
                }
                
                // Validar caracteres invalidos
                if (!texto.matches("-?\\d+")) {
                    JOptionPane.showMessageDialog(frame, 
                        "ERROR DE ENTRADA\n\n" +
                        "La cantidad debe ser un numero entero.\n" +
                        "No se aceptan decimales, simbolos o letras.\n" +
                        "Rango permitido: 1 a 9999", 
                        "Entrada Invalida", JOptionPane.ERROR_MESSAGE);
                    spinner.setValue(10);
                    editor.getTextField().setText("10");
                    return;
                }
                
                int valor = Integer.parseInt(texto);
                
                // Rechazar negativos
                if (valor < 0) {
                    JOptionPane.showMessageDialog(frame, 
                        "ERROR DE VALIDACION\n\n" +
                        "No se aceptan numeros negativos.\n" +
                        "Valor ingresado: " + valor + "\n" +
                        "Rango permitido: 1 a 9999", 
                        "Numero Negativo No Permitido", JOptionPane.ERROR_MESSAGE);
                    spinner.setValue(10);
                    editor.getTextField().setText("10");
                    return;
                }
                
                // Rechazar cero
                if (valor == 0) {
                    JOptionPane.showMessageDialog(frame, 
                        "ERROR DE VALIDACION\n\n" +
                        "La cantidad debe ser al menos 1.\n" +
                        "Valor ingresado: " + valor + "\n" +
                        "Rango permitido: 1 a 9999", 
                        "Cantidad Invalida", JOptionPane.ERROR_MESSAGE);
                    spinner.setValue(10);
                    editor.getTextField().setText("10");
                    return;
                }
                
                // Rechazar mayores a 9999
                if (valor > 9999) {
                    JOptionPane.showMessageDialog(frame, 
                        "ERROR DE VALIDACION\n\n" +
                        "La cantidad no puede exceder 9999.\n" +
                        "Valor ingresado: " + valor + "\n" +
                        "Rango permitido: 1 a 9999", 
                        "Cantidad Fuera de Rango", JOptionPane.ERROR_MESSAGE);
                    spinner.setValue(10);
                    editor.getTextField().setText("10");
                }
            } catch (NumberFormatException ex) {
                // Ignorar si aun esta escribiendo
            }
        });
    }

    private void validarNivelRiesgoSpinner(JSpinner.NumberEditor editor, JSpinner spinner, JFrame frame) {
        SwingUtilities.invokeLater(() -> {
            try {
                String texto = editor.getTextField().getText().trim();
                
                if (texto.isEmpty()) {
                    return;
                }
                
                // Validar caracteres invalidos
                if (!texto.matches("-?\\d+")) {
                    JOptionPane.showMessageDialog(frame, 
                        "ERROR DE ENTRADA\n\n" +
                        "El nivel de riesgo debe ser un numero entero.\n" +
                        "No se aceptan decimales, simbolos o letras.\n" +
                        "Rango permitido: 1 a 10", 
                        "Entrada Invalida", JOptionPane.ERROR_MESSAGE);
                    spinner.setValue(1);
                    editor.getTextField().setText("1");
                    return;
                }
                
                int valor = Integer.parseInt(texto);
                
                // Rechazar negativos
                if (valor < 0) {
                    JOptionPane.showMessageDialog(frame, 
                        "ERROR DE VALIDACION\n\n" +
                        "No se aceptan numeros negativos.\n" +
                        "Valor ingresado: " + valor + "\n" +
                        "Rango permitido: 1 a 10", 
                        "Numero Negativo No Permitido", JOptionPane.ERROR_MESSAGE);
                    spinner.setValue(1);
                    editor.getTextField().setText("1");
                    return;
                }
                
                // Rechazar cero
                if (valor == 0) {
                    JOptionPane.showMessageDialog(frame, 
                        "ERROR DE VALIDACION\n\n" +
                        "El nivel de riesgo debe ser al menos 1.\n" +
                        "Valor ingresado: " + valor + "\n" +
                        "Rango permitido: 1 a 10", 
                        "Nivel de Riesgo Invalido", JOptionPane.ERROR_MESSAGE);
                    spinner.setValue(1);
                    editor.getTextField().setText("1");
                    return;
                }
                
                // Rechazar mayores a 10
                if (valor > 10) {
                    JOptionPane.showMessageDialog(frame, 
                        "ERROR DE VALIDACION\n\n" +
                        "El nivel de riesgo no puede exceder 10.\n" +
                        "Valor ingresado: " + valor + "\n" +
                        "Rango permitido: 1 a 10", 
                        "Nivel de Riesgo Fuera de Rango", JOptionPane.ERROR_MESSAGE);
                    spinner.setValue(1);
                    editor.getTextField().setText("1");
                }
            } catch (NumberFormatException ex) {
                // Ignorar si aun esta escribiendo
            }
        });
    }

    public void mostrar() {
        frameAdmin.setVisible(true);
    }
}
