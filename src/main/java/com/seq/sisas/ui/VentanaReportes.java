package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.utilidad.RenderCeldasTabla; // Filas alternadas estilo Excel.

import com.seq.sisas.modelo.Administrador; // Entidad del admin responsable.
import com.seq.sisas.modelo.Asistencia; // Entidad de movimiento.
import com.seq.sisas.modelo.Estudiante; // Entidad de alumno.
import com.seq.sisas.servicio.ServicioEstudiante; // Servicio para listar/buscar alumnos.
import com.seq.sisas.servicio.ServicioReportes; // Servicio de reportes y Excel.
import com.seq.sisas.utilidad.GestorVentanas; // Guardia de una sola tarea abierta.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Dimension; // Medidas fijas en píxeles.
import java.awt.FlowLayout; // Diseño en fila que no estira componentes.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import java.awt.event.WindowAdapter; // Escuchador de cierre de ventana.
import java.awt.event.WindowEvent; // Evento de cierre.
import java.sql.SQLException; // Errores de BD.
import java.util.List; // Listas en memoria.
import javax.swing.BorderFactory; // Bordes y rellenos.
import javax.swing.JButton; // Botón.
import javax.swing.JComboBox; // Desplegable de resultados de búsqueda.
import javax.swing.JFrame; // Ventana.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JScrollPane; // Scroll para la tabla.
import javax.swing.JTable; // Tabla visual.
import javax.swing.JTextField; // Campos de texto.
import javax.swing.event.DocumentEvent; // Evento de escritura.
import javax.swing.event.DocumentListener; // Escuchador de escritura en vivo.
import javax.swing.table.DefaultTableModel; // Modelo de la tabla.

/**
 * VentanaReportes: controles con medidas fijas; tabla de movimientos adaptable.
 * PASO 116: el desplegable muestra nombre, tipo, nivel y folio sin cortarse, y
 * una línea de información sobre la tabla dice de quién son los movimientos
 * (nivel, tipo, folio, escuela, horas y estado), para no confundir los dos
 * folios de un alumno con Servicio y Prácticas.
 * CONEXIONES:
 * - Es abierta por com.seq.sisas.ui.VentanaPrincipal.
 * - Usa ServicioEstudiante para buscar alumnos y llenar el combo.
 * - Usa ServicioReportes para consultar movimientos y exportar a Excel.
 */
public class VentanaReportes extends JFrame { // Hereda de JFrame.

    // ====== MEDIDAS EDITABLES (en píxeles) ======
    private static final int ANCHO_BUSCADOR = 150; // Ancho fijo de la barra de búsqueda.
    private static final int ANCHO_COMBO = 420; // Ancho del desplegable: nombre, tipo, nivel y folio sin cortarse.
    private static final int ANCHO_FECHA = 90; // Ancho fijo de los campos Desde/Hasta.
    private static final int ALTO_CAMPO = 26; // Alto fijo de todos los campos.
    private static final int ANCHO_BOTON = 130; // Ancho fijo de Consultar/Exportar.
    private static final int ALTO_BOTON = 30; // Alto fijo de Consultar/Exportar.
    private static final int ALTO_FILA_TABLA = 28; // Alto de cada fila de la tabla.
    // ============================================

    private ServicioReportes servicioReportes; // Lógica de reportes.
    private ServicioEstudiante servicioEstudiante; // Lógica de alumnos.
    private List<Estudiante> listaEstudiantes; // Resultados de búsqueda en memoria.
    private List<Asistencia> listaAsistencias; // Movimientos consultados actualmente.
    private JTextField txtBusqueda; // Barra de búsqueda por nombre/apellidos/CURP.
    private JComboBox<String> comboEstudiantes; // Desplegable con coincidencias.
    private JTextField txtDesde; // Filtro de fecha inicial.
    private JTextField txtHasta; // Filtro de fecha final.
    private DefaultTableModel modelo; // Modelo de la tabla visual.
    private JTable tabla; // Tabla de movimientos.
    private JLabel lblTotal; // Etiqueta con el total de horas del periodo.
    private JLabel lblInfoEstudiante; // Línea sobre la tabla: de quién son los movimientos.

