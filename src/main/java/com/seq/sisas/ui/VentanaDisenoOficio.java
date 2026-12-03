package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import java.awt.BorderLayout; // Diseño principal.
import javax.swing.JFrame; // Ventana.
import javax.swing.JScrollPane; // Desplazamiento.

/**
 * VentanaDisenoOficio: ventana del diseñador del oficio de aceptación.
 * CONEXIONES:
 * - Muestra com.seq.sisas.ui.PanelDisenoOficio.
 * - Se abre desde el menú Reportes de com.seq.sisas.ui.VentanaPrincipal.
 */
public class VentanaDisenoOficio extends JFrame { // Hereda de JFrame.

    // Constructor: arma la ventana con el lienzo.
    public VentanaDisenoOficio() { // Sin parámetros.
        setTitle("SISAS - Diseñar Oficio de Aceptación"); // Título.
        setSize(780, 1000); // Tamaño de la ventana.
        setLocationRelativeTo(null); // Centra en pantalla.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana.
        add(new JScrollPane(new PanelDisenoOficio()), BorderLayout.CENTER); // Lienzo con desplazamiento.
    } // Fin del constructor.
} // Fin de la clase VentanaDisenoOficio.