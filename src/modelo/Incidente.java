package modelo;

import excepciones.OperacionNoPermitidaException;
import util.Validador;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Incidente {
    private final String id;
    private final LocalDateTime fechaRegistro;
    private final TipoIncidente tipo;
    private final Severidad severidad;
    private EstadoIncidente estado;
    private final String descripcion;

    private final Usuario usuario;
    private Analista analistaAsignado;
    private final List<Observacion> observaciones;

    public Incidente(String id, Usuario usuario, TipoIncidente tipo, Severidad severidad, String descripcion) {
        this.id = Validador.noVacio(id, "ID Incidente");
        this.usuario = usuario;
        this.tipo = tipo;
        this.severidad = severidad;
        this.descripcion = Validador.noVacio(descripcion, "Descripción");
        this.fechaRegistro = LocalDateTime.now();
        this.estado = EstadoIncidente.REGISTRADO;
        this.observaciones = new ArrayList<>();
    }

    public String getId() { return id; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public TipoIncidente getTipo() { return tipo; }
    public Severidad getSeveridad() { return severidad; }
    public EstadoIncidente getEstado() { return estado; }
    public String getDescripcion() { return descripcion; }
    public Usuario getUsuario() { return usuario; }
    public Analista getAnalistaAsignado() { return analistaAsignado; }
    public List<Observacion> getObservaciones() { return new ArrayList<>(observaciones); }

    public void asignarAnalista(Analista a) {
        this.analistaAsignado = a;
        this.estado = EstadoIncidente.ASIGNADO;
    }

    public void cambiarEstado(EstadoIncidente nuevo) {
        if (this.estado == EstadoIncidente.CERRADO) {
            throw new OperacionNoPermitidaException("No se puede cambiar el estado: el incidente ya está CERRADO.");
        }
        this.estado = nuevo;
    }

    public void agregarObservacion(Observacion o) {
        this.observaciones.add(o);
    }
}
