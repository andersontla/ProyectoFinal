package modelo;

import util.Validador;

public class Analista {
    private final String id;
    private final String nombre;
    private final String especialidad;
    private boolean disponible;

    public Analista(String id, String nombre, String especialidad) {
        this.id = Validador.noVacio(id, "ID Analista");
        this.nombre = Validador.noVacio(nombre, "Nombre Analista");
        this.especialidad = Validador.noVacio(especialidad, "Especialidad");
        this.disponible = true;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEspecialidad() { return especialidad; }
    public boolean isDisponible() { return disponible; }

    public void marcarDisponible() { this.disponible = true; }
    public void marcarOcupado() { this.disponible = false; }
    public String getDisponibilidadTexto() {
        return disponible ? "Sí" : "No";
    }

}
