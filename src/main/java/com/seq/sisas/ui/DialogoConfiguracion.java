package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.utilidad.ConfiguracionSistema; // Lectura/escritura de la configuración.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Dimension; // Medidas fijas.
import java.awt.FlowLayout; // Fila que no estira.
import java.awt.GridBagConstraints; // Reglas de GridBagLayout.
import java.awt.GridBagLayout; // Diseño que no estira.
import java.awt.Insets; // Márgenes.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import javax.swing.JButton; // Botón.
import javax.swing.JDialog; // Ventana modal.
import javax.swing.JFrame; // Ventana padre.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JTextField; // Campo de texto.

/**
 * DialogoConfiguracion (corregido): casillas anchas y editables sin depender de copias parciales.
 * PASO 75: tamaño automático con pack() y campos flexibles. Antes tenía tamaño
 * fijo (470x230) y campos fijos de 320x26: con la letra 15 del tema, las etiquetas
 * son más anchas y el contenido no cabía, así que GridBagLayout aplastaba los
 * campos hasta dejarlos como rayitas. Ahora el diálogo se ajusta a su contenido
 * y los campos se estiran en vez de aplastarse.
 * CONEXIONES:
 * - Es abierto desde el menú Reportes de com.seq.sisas.ui.VentanaPrincipal.
 * - Lee y escribe com.seq.sisas.utilidad.ConfiguracionSistema.
 */
public class DialogoConfiguracion extends JDialog { // Hereda de JDialog (modal).

    // ====== MEDIDAS EDITABLES (en píxeles) ======
    private static final int ANCHO_BOTON = 110; // Ancho fijo de los botones.
    private static final int ALTO_BOTON = 30; // Alto fijo de los botones.
    private static final int ESPACIO = 6; // Margen entre componentes.
    // ============================================

    private JTextField txtNombre; // Campo del nombre de la directora.
    private JTextField txtCargo; // Campo del cargo de la directora.
    private JTextField txtLema; // Campo del lema anual del oficio.

    // Constructor: owner = ventana principal.
    public DialogoConfiguracion(JFrame owner) { // Recibe al padre.
        super(owner, true); // true = modal.
        setTitle("Configuración de Firma, Cargo y Lema Anual"); // Título del diálogo.

        // Constructor con 30 columnas: garantiza ancho aunque falle cualquier otra medida.
        // Sin tamaño fijo: el campo toma su alto de la letra 15 (ya no se corta el texto).
        txtNombre = new JTextField(30); // Campo de nombre con ancho base de 30 columnas.
        txtNombre.setText(ConfiguracionSistema.obtenerNombreDirectora()); // Carga el nombre actual.

        txtCargo = new JTextField(30); // Campo de cargo con ancho base de 30 columnas.
        txtCargo.setText(ConfiguracionSistema.obtenerCargoDirectora()); // Carga el cargo actual.

        txtLema = new JTextField(30); // Campo de lema con ancho base de 30 columnas.
        txtLema.setText(ConfiguracionSistema.obtenerLemaAnual()); // Carga el lema actual.

        JPanel panel = new JPanel(new GridBagLayout()); // Cuadrícula que no estira.
        GridBagConstraints gbc = new GridBagConstraints(); // Reglas de colocación.
        gbc.insets = new Insets(ESPACIO, ESPACIO, ESPACIO, ESPACIO); // Margen uniforme.

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST; // Etiqueta a la derecha.
        panel.add(new JLabel("Nombre de la directora:"), gbc); // Etiqueta de nombre.
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST; // Campo flexible: se estira, no se aplasta.
        panel.add(txtNombre, gbc); // Campo de nombre.

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST; // Etiqueta a la derecha.
        panel.add(new JLabel("Cargo:"), gbc); // Etiqueta de cargo.
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST; // Campo flexible: se estira, no se aplasta.
        panel.add(txtCargo, gbc); // Campo de cargo.

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST; // Etiqueta a la derecha.
        panel.add(new JLabel("Lema anual:"), gbc); // Etiqueta de lema.
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST; // Campo flexible: se estira, no se aplasta.
        panel.add(txtLema, gbc); // Campo de lema.

        JButton btnGuardar = new JButton("Guardar"); // Botón guardar.
        btnGuardar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.
        JButton btnCancelar = new JButton("Cancelar"); // Botón cancelar.
        btnCancelar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.
        JPanel panelBotones = new JPanel(new FlowLayout()); // Fila centrada.
        panelBotones.add(btnGuardar); // Agrega guardar.
        panelBotones.add(btnCancelar); // Agrega cancelar.

        add(panel, BorderLayout.CENTER); // Cuadrícula al centro.
        add(panelBotones, BorderLayout.SOUTH); // Botones abajo.

        pack(); // Tamaño automático según el contenido (letra 15 incluida).
        setLocationRelativeTo(owner); // Centra sobre el padre (después de pack).

        btnGuardar.addActionListener(new ActionListener() { // Escucha clic en guardar.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                try { // Intenta escribir el archivo.
                    ConfiguracionSistema.guardar(txtNombre.getText().trim(), txtCargo.getText().trim()); // Guarda nombre y cargo.
                    ConfiguracionSistema.guardarLemaAnual(txtLema.getText().trim()); // Guarda el lema anual.
                    JOptionPane.showMessageDialog(DialogoConfiguracion.this, "Configuración guardada.\nLas próximas hojas y oficios la usarán.", "Éxito", JOptionPane.INFORMATION_MESSAGE); // Confirma.
                    dispose(); // Cierra el diálogo.
                } catch (Exception ex) { // Captura error de archivo.
                    JOptionPane.showMessageDialog(DialogoConfiguracion.this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Muestra error.
                } // Fin del catch.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnCancelar.addActionListener(new ActionListener() { // Escucha clic en cancelar.
            @Override
            public void actionPerformed(ActionEvent e) { dispose(); } // Cierra sin guardar.
        }); // Fin del listener.
    } // Fin del constructor.
} // Fin de la clase DialogoConfiguracion.
