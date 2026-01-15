package cliente;

import negocio.GestorIncidentes;
import modelo.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PanelIncidentes extends JPanel {

    private final GestorIncidentes gestor;
    private final DefaultTableModel model;
    private final JTable tabla;

    public PanelIncidentes(GestorIncidentes gestor) {
        this.gestor = gestor;
        setLayout(new BorderLayout(10, 10));

        model = new DefaultTableModel(new String[]{
                "ID", "Tipo", "Severidad", "Estado", "Usuario", "Analista"
        }, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tabla = new JTable(model);
        tabla.setRowHeight(24);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnActualizar = new JButton("Actualizar");
        JButton btnAsignar = new JButton("Asignar Analista");
        JButton btnEstado = new JButton("Cambiar Estado");
        JButton btnObs = new JButton("Agregar Observación");
        JButton btnRec = new JButton("Recomendación");
        JButton btnVerObs = new JButton("Ver observaciones");
        JButton btnExportar = new JButton("Exportar TXT");

        btnActualizar.addActionListener(e -> cargarTabla());
        btnAsignar.addActionListener(e -> asignarAnalista());
        btnEstado.addActionListener(e -> cambiarEstado());
        btnObs.addActionListener(e -> agregarObservacion());
        btnRec.addActionListener(e -> mostrarRecomendacion());
        btnVerObs.addActionListener(e -> verObservaciones());
        btnExportar.addActionListener(e -> exportarTxt());

        acciones.add(btnActualizar);
        acciones.add(btnAsignar);
        acciones.add(btnEstado);
        acciones.add(btnObs);
        acciones.add(btnRec);
        acciones.add(btnVerObs);
        acciones.add(btnExportar);

        add(new JLabel("Gestión de incidentes", SwingConstants.LEFT), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(acciones, BorderLayout.SOUTH);

        cargarTabla();
    }

    public void cargarTabla() {
        model.setRowCount(0);
        for (Incidente i : gestor.listarIncidentes()) {
            String usuario = i.getUsuario().getCedula();
            String analista = (i.getAnalistaAsignado() == null) ? "N/A" : i.getAnalistaAsignado().getId();
            model.addRow(new Object[]{
                    i.getId(),
                    i.getTipo(),
                    i.getSeveridad(),
                    i.getEstado(),
                    usuario,
                    analista
            });
        }
    }

    private String getIdSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return null;
        return model.getValueAt(fila, 0).toString();
    }

    private void asignarAnalista() {
        String idInc = getIdSeleccionado();
        if (idInc == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un incidente en la tabla.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idAnalista = JOptionPane.showInputDialog(this, "Ingrese ID de analista (ej: A1, A2, A3):");
        if (idAnalista == null) return;

        try {
            gestor.asignarAnalista(idInc, idAnalista.trim());
            cargarTabla();
            JOptionPane.showMessageDialog(this, "Analista asignado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cambiarEstado() {
        String idInc = getIdSeleccionado();
        if (idInc == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un incidente en la tabla.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EstadoIncidente nuevo = (EstadoIncidente) JOptionPane.showInputDialog(
                this,
                "Seleccione el nuevo estado:",
                "Cambiar estado",
                JOptionPane.QUESTION_MESSAGE,
                null,
                EstadoIncidente.values(),
                EstadoIncidente.EN_PROCESO
        );

        if (nuevo == null) return;

        try {
            gestor.cambiarEstado(idInc, nuevo);
            cargarTabla();
            JOptionPane.showMessageDialog(this, "Estado actualizado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarObservacion() {
        String idInc = getIdSeleccionado();
        if (idInc == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un incidente en la tabla.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextArea area = new JTextArea(5, 30);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        int ok = JOptionPane.showConfirmDialog(
                this,
                new JScrollPane(area),
                "Ingrese observación",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (ok != JOptionPane.OK_OPTION) return;

        try {
            gestor.agregarObservacion(idInc, area.getText());
            cargarTabla();
            JOptionPane.showMessageDialog(this, "Observación agregada.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            verObservaciones();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarRecomendacion() {
        String idInc = getIdSeleccionado();
        if (idInc == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un incidente en la tabla.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Incidente inc = gestor.buscarIncidentePorId(idInc);
            String rec = gestor.recomendarAccion(inc.getTipo(), inc.getSeveridad());

            JOptionPane.showMessageDialog(this,
                    "Recomendación para " + inc.getId() + ":\n" + rec,
                    "Recomendación",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarTxt() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar reporte de incidentes");
        chooser.setSelectedFile(new java.io.File("reporte_incidentes.txt"));

        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        try {
            gestor.exportarIncidentesTxt(chooser.getSelectedFile());
            JOptionPane.showMessageDialog(this, "Reporte exportado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void verObservaciones() {
        String idInc = getIdSeleccionado();
        if (idInc == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un incidente en la tabla.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Incidente inc = gestor.buscarIncidentePorId(idInc);

            StringBuilder sb = new StringBuilder();
            if (inc.getObservaciones().isEmpty()) {
                sb.append("Este incidente no tiene observaciones registradas.");
            } else {
                for (Observacion o : inc.getObservaciones()) {
                    sb.append(o.getFecha())
                            .append(" - ")
                            .append(o.getDetalle())
                            .append("\n");
                }
            }

            JTextArea area = new JTextArea(sb.toString(), 12, 50);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);

            JScrollPane scroll = new JScrollPane(area);

            JOptionPane.showMessageDialog(
                    this,
                    scroll,
                    "Observaciones - " + inc.getId(),
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
