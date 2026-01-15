package modelo;

import util.Validador;

public class Usuario {
    private final String cedula;
    private final String nombres;
    private final String correo;

    public Usuario(String cedula, String nombres, String correo) {
        this.cedula = Validador.cedulaValida(cedula);

        this.nombres = Validador.noVacio(nombres, "Nombres");
        this.correo = Validador.correoValido(correo);
    }

    public String getCedula() { return cedula; }
    public String getNombres() { return nombres; }
    public String getCorreo() { return correo; }
}
