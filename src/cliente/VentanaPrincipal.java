package cliente;

import negocio.GestorIncidentes;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    private final GestorIncidentes gestor;

    public VentanaPrincipal() {
        this.gestor = new GestorIncidentes();
        configurarVentana();
        construirUI();
    }

    private void configurarVentana() {
        setTitle("SIAI - Sistema de Incidentes");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
    }

    private void construirUI() {
        JTabbedPane tabs = new JTabbedPane();

        PanelRegistro panelRegistro = new PanelRegistro(gestor);
        PanelIncidentes panelIncidentes = new PanelIncidentes(gestor);
        PanelAnalistas panelAnalistas = new PanelAnalistas(gestor);

        // Para que al registrar/actualizar se refresquen tablas
        panelRegistro.setOnOperacionExitosa(panelIncidentes::cargarTabla);
        panelRegistro.setOnOperacionExitosa(panelAnalistas::cargarTabla);

        tabs.addTab("Registrar Incidente", panelRegistro);
        tabs.addTab("Incidentes", panelIncidentes);
        tabs.addTab("Analistas", panelAnalistas);

        add(tabs, BorderLayout.CENTER);
    }
}
