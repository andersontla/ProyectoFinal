package modelo;

import util.Validador;

import java.time.LocalDateTime;

public class Observacion {
    private final LocalDateTime fecha;
    private final String detalle;

    public Observacion(String detalle) {
        this.fecha = LocalDateTime.now();
        this.detalle = Validador.noVacio(detalle, "Detalle de observación");
    }

    public LocalDateTime getFecha() { return fecha; }
    public String getDetalle() { return detalle; }
}
