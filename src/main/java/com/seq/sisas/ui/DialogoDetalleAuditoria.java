package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.RegistroAuditoria; // Entidad de evento de auditoría.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Dimension; // Medidas fijas.
import java.awt.FlowLayout; // Fila de botones.
import java.awt.GridBagConstraints; // Reglas de colocación.
import java.awt.GridBagLayout; // Diseño de etiquetas y campos.
import java.awt.Insets; // Márgenes entre celdas.
import javax.swing.BorderFactory; // Bordes y rellenos.
import javax.swing.JButton; // Botón.
import javax.swing.JFrame; // Ventana con minimizar, maximizar y cerrar.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JScrollPane; // Scroll del detalle.
import javax.swing.JTextArea; // Detalle completo con ajuste de línea.
import javax.swing.JTextField; // Campos de solo lectura.

/**
 * DialogoDetalleAuditoria: ventana de detalle de un evento de auditoría.
 * CONEXIONES:
 * - Es abierta con doble clic desde com.seq.sisas.ui.VentanaAuditoria.
 * - Solo lee el RegistroAuditoria recibido; no toca la base de datos.
 * - Es JFrame (no diálogo) para tener minimizar, maximizar y cerrar, y se
 *   reutiliza una sola instancia: doble clic en otro renglón actualiza el
 *   contenido y la trae al frente. PASO 118.
 */
public class DialogoDetalleAuditoria extends JFrame { // Hereda de JFrame.

    // ====== MEDIDAS EDITABLES (en píxeles) ======
    private static final int ANCHO_VENTANA = 560; // Ancho de la ventana de detalle.
    private static final int ALTO_VENTANA = 420; // Alto de la ventana de detalle.
    private static final int ANCHO_BOTON = 120; // Ancho de Aceptar/Cerrar.
    private static final int ALTO_BOTON = 32; // Alto de Aceptar/Cerrar.
    // ============================================

    private JTextField txtId; // ID del evento.
    private JTextField txtFechaHora; // Fecha y hora del evento.
    private JTextField txtResponsable; // Quién hizo la acción.
    private JTextField txtAccion; // Acción registrada.
    private JTextArea txtDetalle; // Detalle completo, sin cortarse.

    // Constructor: arma la ventana; el contenido se pone con mostrar().
    public DialogoDetalleAuditoria(JFrame owner) { // Recibe la ventana padre para centrarse.
        setTitle("SISAS - Detalle de Auditoría"); // Título de la ventana.
        setSize(ANCHO_VENTANA, ALTO_VENTANA); // Tamaño cómodo, no pantalla completa.
        setMinimumSize(new Dimension(420, 320)); // No se puede achicar de más.
        setLocationRelativeTo(owner); // Centrada sobre la ventana de auditoría.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // La X cierra solo esta ventana.

        // --- Datos cortos del evento (solo lectura, se pueden copiar) ---
        txtId = campoLectura(); // Campo ID.
        txtFechaHora = campoLectura(); // Campo fecha y hora.
        txtResponsable = campoLectura(); // Campo responsable.
        txtAccion = campoLectura(); // Campo acción.

        JPanel panelDatos = new JPanel(new GridBagLayout()); // Etiquetas a la izquierda, campos a la derecha.
        panelDatos.setBorder(BorderFactory.createEmptyBorder(12, 14, 6, 14)); // Relleno alrededor.
        agregarFila(panelDatos, 0, "ID:", txtId); // Fila ID.
        agregarFila(panelDatos, 1, "Fecha y Hora:", txtFechaHora); // Fila fecha.
        agregarFila(panelDatos, 2, "Responsable:", txtResponsable); // Fila responsable.
        agregarFila(panelDatos, 3, "Acción:", txtAccion); // Fila acción.
        add(panelDatos, BorderLayout.NORTH); // Datos arriba.

        // --- Detalle completo con ajuste de línea y scroll ---
        txtDetalle = new JTextArea(); // Área del detalle.
        txtDetalle.setEditable(false); // Solo lectura: la auditoría no se altera.
        txtDetalle.setLineWrap(true); // Ajusta el texto al ancho, sin cortarse.
        txtDetalle.setWrapStyleWord(true); // Corta por palabras completas.
        txtDetalle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 15)); // Letra legible.
        txtDetalle.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10)); // Relleno interior.
        JPanel panelDetalle = new JPanel(new BorderLayout()); // Etiqueta + área.
        panelDetalle.setBorder(BorderFactory.createEmptyBorder(0, 14, 6, 14)); // Relleno alrededor.
        panelDetalle.add(new JLabel("Detalle:"), BorderLayout.NORTH); // Etiqueta del detalle.
        panelDetalle.add(new JScrollPane(txtDetalle), BorderLayout.CENTER); // Área con scroll.
        add(panelDetalle, BorderLayout.CENTER); // Detalle al centro, se adapta al maximizar.

        // --- Botones Aceptar y Cerrar (ambos cierran la ventana) ---
        JButton btnAceptar = new JButton("Aceptar"); // Botón principal.
        btnAceptar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.
        btnAceptar.addActionListener(e -> dispose()); // Cierra la ventana.
        JButton btnCerrar = new JButton("Cerrar"); // Botón secundario.
        btnCerrar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.
        btnCerrar.addActionListener(e -> dispose()); // Cierra la ventana.
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8)); // Botones a la derecha.
        panelBotones.add(btnAceptar); // Agrega aceptar.
        panelBotones.add(btnCerrar); // Agrega cerrar.
        add(panelBotones, BorderLayout.SOUTH); // Botones abajo.
    } // Fin del constructor.

    // Crea un campo de texto de solo lectura.
    private JTextField campoLectura() { // Campo listo para mostrar datos.
        JTextField campo = new JTextField(); // Campo vacío.
        campo.setEditable(false); // No se puede modificar.
        campo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 15)); // Letra legible.
        return campo; // Devuelve el campo.
    } // Fin de campoLectura.

    // Agrega una fila etiqueta + campo al panel de datos.
    private void agregarFila(JPanel panel, int fila, String etiqueta, JTextField campo) { // Fila del formulario.
        GridBagConstraints gbc = new GridBagConstraints(); // Reglas de colocación.
        gbc.insets = new Insets(4, 0, 4, 8); // Márgenes de la celda.
        gbc.anchor = GridBagConstraints.WEST; // Todo pegado a la izquierda.
        gbc.gridx = 0; gbc.gridy = fila; // Etiqueta en la columna 0.
        panel.add(new JLabel(etiqueta), gbc); // Agrega la etiqueta.
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; // Campo estirable.
        panel.add(campo, gbc); // Agrega el campo.
    } // Fin de agregarFila.

    // Muestra el evento recibido y trae la ventana al frente.
    public void mostrar(RegistroAuditoria r) { // Actualiza el contenido.
        txtId.setText(String.valueOf(r.getId())); // ID del evento.
        txtFechaHora.setText(r.getFechaHora()); // Fecha y hora.
        txtResponsable.setText(r.getResponsable()); // Responsable.
        txtAccion.setText(r.getAccion()); // Acción.
        txtDetalle.setText(r.getDetalle() == null ? "" : r.getDetalle()); // Detalle completo.
        txtDetalle.setCaretPosition(0); // Empieza a leer desde arriba.
        setVisible(true); // Muestra la ventana.
        toFront(); // La trae al frente si ya estaba abierta.
        requestFocus(); // Le da el foco.
    } // Fin de mostrar.
} // Fin de la clase DialogoDetalleAuditoria.