    // Constructor: recibe al administrador responsable.
    public VentanaReportes(Administrador admin) { // Recibe al admin.
        this.servicioReportes = new ServicioReportes(); // Inicializa servicio de reportes.
        this.servicioEstudiante = new ServicioEstudiante(); // Inicializa servicio de alumnos.

        setTitle("SISAS - Reportes"); // Título de la ventana.
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Pantalla completa.

        // --- Controles superiores con medida fija ---
        txtBusqueda = new JTextField(); // Barra de búsqueda sin columnas.
        txtBusqueda.setPreferredSize(new Dimension(ANCHO_BUSCADOR, ALTO_CAMPO)); // Medida fija.
        comboEstudiantes = new JComboBox<>(); // Combo de coincidencias.
        comboEstudiantes.setPreferredSize(new Dimension(ANCHO_COMBO, ALTO_CAMPO)); // Medida fija.
        txtDesde = new JTextField(); // Campo fecha inicial.
        txtDesde.setPreferredSize(new Dimension(ANCHO_FECHA, ALTO_CAMPO)); // Medida fija.
        txtHasta = new JTextField(); // Campo fecha final.
        txtHasta.setPreferredSize(new Dimension(ANCHO_FECHA, ALTO_CAMPO)); // Medida fija.
        lblTotal = new JLabel("Total del periodo: -"); // Etiqueta de total inicial.
        lblInfoEstudiante = new JLabel(" "); // Línea de información del alumno seleccionado.
        lblInfoEstudiante.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 15)); // Letra grande y clara.
        lblInfoEstudiante.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10)); // Relleno alrededor.

        actualizarCombo(); // Carga inicial: muestra todos los alumnos.

        JButton btnConsultar = new JButton("Consultar"); // Botón de consulta.
        btnConsultar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.
        JButton btnVistaPrevia = new JButton("Vista Previa"); // Botón que abre la hoja oficial.
        btnVistaPrevia.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.

        JPanel panelSuperior = new JPanel(new FlowLayout()); // Fila que no estira componentes.
        panelSuperior.add(new JLabel("Buscar:")); // Etiqueta de búsqueda.
        panelSuperior.add(txtBusqueda); // Agrega barra de búsqueda.
        panelSuperior.add(new JLabel("Estudiante:")); // Etiqueta del combo.
        panelSuperior.add(comboEstudiantes); // Agrega combo de coincidencias.
        panelSuperior.add(new JLabel("Desde:")); // Etiqueta fecha inicial.
        panelSuperior.add(txtDesde); // Agrega campo desde.
        panelSuperior.add(new JLabel("Hasta:")); // Etiqueta fecha final.
        panelSuperior.add(txtHasta); // Agrega campo hasta.
        panelSuperior.add(btnConsultar); // Agrega botón consultar.
        // panelSuperior.add(btnExportar); // Agrega botón exportar.
        panelSuperior.add(btnVistaPrevia); // Agrega botón de vista previa.

        // --- Tabla de movimientos (zona de datos: sí se adapta a la ventana) ---
        modelo = new DefaultTableModel() { // Modelo con celdas no editables.
            @Override
            public boolean isCellEditable(int row, int column) { // Sobrescribe edición.
                return false; // Solo lectura visual.
            } // Fin de isCellEditable.
        }; // Fin del modelo anónimo.
        modelo.setColumnIdentifiers(new String[] { "Fecha", "Entrada", "Salida", "Minutos", "Estado" }); // Encabezados.
        tabla = new JTable(modelo); // Crea la tabla.
        tabla.setDefaultRenderer(Object.class, new RenderCeldasTabla()); // Filas blanco/azul estilo Excel.
        tabla.setRowHeight(ALTO_FILA_TABLA); // Alto de fila fijo para lectura cómoda.
        JScrollPane scroll = new JScrollPane(tabla); // Scroll para muchos registros.

        JPanel panelNorte = new JPanel(new BorderLayout()); // Controles + línea de información.
        panelNorte.add(panelSuperior, BorderLayout.NORTH); // Controles arriba.
        panelNorte.add(lblInfoEstudiante, BorderLayout.SOUTH); // De quién es la tabla, siempre visible.
        add(panelNorte, BorderLayout.NORTH); // Zona superior completa.
        add(scroll, BorderLayout.CENTER); // Tabla al centro, adaptable.
        add(lblTotal, BorderLayout.SOUTH); // Total abajo.

        // La búsqueda recarga el combo de estudiantes en vivo con cada tecla.
        txtBusqueda.getDocument().addDocumentListener(new DocumentListener() { // Listener de escritura.
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarCombo();
            } // Al escribir.

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarCombo();
            } // Al borrar.

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarCombo();
            } // Al cambiar.
        }); // Fin del DocumentListener.

        comboEstudiantes.addActionListener(new ActionListener() { // Al cambiar de alumno...
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarInfo(); // ...la línea de información sigue al seleccionado.
                limpiarTabla(); // ...y la tabla vieja se borra para no confundirla con el nuevo.
            } // Fin de actionPerformed.
        }); // Fin del listener del combo.

        btnConsultar.addActionListener(new ActionListener() { // Escucha clic en consultar.
            @Override
            public void actionPerformed(ActionEvent e) {
                consultar();
            } // Ejecuta la consulta.
        }); // Fin del listener.

        btnVistaPrevia.addActionListener(new ActionListener() { // Escucha clic en vista previa.
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirVistaPrevia();
            } // Abre el visor oficial.
        }); // Fin del listener.
    } // Fin del constructor.

    // Rellena el combo con todos los alumnos o con las coincidencias de la
    // búsqueda.
    private void actualizarCombo() { // Recarga el combo.
        try { // Intenta leer la BD.
            String filtro = txtBusqueda.getText().trim(); // Lee el criterio.
            if (filtro.isEmpty()) { // Si no hay texto...
                listaEstudiantes = servicioEstudiante.listarEstudiantes(); // ...carga todos.
            } else { // Si hay texto...
                listaEstudiantes = servicioEstudiante.buscarEstudiantes(filtro); // ...carga coincidencias.
            } // Fin de evaluación de filtro.
            comboEstudiantes.removeAllItems(); // Limpia el combo.
            for (Estudiante e : listaEstudiantes) { // Recorre resultados.
                comboEstudiantes.addItem(e.getNombreCompleto() + " \u2014 " + tipoCompleto(e.getTipoServicio())
                        + " \u00b7 " + nivelTexto(e.getNivel()) + " [Folio " + e.getId() + "]"); // Nombre, tipo, nivel y
                                                                                                 // folio: los 2 folios de
                                                                                                 // un alumno se distinguen.
            } // Fin del recorrido.
            if (comboEstudiantes.getItemCount() > 0) {
                comboEstudiantes.setSelectedIndex(0);
            } // Selecciona el primero si hay resultados.
            actualizarInfo(); // La línea de información sigue al seleccionado.
        } catch (SQLException ex) { // Captura error de BD.
            JOptionPane.showMessageDialog(this, "Error al buscar estudiantes: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE); // Muestra error.
        } // Fin del catch.
    } // Fin de actualizarCombo.

    // Devuelve el estudiante seleccionado en el combo, o null si no hay.
    private Estudiante obtenerSeleccionado() { // Obtiene selección del combo.
        if (listaEstudiantes == null || listaEstudiantes.isEmpty()) {
            return null;
        } // No hay resultados.
        int indice = comboEstudiantes.getSelectedIndex(); // Índice seleccionado.
        if (indice < 0 || indice >= listaEstudiantes.size()) {
            return null;
        } // Protección de índices.
        return listaEstudiantes.get(indice); // Devuelve el objeto sincronizado.
    } // Fin de obtenerSeleccionado.

    // Nombre completo del tipo de servicio, como se lee en el oficio.
    private String tipoCompleto(String tipo) { // Convierte tipo a texto legible.
        if ("SERVICIO_SOCIAL".equals(tipo)) { return "Servicio Social"; } // Servicio social.
        if ("PRACTICAS_PROFESIONALES".equals(tipo)) { return "Prácticas Profesionales"; } // Prácticas.
        if ("ESTADIA_PROFESIONAL".equals(tipo)) { return "Estadía Profesional"; } // Estadía.
        if ("ESTANCIA_PROFESIONAL".equals(tipo)) { return "Estancia Profesional"; } // Estancia.
        return tipo == null || tipo.isEmpty() ? "Sin tipo" : tipo; // Tipo desconocido o vacío.
    } // Fin de tipoCompleto.

    // Nombre legible del nivel del alumno.
    private String nivelTexto(String nivel) { // Convierte nivel a texto legible.
        if ("SUPERIOR".equals(nivel)) { return "Superior"; } // Universidad.
        if ("MEDIA_SUPERIOR".equals(nivel)) { return "Media Superior"; } // Preparatoria.
        return nivel == null || nivel.isEmpty() ? "Sin nivel" : nivel; // Nivel desconocido o vacío.
    } // Fin de nivelTexto.

    // Horas sin decimales cuando son enteras (396 en vez de 396.00).
    private String formatoHoras(double horas) { // Formatea horas acumuladas.
        if (horas == Math.floor(horas)) { return String.valueOf((int) horas); } // Entero limpio.
        return String.format("%.2f", horas); // Con dos decimales.
    } // Fin de formatoHoras.

    // Pinta la línea de información del alumno seleccionado sobre la tabla.
    private void actualizarInfo() { // Sigue al combo.
        Estudiante sel = obtenerSeleccionado(); // Alumno actual del combo.
        if (sel == null) { // Sin selección...
            lblInfoEstudiante.setText("Sin estudiantes que coincidan con la búsqueda."); // ...avisa.
            return; // Nada más que pintar.
        } // Fin de validación.
        StringBuilder info = new StringBuilder(); // Texto que se va armando.
        info.append(sel.getNombreCompleto()); // Nombre.
        info.append("  \u00b7  ").append(nivelTexto(sel.getNivel())); // Nivel: Superior o Media Superior.
        info.append("  \u00b7  ").append(tipoCompleto(sel.getTipoServicio())); // Qué está realizando.
        info.append("  \u00b7  Folio ").append(sel.getId()); // Folio de este servicio.
        if (sel.getEscuela() != null && !sel.getEscuela().isEmpty()) { // Si tiene escuela...
            info.append("  \u00b7  ").append(sel.getEscuela()); // ...escuela.
        } // Fin de escuela.
        info.append("  \u00b7  Horas: ").append(formatoHoras(sel.getHorasAcumuladas()))
                .append(" de ").append(sel.getHorasRequeridas()); // Avance de horas.
        info.append("  \u00b7  Estado: ").append("FINALIZADO".equals(sel.getEstado()) ? "Finalizado" : "Activo"); // Estado.
        lblInfoEstudiante.setText(info.toString()); // Pinta la línea completa.
    } // Fin de actualizarInfo.

    // Borra la tabla y el total cuando cambia el alumno seleccionado.
    private void limpiarTabla() { // Evita confundir movimientos de otro folio.
        if (modelo != null) { modelo.setRowCount(0); } // Tabla vacía.
        listaAsistencias = null; // Ya no hay consulta válida para Vista Previa.
        if (lblTotal != null) { lblTotal.setText("Total del periodo: -"); } // Total reiniciado.
    } // Fin de limpiarTabla.

    // Consulta los movimientos según filtros y rellena la tabla.
    private void consultar() { // Ejecuta la consulta.
        Estudiante sel = obtenerSeleccionado(); // Obtiene alumno del combo.
        if (sel == null) { // Si no hay alumnos...
            JOptionPane.showMessageDialog(this, "No hay estudiantes que coincidan con la busqueda.", "Aviso",
                    JOptionPane.WARNING_MESSAGE); // ...avisa.
            return; // Corta ejecución.
        } // Fin de validación.
        try { // Intenta consultar la BD.
            listaAsistencias = servicioReportes.obtenerAsistencias(sel.getId(), txtDesde.getText().trim(),
                    txtHasta.getText().trim()); // Consulta con filtros.
            modelo.setRowCount(0); // Limpia la tabla visual.
            int totalMinutos = 0; // Acumulador de minutos.
            for (Asistencia a : listaAsistencias) { // Recorre cada movimiento.
                modelo.addRow(new Object[] { a.getFecha(), a.getHoraEntrada(),
                        a.getHoraSalida() == null ? "EN CURSO" : a.getHoraSalida(), a.getMinutos(), a.getEstado() }); // Agrega
                                                                                                                      // fila
                                                                                                                      // visual.
                totalMinutos += a.getMinutos(); // Suma minutos.
            } // Fin del recorrido.
            lblTotal.setText("Total del periodo: " + totalMinutos + " min ("
                    + String.format("%.2f", totalMinutos / 60.0) + " hrs)"); // Muestra total.
        } catch (SQLException ex) { // Captura error de BD.
            JOptionPane.showMessageDialog(this, "Error al consultar: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE); // Muestra error.
        } // Fin del catch.
    } // Fin de consultar.

    // Abre la vista previa con el alumno y los movimientos consultados.
    private void abrirVistaPrevia() { // Valida y abre el visor.
        Estudiante sel = obtenerSeleccionado(); // Obtiene alumno del combo.
        if (sel == null || listaAsistencias == null || listaAsistencias.isEmpty()) { // Si no hay consulta previa...
            JOptionPane.showMessageDialog(this, "Primero presione Consultar para generar la hoja.", "Aviso",
                    JOptionPane.WARNING_MESSAGE); // ...avisa.
            return; // Corta ejecución.
        } // Fin de validación.
        if (!GestorVentanas.intentarAbrir("Vista previa del reporte")) { // Ya hay una tarea abierta.
            return; // No abre la segunda ventana.
        } // Fin de guardia.
        DialogoVistaPrevia visor = new DialogoVistaPrevia(this, sel, listaAsistencias); // Hoja oficial.
        visor.addWindowListener(new WindowAdapter() { // Al cerrar el visor...
            @Override
            public void windowClosed(WindowEvent ev) {
                GestorVentanas.cerrar(); // Libera la tarea.
            } // Fin de windowClosed.
        }); // Fin del listener de cierre.
        visor.setVisible(true); // Abre la hoja oficial.
    } // Fin de abrirVistaPrevia.
} // Fin de la clase VentanaReportes.