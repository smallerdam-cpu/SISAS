package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.Estudiante; // Alumno al que se le carga el historial.
import com.seq.sisas.servicio.ServicioAsistencia; // Lógica de negocio de la carga manual.
import com.seq.sisas.utilidad.FormatoFecha; // Auto-formato aaaa-mm-dd.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Dimension; // Medidas fijas.
import java.awt.FlowLayout; // Fila que no estira.
import java.awt.GridBagConstraints; // Reglas de GridBagLayout.
import java.awt.GridBagLayout; // Diseño que no estira.
import java.awt.Insets; // Márgenes.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import java.sql.SQLException; // Errores de BD.
import java.time.LocalDate; // Avance de fecha al guardar.
import javax.swing.JButton; // Botón.
import javax.swing.JFrame; // Ventana padre.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JTextField; // Campos de texto.

/**
 * DialogoAsistenciaManual: carga días de la hoja firmada a un alumno ya registrado.
 * PASO 75: tamaño automático con pack() y campos flexibles. Tenía el mismo
 * problema que Configuración: tamaño fijo (450x320) y campos fijos de 220x26;
 * con la letra 15 del tema, GridBagLayout aplastaba los campos. Ahora el
 * diálogo se ajusta a su contenido y los campos se estiran.
 * CONEXIONES:
 * - Es abierto desde el menú de 3 puntos de com.seq.sisas.ui.VentanaGestionEstudiantes.
 * - Usa com.seq.sisas.servicio.ServicioAsistencia.registrarAsistenciaManual.
 */
public class DialogoAsistenciaManual extends JFrame { // Hereda de JFrame (con minimizar).

    // ====== MEDIDAS EDITABLES (en píxeles) ======
    private static final int ANCHO_BOTON = 130; // Ancho fijo de botones.
    private static final int ALTO_BOTON = 30; // Alto fijo de botones.
    private static final int ESPACIO = 6; // Margen entre componentes.
    // ============================================

    private JTextField txtFecha; // Fecha del día aaaa-mm-dd.
    private JTextField txtEntrada; // Hora de entrada HH:mm.
    private JTextField txtSalida; // Hora de salida HH:mm.
    private JLabel lblResultado; // Mensaje del último día guardado.
    private ServicioAsistencia servicio; // Lógica de negocio.
    private Estudiante estudiante; // Alumno al que se le carga el historial.
    private Integer adminId; // Admin que carga el historial.

