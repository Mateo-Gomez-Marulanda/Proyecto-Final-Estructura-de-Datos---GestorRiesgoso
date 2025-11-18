package modelo.GrafoDirigido;
import java.util.List;

// Clase encargada de encapsular y almacenar el resultado completo del cálculo de una ruta más corta
public class ResultadoRuta {
    
    private List<Nodo> ruta;
    private double distanciaTotal;
    private int tiempoEstimadoTotal;

    public ResultadoRuta(List<Nodo> ruta, double distanciaTotal, int tiempoEstimadoTotal) {
        this.ruta = ruta;
        this.distanciaTotal = distanciaTotal;
        this.tiempoEstimadoTotal = tiempoEstimadoTotal;
    }

    // Método encargado de retornar la lista de nodos que conforman la ruta
    public List<Nodo> getRuta() {
        // Retorna los nodos en orden desde origen hasta destino
        return ruta;
    }

    // Método encargado de retornar la distancia total de la ruta calculada
    public double getDistanciaTotal() {
        // Retorna la suma de distancias de todas las aristas en la ruta
        return distanciaTotal;
    }

    // Método encargado de retornar el tiempo estimado total para recorrer la ruta
    public int getTiempoEstimadoTotal() {
        // Retorna el tiempo total en minutos
        return tiempoEstimadoTotal;
    }

    // Método encargado de generar una representación textual formateada de la ruta
    @Override
    public String toString() {
        // Crea un constructor de cadenas para almacenar la información formateada
        StringBuilder sb = new StringBuilder();
        // Añade el encabezado de ruta
        sb.append("Ruta: ");
        // Itera en cada nodo de la ruta para construir la secuencia
        for (int i = 0; i < ruta.size(); i++) {
            // Añade el nombre de la zona actual
            sb.append(ruta.get(i).getNombreZona());
            // Añade una flecha entre nodos excepto después del último
            if (i < ruta.size() - 1) {
                sb.append(" -> ");
            }
        }
        // Añade la distancia total en kilómetros
        sb.append("\nDistancia Total: ").append(distanciaTotal).append(" km");
        // Añade el tiempo estimado en minutos
        sb.append("\nTiempo Estimado: ").append(tiempoEstimadoTotal).append(" minutos");
        // Retorna la cadena formateada completa
        return sb.toString();
    }
}
