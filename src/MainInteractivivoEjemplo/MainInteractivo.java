package MainInteractivivoEjemplo;
import javax.swing.JOptionPane;

import modelo.GestionDesastresNaturales;
import modelo.GrafoDirigido.Nodo;
import modelo.AlmacenCentral;

/**
 * MainInteractivo.java
 * Main entry point with initial menu dialog asking user to choose role
 */
public class MainInteractivo {
    
    private static GestionDesastresNaturales gestion;
    private static AlmacenCentral almacenCentral;

    public static void main(String[] args) {
        // Initialize system components
        gestion = new GestionDesastresNaturales();
        
        // Create central warehouse at a default node
        Nodo nodoPrincipal = new Nodo("Almacén Central", 1);
        gestion.agregarNodo(nodoPrincipal);
        almacenCentral = new AlmacenCentral("Almacén Central Principal", nodoPrincipal);

        // Display role selection dialog
        String[] opciones = {"Administrador", "Cliente"};
        int seleccion = JOptionPane.showOptionDialog(
                null,
                "¿Eres Administrador o Cliente?",
                "Selecciona tu Rol",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (seleccion == 0) {
            // Administrator interface
            GestorInterfazAdministrador admin = new GestorInterfazAdministrador(gestion, almacenCentral);
            admin.mostrar();
        } else if (seleccion == 1) {
            // Client interface
            GestorInterfazCliente cliente = new GestorInterfazCliente(gestion, almacenCentral);
            cliente.mostrar();
        } else {
            JOptionPane.showMessageDialog(null, "Aplicación cerrada.", "Información", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        }
    }
}