    // Constructor: recibe alumno seleccionado y admin logueado.
    public DialogoAsistenciaManual(JFrame owner, Estudiante estudiante, Integer adminId) { // Recibe dependencias.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo este diálogo.
        this.estudiante = estudiante; // Guarda al alumno.
        this.adminId = adminId; // Guarda al admin.
        this.servicio = new ServicioAsistencia(); // Crea el servicio.

        setTitle("Registrar asistencia manual"); // Título del diálogo.

        JLabel lblInfo = new JLabel("<html>Alumno: " + estudiante.getNombreCompleto() + // Muestra al alumno afectado.
            "<br>Carga los días de su hoja firmada, uno por uno.</html>"); // Explica el uso.

        // 20 columnas: ancho natural con la letra 15, sin tamaño fijo (ya no se corta el texto).
        txtFecha = new JTextField(20); // Campo de fecha.
        FormatoFecha.aplicar(txtFecha); // Guion automático aaaa-mm-dd.
        txtEntrada = new JTextField(20); // Campo de entrada.
        txtSalida = new JTextField(20); // Campo de salida.
        lblResultado = new JLabel(" "); // Mensaje vacío al inicio.

        JPanel panel = new JPanel(new GridBagLayout()); // Cuadrícula que no estira.
        GridBagConstraints gbc = new GridBagConstraints(); // Reglas de colocación.
        gbc.insets = new Insets(ESPACIO, ESPACIO, ESPACIO, ESPACIO); // Margen uniforme.

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST; // Información en 2 columnas.
        panel.add(lblInfo, gbc); // Muestra alumno y explicación.
        gbc.gridwidth = 1; // Vuelve a una columna.

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST; // Etiqueta a la derecha.
        panel.add(new JLabel("Fecha (*) aaaa-mm-dd:"), gbc); // Etiqueta de fecha.
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST; // Campo flexible: se estira, no se aplasta.
        panel.add(txtFecha, gbc); // Campo de fecha.

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST; // Etiqueta a la derecha.
        panel.add(new JLabel("Hora entrada (*) HH:mm:"), gbc); // Etiqueta de entrada.
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST; // Campo flexible: se estira, no se aplasta.
        panel.add(txtEntrada, gbc); // Campo de entrada.

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST; // Etiqueta a la derecha.
        panel.add(new JLabel("Hora salida (*) HH:mm:"), gbc); // Etiqueta de salida.
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST; // Campo flexible: se estira, no se aplasta.
        panel.add(txtSalida, gbc); // Campo de salida.

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST; // Resultado en 2 columnas.
        panel.add(lblResultado, gbc); // Mensaje del último día.
        gbc.gridwidth = 1; // Vuelve a una columna.

        JButton btnGuardar = new JButton("Guardar día"); // Botón guardar día.
        btnGuardar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.
        JButton btnCerrar = new JButton("Cerrar"); // Botón cerrar.
        btnCerrar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.
        JPanel panelBotones = new JPanel(new FlowLayout()); // Fila centrada.
        panelBotones.add(btnGuardar); // Agrega guardar día.
        panelBotones.add(btnCerrar); // Agrega cerrar.

        add(panel, BorderLayout.CENTER); // Cuadrícula al centro.
        add(panelBotones, BorderLayout.SOUTH); // Botones abajo.

        pack(); // Tamaño automático según el contenido (letra 15 incluida).
        setLocationRelativeTo(owner); // Centra sobre el padre (después de pack).

        btnGuardar.addActionListener(new ActionListener() { // Escucha clic en guardar.
            @Override
            public void actionPerformed(ActionEvent e) { guardarDia(); } // Guarda el día.
        }); // Fin del listener.

        btnCerrar.addActionListener(new ActionListener() { // Escucha clic en cerrar.
            @Override
            public void actionPerformed(ActionEvent e) { dispose(); } // Cierra el diálogo.
        }); // Fin del listener.
    } // Fin del constructor.

    // Normaliza "8:00" a "08:00" para que LocalTime lo acepte.
    private String normalizarHora(String hora) { // Recibe la hora escrita.
        hora = hora.trim(); // Limpia espacios.
        if (hora.matches("\\d:\\d\\d")) { return "0" + hora; } // Un dígito: agrega el cero.
        return hora; // Devuelve como está.
    } // Fin de normalizarHora.

    // Guarda el día y prepara la fecha siguiente para cargar otro renglón.
    private void guardarDia() { // Procesa el día.
        String fecha = txtFecha.getText().trim(); // Lee la fecha.
        if (fecha.isEmpty()) { // Fecha obligatoria.
            JOptionPane.showMessageDialog(this, "La fecha es obligatoria.", "Validacion", JOptionPane.WARNING_MESSAGE); // Avisa.
            return; // Corta ejecución.
        } // Fin de validación de fecha.
        String entrada = normalizarHora(txtEntrada.getText()); // Lee y normaliza la entrada.
        String salida = normalizarHora(txtSalida.getText()); // Lee y normaliza la salida.
        try { // Intenta guardar el día.
            String msg = servicio.registrarAsistenciaManual(estudiante.getId(), fecha, entrada, salida, adminId); // Guarda el día.
            lblResultado.setText(msg); // Muestra el resultado con el total.
            if (msg.startsWith("Día ")) { // Solo si se guardó...
                txtEntrada.setText(""); // Limpia la entrada.
                txtSalida.setText(""); // Limpia la salida.
                try { txtFecha.setText(LocalDate.parse(fecha).plusDays(1).toString()); } catch (Exception ex) { } // Avanza un día.
                txtEntrada.requestFocus(); // Vuelve a la entrada para el siguiente renglón.
            } // Fin de avance al siguiente día.
        } catch (SQLException ex) { // Error de base de datos.
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Muestra el motivo exacto.
        } // Fin del catch.
    } // Fin de guardarDia.
} // Fin de la clase DialogoAsistenciaManual.
