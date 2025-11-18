package modelo.Usuarios;


public class Administrador extends Usuario {

    public Administrador(String nombreUsuario, String contrasena) {
        super(nombreUsuario, contrasena, "Administrador");
    }
}
