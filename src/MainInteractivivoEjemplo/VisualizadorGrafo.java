package MainInteractivivoEjemplo;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

import modelo.GrafoDirigido.GrafoDirigido;
import modelo.GrafoDirigido.Ruta;
import modelo.GrafoDirigido.Nodo;

import java.util.List;

/**
 * VisualizadorGrafo.java
 * JFrame window that displays the graph visually with nodes and edges
 */
public class VisualizadorGrafo extends JFrame {
    
    private GrafoDirigido grafo;
    private GrafoPanel panelGrafo;

    public VisualizadorGrafo(GrafoDirigido grafo) {
        this.grafo = grafo;
        
        setTitle("Visualizador de Grafo - Zonas y Rutas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(true);

        panelGrafo = new GrafoPanel(grafo);
        add(panelGrafo, BorderLayout.CENTER);

        // Add legend panel
        JPanel panelLeyenda = crearPanelLeyenda();
        add(panelLeyenda, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel crearPanelLeyenda() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.LIGHT_GRAY);
        panel.setBorder(BorderFactory.createTitledBorder("Leyenda"));

        JLabel label1 = new JLabel("Rojo: Riesgo Alto (7-10)");
        label1.setForeground(Color.RED);
        
        JLabel label2 = new JLabel("Naranja: Riesgo Medio (4-6)");
        label2.setForeground(new Color(255, 165, 0));
        
        JLabel label3 = new JLabel("Verde: Riesgo Bajo (1-3)");
        label3.setForeground(Color.GREEN);

        panel.add(label1);
        panel.add(new JLabel(" | "));
        panel.add(label2);
        panel.add(new JLabel(" | "));
        panel.add(label3);

        return panel;
    }

    /**
     * Inner class that handles the actual painting of the graph
     */
    private static class GrafoPanel extends JPanel {
        private GrafoDirigido grafo;
        private java.util.Map<Nodo, Point> posiciones;

        public GrafoPanel(GrafoDirigido grafo) {
            this.grafo = grafo;
            this.posiciones = new java.util.HashMap<>();
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (grafo == null || grafo.getListaNodos().isEmpty()) {
                g2d.drawString("No hay nodos para visualizar", 20, 40);
                return;
            }

            // Calculate node positions if not already done
            if (posiciones.isEmpty()) {
                calcularPosiciones();
            }

            int width = getWidth();
            int height = getHeight();

            // Draw edges (routes) with arrows
            g2d.setColor(new Color(100, 100, 100));
            g2d.setStroke(new BasicStroke(2));
            for (Ruta ruta : grafo.getListaRutas()) {
                Point p1 = posiciones.get(ruta.getNodoOrigen());
                Point p2 = posiciones.get(ruta.getNodoDestino());

                if (p1 != null && p2 != null) {
                    g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
                    
                    // Draw arrow
                    dibujarFlecha(g2d, p1, p2);

                    // Draw distance label
                    int midX = (p1.x + p2.x) / 2;
                    int midY = (p1.y + p2.y) / 2;
                    g2d.setColor(Color.DARK_GRAY);
                    g2d.setFont(new Font("Arial", Font.BOLD, 10));
                    g2d.drawString(String.format("%.1f km", ruta.getDistancia()), midX + 5, midY - 5);
                    g2d.setColor(new Color(100, 100, 100));
                }
            }

            // Draw nodes (zones)
            int nodeRadius = 35;
            for (Nodo nodo : grafo.getListaNodos()) {
                Point p = posiciones.get(nodo);
                if (p != null) {
                    // Determine color based on risk level
                    Color color = getColorPorRiesgo(nodo.getNivelRiesgo());
                    g2d.setColor(color);
                    g2d.fillOval(p.x - nodeRadius, p.y - nodeRadius, nodeRadius * 2, nodeRadius * 2);

                    // Draw border
                    g2d.setColor(Color.BLACK);
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawOval(p.x - nodeRadius, p.y - nodeRadius, nodeRadius * 2, nodeRadius * 2);

                    // Draw text
                    g2d.setColor(Color.BLACK);
                    g2d.setFont(new Font("Arial", Font.BOLD, 9));
                    FontMetrics fm = g2d.getFontMetrics();
                    String text = nodo.getNombreZona();
                    int textX = p.x - fm.stringWidth(text) / 2;
                    int textY = p.y - 5;
                    g2d.drawString(text, textX, textY);

                    String riesgo = "R:" + nodo.getNivelRiesgo();
                    g2d.setFont(new Font("Arial", Font.PLAIN, 8));
                    int riesgoX = p.x - fm.stringWidth(riesgo) / 2;
                    int riesgoY = p.y + 15;
                    g2d.drawString(riesgo, riesgoX, riesgoY);
                }
            }
        }

        private void dibujarFlecha(Graphics2D g2d, Point inicio, Point fin) {
            int tamano = 10;
            double angulo = Math.atan2(fin.y - inicio.y, fin.x - inicio.x);
            
            int x = fin.x - (int)(Math.cos(angulo) * tamano);
            int y = fin.y - (int)(Math.sin(angulo) * tamano);
            
            int x1 = x - (int)(Math.cos(angulo - Math.PI/6) * tamano);
            int y1 = y - (int)(Math.sin(angulo - Math.PI/6) * tamano);
            
            int x2 = x - (int)(Math.cos(angulo + Math.PI/6) * tamano);
            int y2 = y - (int)(Math.sin(angulo + Math.PI/6) * tamano);
            
            g2d.fillPolygon(new int[]{fin.x, x1, x2}, new int[]{fin.y, y1, y2}, 3);
        }

        private Color getColorPorRiesgo(int nivel) {
            if (nivel >= 7) {
                return Color.RED;
            } else if (nivel >= 4) {
                return new Color(255, 165, 0); // Orange
            } else {
                return Color.GREEN;
            }
        }

        private void calcularPosiciones() {
            int width = getWidth();
            int height = getHeight();
            List<Nodo> nodos = grafo.getListaNodos();

            if (nodos.isEmpty()) return;

            int centerX = width / 2;
            int centerY = height / 2;
            int radius = Math.min(width, height) / 3;

            for (int i = 0; i < nodos.size(); i++) {
                double angle = 2 * Math.PI * i / nodos.size();
                int x = centerX + (int) (radius * Math.cos(angle));
                int y = centerY + (int) (radius * Math.sin(angle));
                posiciones.put(nodos.get(i), new Point(x, y));
            }
        }
    }
}
