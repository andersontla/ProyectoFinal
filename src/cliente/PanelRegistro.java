package cliente;

import negocio.GestorIncidentes;
import modelo.*;

import javax.swing.*;
import java.awt.*;

public class PanelRegistro extends JPanel {

    private final GestorIncidentes gestor;

    private Runnable onOperacionExitosa;

    private JTextField txtCedula;
    private JTextField txtNombres;
    private JTextField txtCorreo;
    private JComboBox<TipoIncidente> cbTipo;
    private JComboBox<Severidad> cbSeveridad;
    private JTextArea txtDescripcion;

    public PanelRegistro(GestorIncidentes gestor) {
        this.gestor = gestor;
        setLayout(new BorderLayout(10, 10));
        construirUI();
    }

    public void setOnOperacionExitosa(Runnable r) {
        this.onOperacionExitosa = r;
    }

    private void construirUI() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        txtCedula = new JTextField();
        txtNombres = new JTextField();
        txtCorreo = new JTextField();
        cbTipo = new JComboBox<>(TipoIncidente.values());
        cbSeveridad = new JComboBox<>(Severidad.values());
        txtDescripcion = new JTextArea(4, 20);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);

        int y = 0;

        agregarFila(form, gbc, y++, "Cédula:", txtCedula);
        agregarFila(form, gbc, y++, "Nombres:", txtNombres);
        agregarFila(form, gbc, y++, "Correo:", txtCorreo);
        agregarFila(form, gbc, y++, "Tipo:", cbTipo);
        agregarFila(form, gbc, y++, "Severidad:", cbSeveridad);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1;
        form.add(new JLabel("Descripción:"), gbc);
        gbc.gridx = 1; gbc.gridy = y; gbc.gridwidth = 1;
        form.add(new JScrollPane(txtDescripcion), gbc);

        JButton btnRegistrar = new JButton("Registrar Incidente");
        btnRegistrar.addActionListener(e -> registrar());

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.add(btnRegistrar);

        add(new JLabel("Registro de incidentes (SIAI)", SwingConstants.LEFT), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(acciones, BorderLayout.SOUTH);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int y, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = y;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1; gbc.gridy = y;
        panel.add(comp, gbc);
    }

    private void registrar() {
        try {
            Usuario u = new Usuario(
                    txtCedula.getText(),
                    txtNombres.getText(),
                    txtCorreo.getText()
            );

            TipoIncidente tipo = (TipoIncidente) cbTipo.getSelectedItem();
            Severidad severidad = (Severidad) cbSeveridad.getSelectedItem();
            String desc = txtDescripcion.getText();

            Incidente inc = gestor.registrarIncidente(u, tipo, severidad, desc);

            JOptionPane.showMessageDialog(this,
                    "Incidente registrado correctamente.\nID: " + inc.getId(),
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);

            limpiar();

            if (onOperacionExitosa != null) onOperacionExitosa.run();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar() {
        txtCedula.setText("");
        txtNombres.setText("");
        txtCorreo.setText("");
        txtDescripcion.setText("");
        cbTipo.setSelectedIndex(0);
        cbSeveridad.setSelectedIndex(0);
    }
}
