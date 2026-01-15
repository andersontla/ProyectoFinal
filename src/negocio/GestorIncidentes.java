package negocio;

import excepciones.DatoInvalidoException;
import excepciones.NoEncontradoException;
import modelo.*;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GestorIncidentes {

    private final List<Incidente> incidentes = new ArrayList<>();
    private final List<Analista> analistas = new ArrayList<>();
    private int contadorIncidentes = 0;

    public GestorIncidentes() {
        cargarAnalistasPorDefecto();
    }

    private void cargarAnalistasPorDefecto() {
        analistas.add(new Analista("A1", "Ana Torres", "Ciberseguridad"));
        analistas.add(new Analista("A2", "Luis Pérez", "Redes"));
        analistas.add(new Analista("A3", "María Vega", "Soporte/Infraestructura"));
    }

    public Incidente registrarIncidente(Usuario usuario, TipoIncidente tipo, Severidad severidad, String descripcion) {
        if (tipo == null) throw new DatoInvalidoException("Debe seleccionar un tipo de incidente.");
        if (severidad == null) throw new DatoInvalidoException("Debe seleccionar una severidad.");

        contadorIncidentes++;
        String id = String.format("INC-%04d", contadorIncidentes);

        Incidente inc = new Incidente(id, usuario, tipo, severidad, descripcion);
        incidentes.add(inc);
        return inc;
    }

    public List<Incidente> listarIncidentes() {
        return new ArrayList<>(incidentes);
    }

    public List<Analista> listarAnalistas() {
        return new ArrayList<>(analistas);
    }

    public Incidente buscarIncidentePorId(String id) {
        for (Incidente i : incidentes) {
            if (i.getId().equalsIgnoreCase(id)) return i;
        }
        throw new NoEncontradoException("No existe un incidente con ID: " + id);
    }

    public Analista buscarAnalistaPorId(String id) {
        for (Analista a : analistas) {
            if (a.getId().equalsIgnoreCase(id)) return a;
        }
        throw new NoEncontradoException("No existe un analista con ID: " + id);
    }

    public void asignarAnalista(String idIncidente, String idAnalista) {
        Incidente inc = buscarIncidentePorId(idIncidente);
        Analista an = buscarAnalistaPorId(idAnalista);

        if (!an.isDisponible()) {
            throw new DatoInvalidoException("El analista " + an.getId() + " no está disponible.");
        }

        inc.asignarAnalista(an);
        an.marcarOcupado();
    }

    public void cambiarEstado(String idIncidente, EstadoIncidente nuevo) {
        if (nuevo == null) throw new DatoInvalidoException("Debe seleccionar un estado.");

        Incidente inc = buscarIncidentePorId(idIncidente);
        inc.cambiarEstado(nuevo);

        if ((nuevo == EstadoIncidente.RESUELTO || nuevo == EstadoIncidente.CERRADO) && inc.getAnalistaAsignado() != null) {
            inc.getAnalistaAsignado().marcarDisponible();
        }
    }

    public void agregarObservacion(String idIncidente, String detalle) {
        Incidente inc = buscarIncidentePorId(idIncidente);
        inc.agregarObservacion(new Observacion(detalle));
    }

    public String recomendarAccion(TipoIncidente tipo, Severidad severidad) {
        if (tipo == null || severidad == null) {
            throw new DatoInvalidoException("Tipo y severidad son obligatorios para recomendar.");
        }

        if (severidad == Severidad.CRITICA) {
            return "Escalar inmediatamente y priorizar atención.";
        }

        return switch (tipo) {
            case MALWARE ->
                    "Ejecutar análisis antivirus, aislar el sistema afectado y eliminar el malware.";

            case PHISHING_Y_FRAUDE ->
                    "Cambiar credenciales comprometidas, alertar al usuario y reforzar concienciación.";

            case DDOS ->
                    "Bloquear direcciones IP sospechosas, aplicar filtros y escalar al equipo de red.";

            case ACCESO_NO_AUTORIZADO_INTRUSION ->
                    "Revisar logs de acceso, reforzar controles de seguridad y cerrar vulnerabilidades.";

            case PERDIDA_O_ROBO_DE_DATOS ->
                    "Notificar al área legal, ejecutar plan de contingencia y proteger respaldos.";

            case SPAM_CONTENIDO_INADECUADO ->
                    "Bloquear remitente, aplicar filtros de contenido y revisar políticas de seguridad.";
        };
    }

    // ✅ NUEVO: Exportar a archivo TXT
    public void exportarIncidentesTxt(File archivo) {
        if (archivo == null) throw new DatoInvalidoException("Archivo inválido.");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {

            bw.write("REPORTE DE INCIDENTES - SIAI");
            bw.newLine();
            bw.write("Total: " + incidentes.size());
            bw.newLine();
            bw.write("========================================");
            bw.newLine();
            bw.newLine();

            for (Incidente i : incidentes) {
                bw.write("ID: " + i.getId());
                bw.newLine();
                bw.write("Fecha: " + i.getFechaRegistro().format(fmt));
                bw.newLine();
                bw.write("Usuario (cédula): " + i.getUsuario().getCedula());
                bw.newLine();
                bw.write("Tipo: " + i.getTipo());
                bw.newLine();
                bw.write("Severidad: " + i.getSeveridad());
                bw.newLine();
                bw.write("Estado: " + i.getEstado());
                bw.newLine();

                String analista = (i.getAnalistaAsignado() == null)
                        ? "N/A"
                        : i.getAnalistaAsignado().getId() + " - " + i.getAnalistaAsignado().getNombre();
                bw.write("Analista: " + analista);
                bw.newLine();

                bw.write("Descripción: " + i.getDescripcion());
                bw.newLine();

                bw.write("---- Observaciones / Solución ----");
                bw.newLine();
                if (i.getObservaciones().isEmpty()) {
                    bw.write("(Sin observaciones)");
                    bw.newLine();
                } else {
                    for (Observacion o : i.getObservaciones()) {
                        bw.write(o.getFecha().format(fmt) + " - " + o.getDetalle());
                        bw.newLine();
                    }
                }

                bw.write("========================================");
                bw.newLine();
                bw.newLine();
            }

        } catch (IOException e) {
            throw new DatoInvalidoException("No se pudo escribir el archivo: " + e.getMessage());
        }
    }
}
