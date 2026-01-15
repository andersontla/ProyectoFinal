package cliente;

import negocio.GestorIncidentes;
import modelo.Analista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PanelAnalistas extends JPanel {

    private final GestorIncidentes gestor;
    private final DefaultTableModel model;

    public PanelAnalistas(GestorIncidentes gestor) {
        this.gestor = gestor;
        setLayout(new BorderLayout(10, 10));

        model = new DefaultTableModel(new String[]{"ID", "Nombre", "Especialidad", "Disponible"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable tabla = new JTable(model);
        tabla.setRowHeight(24);

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(e -> cargarTabla());

        add(new JLabel("Analistas", SwingConstants.LEFT), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(btnActualizar, BorderLayout.SOUTH);

        cargarTabla();
    }

    public void cargarTabla() {
        model.setRowCount(0);
        for (Analista a : gestor.listarAnalistas()) {
            model.addRow(new Object[]{a.getId(), a.getNombre(), a.getEspecialidad(), a.getDisponibilidadTexto()
            });
        }
    }
}
