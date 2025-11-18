package modelo.GrafoDirigido;

// Clase encargada de representar una ruta dirigida (arista) entre dos nodos del grafo
public class Ruta {
    
    private double distancia;
    private int tiempoEstimado;
    private boolean bloqueada;
    private Nodo nodoOrigen;
    private Nodo nodoDestino;

    // Constantes de validación
    public static final double DISTANCIA_MINIMA = 0.0;
    public static final int DECIMALES_PERMITIDOS = 1;

    public Ruta(Nodo nodoOrigen, Nodo nodoDestino, double distancia) {
        // Validar que los nodos no sean nulos
        validarNodosNoNulos(nodoOrigen, nodoDestino);
        // Validar que origen y destino sean diferentes
        validarNodosDistintos(nodoOrigen, nodoDestino);
        // Validar la distancia
        this.distancia = validarDistancia(distancia);
        // Establecer los nodos
        this.nodoOrigen = nodoOrigen;
        this.nodoDestino = nodoDestino;
        // Calcular el tiempo estimado
        this.tiempoEstimado = calcularTiempoEstimado(this.distancia);
        this.bloqueada = false;
    }

    // Método privado encargado de validar que los nodos no sean nulos
    private void validarNodosNoNulos(Nodo origen, Nodo destino) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException(
                "Error: Los nodos de origen y destino no pueden ser nulos."
            );
        }
    }

    // Método privado encargado de validar que origen y destino sean diferentes
    private void validarNodosDistintos(Nodo origen, Nodo destino) {
        if (origen.equals(destino)) {
            throw new IllegalArgumentException(
                "Error: El nodo origen '" + origen.getNombreZona() + 
                "' no puede ser el mismo que el nodo destino. No se pueden crear rutas hacia el mismo nodo."
            );
        }
    }

    // Método privado encargado de validar la distancia
    private double validarDistancia(double dist) {
        // Verificar que no sea un valor inválido (NaN o infinito)
        if (Double.isNaN(dist) || Double.isInfinite(dist)) {
            throw new IllegalArgumentException(
                "Error: La distancia contiene un valor inválido (NaN o infinito)."
            );
        }
        // Verificar que no sea negativa o cero
        if (dist <= DISTANCIA_MINIMA) {
            throw new IllegalArgumentException(
                "Error: La distancia debe ser mayor a 0. Valor ingresado: " + dist
            );
        }
        // Validar que tenga máximo un decimal
        validarDecimales(dist);
        return redondearDistancia(dist);
    }

    // Método privado encargado de validar los decimales de la distancia
    private void validarDecimales(double dist) {
        // Multiplicar por 100 para detectar si hay más de 1 decimal
        double multiplicado = dist * 100;
        double redondeado = Math.round(multiplicado);
        
        // Si no son iguales (tolerancia pequeña), significa que hay más de 1 decimal
        if (Math.abs(multiplicado - redondeado) > 0.01) {
            throw new IllegalArgumentException(
                "Error: La distancia solo puede tener máximo " + DECIMALES_PERMITIDOS + 
                " decimal. Formato válido: 25.5 (no 25.55). Valor ingresado: " + dist
            );
        }
    }

    // Método privado encargado de redondear la distancia a 1 decimal
    private double redondearDistancia(double dist) {
        // Redondea a 1 decimal: 25.55 -> 25.6, 25.54 -> 25.5
        return Math.round(dist * 10.0) / 10.0;
    }

    // Método privado encargado de calcular el tiempo estimado basado en la distancia
    private int calcularTiempoEstimado(double distancia) {
        // Formula: 2 minutos por kilómetro
        return (int) (distancia * 2);
    }

    // Método encargado de retornar la distancia de esta ruta en kilómetros
    public double getDistancia() {
        // Retorna la distancia entre los dos nodos
        return distancia;
    }

    // Método encargado de retornar el tiempo estimado para recorrer esta ruta
    public int getTiempoEstimado() {
        // Retorna el tiempo estimado en minutos
        return tiempoEstimado;
    }

    // Método encargado de retornar si la ruta está bloqueada o disponible
    public boolean getBloqueada() {
        // Retorna true si está bloqueada, false si está disponible
        return bloqueada;
    }

    // Método encargado de retornar el nodo de origen de esta ruta dirigida
    public Nodo getNodoOrigen() {
        // Retorna el nodo desde donde comienza la ruta
        return nodoOrigen;
    }

    // Método encargado de retornar el nodo de destino de esta ruta dirigida
    public Nodo getNodoDestino() {
        // Retorna el nodo hacia donde va la ruta
        return nodoDestino;
    }
}
