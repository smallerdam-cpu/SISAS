package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.Estudiante; // Entidad alumno.
import com.seq.sisas.modelo.Institucion; // Entidad plantel.
import com.seq.sisas.servicio.ServicioInstitucion; // Lógica de planteles.
import com.seq.sisas.utilidad.ConfiguracionSistema; // Lema anual y firma.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Dimension; // Medidas fijas.
import java.awt.FlowLayout; // Fila que no estira.
import java.awt.GridBagConstraints; // Reglas de GridBagLayout.
import java.awt.GridBagLayout; // Diseño que no estira.
import java.awt.Insets; // Márgenes.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import java.time.LocalDate; // Fecha actual.
import java.util.HashMap; // Mapa de datos.
import java.util.Map; // Mapa.
import javax.swing.JButton; // Botón.
import javax.swing.JComboBox; // Lista desplegable.
import javax.swing.JComponent; // Componente genérico.
import com.seq.sisas.servicio.ServicioEstudiante; // Lógica de alumnos.
import javax.swing.JFrame; // Ventana padre.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JScrollPane; // Desplazamiento.
import javax.swing.JTextField; // Campo de texto.
import javax.swing.JCheckBox; // Casilla de verificación.

/**
 * DialogoOficio: formulario del oficio de aceptación con los datos del alumno.
 * CONEXIONES:
 * - Es abierto por com.seq.sisas.ui.VentanaGestionEstudiantes.
 * - Abre com.seq.sisas.ui.DialogoVistaPreviaOficio con los datos llenados.
 */
public class DialogoOficio extends JFrame { // Hereda de JFrame (con minimizar).

    private static final int ANCHO_CAMPO = 320; // Ancho fijo de las casillas.
    private static final int ALTO_CAMPO = 26; // Alto fijo de las casillas.
    private static final int ESPACIO = 6; // Margen entre componentes.
    private static final String[] MESES = { "enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto",
            "septiembre", "octubre", "noviembre", "diciembre" }; // Meses en español.

    private JFrame owner; // Ventana padre.
    private Estudiante estudiante; // Alumno del oficio.
    private ServicioEstudiante servicio; // Lógica de alumnos.
    private Integer adminId; // Admin responsable.
    private JTextField txtNumero; // Número de oficio.
    private JTextField txtAnio; // Año del oficio.
    private JTextField txtAsunto; // Asunto.
    private JTextField txtFecha; // Fecha del oficio.
    private JTextField txtLema; // Lema anual.
    private JTextField txtTituloDest; // Título del destinatario.
    private JTextField txtNombreDest; // Nombre del destinatario.
    private JTextField txtCargoDest; // Cargo del destinatario.
    private JTextField txtEscuela; // Escuela.
    private JTextField txtFechaEscuela; // Fecha del oficio de la escuela.
    private JTextField txtNombre; // Nombre del alumno.
    private JTextField txtMatricula; // Matrícula.
    private JComboBox<String> cmbEtiquetaMatricula; // Matrícula o Número de control.
    private JTextField txtSemestre; // Semestre o cuatrimestre.
    private JTextField txtEspecialidad; // Especialidad.
    private JComboBox<String> cmbTipo; // Tipo de servicio.
    private JTextField txtFechaIngreso; // Fecha de ingreso.
    private JTextField txtFechaFin; // Fecha de fin.
    private JTextField txtDepartamento; // Departamento asignado.
    private JTextField txtHoras; // Horas requeridas.
    private JTextField txtPlazoMin; // Plazo mínimo.
    private JTextField txtPlazoMax; // Plazo máximo.
    private JTextField txtHorario; // Horario.
    private JTextField txtFirmaNombre; // Nombre de quien firma.
    private JTextField txtFirmaCargo; // Cargo de quien firma.
    private JCheckBox chkNombreNegrita; // Negrita en el nombre.
    private JCheckBox chkMatriculaNegrita; // Negrita en la matrícula.
    private JCheckBox chkEspecialidadNegrita; // Negrita en la especialidad.
    private JCheckBox chkTipoNegrita; // Negrita en el tipo.

    // Constructor: recibe al padre y al alumno del oficio.
    public DialogoOficio(JFrame owner, Estudiante estudiante, Integer adminId) { // Recibe datos.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana.
        this.owner = owner; // Guarda al padre.
        this.estudiante = estudiante; // Guarda al alumno.
        this.servicio = new ServicioEstudiante(); // Inicializa el servicio.
        this.adminId = adminId; // Guarda al admin.
        setTitle("Oficio de Aceptación - " + estudiante.getNombreCompleto()); // Título.
        setSize(560, 720); // Tamaño del diálogo.
        setLocationRelativeTo(owner); // Centra sobre el padre.

        Institucion inst = buscarInstitucion(estudiante.getInstitucionId()); // Plantel del alumno.
        String escuela = inst == null ? nulo(estudiante.getEscuela()) : inst.getNombre(); // Nombre del plantel.
        String director = inst == null ? "" : nulo(inst.getDirector()); // Director del plantel.

        txtNumero = campo(siguienteNumeroOficio()); // Número siguiente al último guardado.
        txtAnio = campo(String.valueOf(LocalDate.now().getYear())); // Año actual.
        txtAsunto = campo(asuntoPorTipo(estudiante.getTipoServicio())); // Asunto según el tipo.
        txtFecha = campo(fechaHoy()); // Fecha de hoy.
        txtLema = campo(ConfiguracionSistema.obtenerLemaAnual()); // Lema anual.
        txtTituloDest = campo("MTRA."); // Título del destinatario.
        txtNombreDest = campo(director); // Director del plantel.
        txtCargoDest = campo("DIRECTORA DE " + escuela.toUpperCase()); // Cargo del destinatario.
        txtEscuela = campo(escuela); // Escuela.
        txtFechaEscuela = campo(""); // Fecha del oficio de la escuela.
        txtNombre = campo(nulo(estudiante.getNombreCompleto()).toUpperCase()); // Nombre en mayúsculas.
        txtMatricula = campo(nulo(estudiante.getMatricula())); // Matrícula.
        cmbEtiquetaMatricula = new JComboBox<>(new String[] { "Matrícula", "Número de control" }); // Tipo de identificador.
        txtSemestre = campo(""); // Semestre o cuatrimestre.
        txtEspecialidad = campo(nulo(estudiante.getEspecialidad()).toUpperCase()); // Especialidad en mayúsculas.
        cmbTipo = new JComboBox<>(new String[] { "SERVICIO_SOCIAL", "PRACTICAS_PROFESIONALES", "ESTADIA_PROFESIONAL",
                "ESTANCIA_PROFESIONAL" }); // Tipos.
        cmbTipo.setSelectedItem(estudiante.getTipoServicio()); // Tipo del alumno.
        cmbTipo.setPreferredSize(new Dimension(ANCHO_CAMPO, ALTO_CAMPO)); // Medida fija.
        txtFechaIngreso = campo(formatearFechaLarga(estudiante.getFechaIngreso())); // Fecha de ingreso.
        txtFechaFin = campo(formatearFechaLarga(estudiante.getFechaFin())); // Fecha de fin.
        txtDepartamento = campo("Servicios Escolares"); // Departamento asignado.
        txtHoras = campo(String.valueOf((int) estudiante.getHorasRequeridas())); // Horas requeridas.
        txtPlazoMin = campo("6 meses"); // Plazo mínimo.
        txtPlazoMax = campo("un año"); // Plazo máximo.
        txtHorario = campo("08:00 a 12:00"); // Horario.
        txtFirmaNombre = campo(ConfiguracionSistema.obtenerNombreDirectora()); // Nombre de quien firma.
        txtFirmaCargo = campo(ConfiguracionSistema.obtenerCargoDirectora()); // Cargo de quien firma.

        String etiquetaEsp = "SUPERIOR".equals(estudiante.getNivel()) ? "Carrera" : "Especialidad"; // Etiqueta según nivel.

        JPanel panel = new JPanel(new GridBagLayout()); // Cuadrícula que no estira.
        GridBagConstraints gbc = new GridBagConstraints(); // Reglas de colocación.
        gbc.insets = new Insets(ESPACIO, ESPACIO, ESPACIO, ESPACIO); // Margen uniforme.
        int fila = 0; // Fila actual.
        agregarFila(panel, gbc, fila++, "No. de oficio:", panelNumero()); // Número y año.
        agregarFila(panel, gbc, fila++, "Asunto:", txtAsunto); // Asunto.
        agregarFila(panel, gbc, fila++, "Fecha del oficio:", txtFecha); // Fecha.
        agregarFila(panel, gbc, fila++, "Lema anual:", txtLema); // Lema.
        agregarFila(panel, gbc, fila++, "Título destinatario:", txtTituloDest); // Título.
        agregarFila(panel, gbc, fila++, "Nombre destinatario:", txtNombreDest); // Destinatario.
        agregarFila(panel, gbc, fila++, "Cargo destinatario:", txtCargoDest); // Cargo.
        agregarFila(panel, gbc, fila++, "Escuela:", txtEscuela); // Escuela.
        agregarFila(panel, gbc, fila++, "Fecha oficio escuela:", txtFechaEscuela); // Fecha escuela.
        agregarFila(panel, gbc, fila++, "Nombre del alumno:", txtNombre); // Alumno.
        agregarFila(panel, gbc, fila++, "Matrícula:", panelMatricula()); // Matrícula.
        agregarFila(panel, gbc, fila++, "Semestre:", txtSemestre); // Semestre.
        agregarFila(panel, gbc, fila++, etiquetaEsp + ":", txtEspecialidad); // Especialidad o carrera.
        agregarFila(panel, gbc, fila++, "Tipo de servicio:", cmbTipo); // Tipo.
        chkNombreNegrita = new JCheckBox("Nombre", true); // Negrita en el nombre.
        chkMatriculaNegrita = new JCheckBox("Matrícula", true); // Negrita en la matrícula.
        chkEspecialidadNegrita = new JCheckBox(etiquetaEsp, true); // Negrita en la especialidad o carrera.
        chkTipoNegrita = new JCheckBox("Tipo", true); // Negrita en el tipo.
        JPanel panelNegritas = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0)); // Fila de casillas.
        panelNegritas.add(chkNombreNegrita); // Agrega nombre.
        panelNegritas.add(chkMatriculaNegrita); // Agrega matrícula.
        panelNegritas.add(chkEspecialidadNegrita); // Agrega especialidad.
        panelNegritas.add(chkTipoNegrita); // Agrega tipo.
        agregarFila(panel, gbc, fila++, "Negritas en el cuerpo:", panelNegritas); // Casillas.
        agregarFila(panel, gbc, fila++, "Fecha ingreso:", txtFechaIngreso); // Ingreso.
        agregarFila(panel, gbc, fila++, "Fecha fin:", txtFechaFin); // Fin.
        agregarFila(panel, gbc, fila++, "Departamento:", txtDepartamento); // Departamento.
        agregarFila(panel, gbc, fila++, "Horas:", txtHoras); // Horas.
        agregarFila(panel, gbc, fila++, "Plazo mínimo:", txtPlazoMin); // Plazo mínimo.
        agregarFila(panel, gbc, fila++, "Plazo máximo:", txtPlazoMax); // Plazo máximo.
        agregarFila(panel, gbc, fila++, "Horario:", txtHorario); // Horario.
        agregarFila(panel, gbc, fila++, "Firma (nombre):", txtFirmaNombre); // Firma nombre.
        agregarFila(panel, gbc, fila++, "Firma (cargo):", txtFirmaCargo); // Firma cargo.

        JButton btnGuardar = new JButton("Guardar cambios"); // Botón guardar.
        btnGuardar.setPreferredSize(new Dimension(150, 30)); // Medida fija.
        JButton btnVistaPrevia = new JButton("Vista previa"); // Botón vista previa.
        btnVistaPrevia.setPreferredSize(new Dimension(130, 30)); // Medida fija.
        JButton btnCerrar = new JButton("Cerrar"); // Botón cerrar.
        btnCerrar.setPreferredSize(new Dimension(130, 30)); // Medida fija.
        JPanel panelBotones = new JPanel(new FlowLayout()); // Fila centrada.
        panelBotones.add(btnVistaPrevia); // Agrega vista previa.
        panelBotones.add(btnGuardar); // Agrega guardar.
        panelBotones.add(btnCerrar); // Agrega cerrar.

        add(new JScrollPane(panel), BorderLayout.CENTER); // Formulario con desplazamiento.
        add(panelBotones, BorderLayout.SOUTH); // Botones abajo.

        btnVistaPrevia.addActionListener(new ActionListener() { // Escucha clic en vista previa.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                if (txtNumero.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(DialogoOficio.this, "Escriba el número de oficio.", "Aviso",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                } // Falta el número.
                try {
                    ConfiguracionSistema.guardarUltimoNumeroOficio(txtNumero.getText().trim());
                } catch (Exception ex) {
                } // Guarda el folio.
                new DialogoVistaPreviaOficio(owner, armarDatos()).setVisible(true); // Abre la vista previa.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnGuardar.addActionListener(new ActionListener() { // Escucha clic en guardar.
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarCambios();
            } // Guarda los datos.
        }); // Fin del listener.

        btnCerrar.addActionListener(new ActionListener() { // Escucha clic en cerrar.
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            } // Cierra sin guardar.
        }); // Fin del listener.
    } // Fin del constructor.

    // Crea un campo de texto con el valor inicial y medida fija.
    private JTextField campo(String valor) { // Valor inicial.
        JTextField txt = new JTextField(30); // Campo con ancho base.
        txt.setText(valor); // Valor inicial.
        txt.setPreferredSize(new Dimension(ANCHO_CAMPO, ALTO_CAMPO)); // Medida fija.
        return txt; // Devuelve el campo.
    } // Fin de campo.

    // Agrega una fila (etiqueta + campo) a la cuadrícula.
    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JComponent campo) { // Fila.
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.anchor = GridBagConstraints.EAST; // Etiqueta a la derecha.
        panel.add(new JLabel(etiqueta), gbc); // Etiqueta.
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST; // Campo a la izquierda.
        panel.add(campo, gbc); // Campo.
    } // Fin de agregarFila.

    // Arma el panel del número de oficio (prefijo + número + año).
    private JPanel panelNumero() { // Panel.
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0)); // Fila sin márgenes.
        txtNumero.setPreferredSize(new Dimension(70, ALTO_CAMPO)); // Número corto.
        txtAnio.setPreferredSize(new Dimension(60, ALTO_CAMPO)); // Año corto.
        p.add(new JLabel("SEQ/DDGSEQ/CGAEZN/DIFDZN/")); // Prefijo fijo.
        p.add(txtNumero); // Número.
        p.add(new JLabel("/")); // Separador.
        p.add(txtAnio); // Año.
        return p; // Devuelve el panel.
    } // Fin de panelNumero.

    // Arma el panel de matrícula (tipo de identificador + número).
    private JPanel panelMatricula() { // Panel.
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0)); // Fila sin márgenes.
        cmbEtiquetaMatricula.setPreferredSize(new Dimension(150, ALTO_CAMPO)); // Lista corta.
        txtMatricula.setPreferredSize(new Dimension(180, ALTO_CAMPO)); // Número corto.
        p.add(cmbEtiquetaMatricula); // Lista.
        p.add(txtMatricula); // Número.
        return p; // Devuelve el panel.
    } // Fin de panelMatricula.

    // Palabra que va en el cuerpo del oficio: "carrera" o "especialidad".
    private String etiquetaEspecialidad() { // Etiqueta.
        return "SUPERIOR".equals(estudiante.getNivel()) ? "carrera" : "especialidad"; // Palabra.
    } // Fin de etiquetaEspecialidad.

    // Palabra que va en el cuerpo del oficio: "matrícula" o "control".
    private String etiquetaMatricula() { // Etiqueta.
        return "Número de control".equals(cmbEtiquetaMatricula.getSelectedItem()) ? "control" : "matrícula"; // Palabra.
    } // Fin de etiquetaMatricula.

    // Arma el mapa de datos para reemplazar los [DATOS] del diseño.
    private Map<String, String> armarDatos() { // Mapa.
        Map<String, String> datos = new HashMap<>(); // Mapa vacío.
        datos.put("NÚMERO", txtNumero.getText().trim()); // Número.
        datos.put("AÑO", txtAnio.getText().trim()); // Año.
        datos.put("ASUNTO", txtAsunto.getText().trim()); // Asunto.
        datos.put("FECHA OFICIO", txtFecha.getText().trim()); // Fecha.
        datos.put("LEMA ANUAL", txtLema.getText().trim()); // Lema.
        datos.put("TÍTULO", txtTituloDest.getText().trim()); // Título.
        datos.put("NOMBRE DE LA DIRECTORA", txtNombreDest.getText().trim()); // Destinatario.
        datos.put("CARGO DE LA DIRECTORA", txtCargoDest.getText().trim()); // Cargo.
        datos.put("ESCUELA", txtEscuela.getText().trim()); // Escuela.
        datos.put("FECHA OFICIO ESCUELA", txtFechaEscuela.getText().trim()); // Fecha escuela.
        datos.put("NOMBRE DEL ALUMNO", enNegrita(txtNombre.getText().trim(), chkNombreNegrita.isSelected())); // Alumno.
        datos.put("MATRÍCULA", enNegrita(txtMatricula.getText().trim(), chkMatriculaNegrita.isSelected())); // Matrícula.
        datos.put("ETIQUETA MATRÍCULA", etiquetaMatricula()); // Palabra elegida.
        datos.put("SEMESTRE", txtSemestre.getText().trim()); // Semestre.
        datos.put("ESPECIALIDAD", enNegrita(txtEspecialidad.getText().trim(), chkEspecialidadNegrita.isSelected())); // Especialidad.
        datos.put("ETIQUETA ESPECIALIDAD", etiquetaEspecialidad()); // Palabra elegida.
        datos.put("TIPO", enNegrita(tipoTexto((String) cmbTipo.getSelectedItem()), chkTipoNegrita.isSelected())); // Tipo.
        datos.put("FECHA INGRESO", txtFechaIngreso.getText().trim()); // Ingreso.
        datos.put("FECHA FIN", txtFechaFin.getText().trim()); // Fin.
        datos.put("DEPARTAMENTO", txtDepartamento.getText().trim()); // Departamento.
        datos.put("HORAS", txtHoras.getText().trim()); // Horas.
        datos.put("PLAZO MÍNIMO", txtPlazoMin.getText().trim()); // Plazo mínimo.
        datos.put("PLAZO MÁXIMO", txtPlazoMax.getText().trim()); // Plazo máximo.
        datos.put("HORARIO", txtHorario.getText().trim()); // Horario.
        datos.put("NOMBRE DE LA FIRMA", txtFirmaNombre.getText().trim()); // Firma nombre.
        datos.put("CARGO DE LA FIRMA", txtFirmaCargo.getText().trim()); // Firma cargo.
        String[] partes = txtFecha.getText().trim().split(" de "); // Día, mes y año.
        if (partes.length == 3) {
            datos.put("DÍA", partes[0]);
            datos.put("MES", partes[1]);
        } // Compatibilidad con diseños viejos.
        return datos; // Devuelve el mapa.
    } // Fin de armarDatos.

    // Envuelve el valor entre *asteriscos* si va en negrita (el panel lo dibuja
    // así).
    private String enNegrita(String valor, boolean negrita) { // Negrita.
        return negrita && !valor.isEmpty() ? "*" + valor + "*" : valor; // Con o sin asteriscos.
    } // Fin de enNegrita.

    // Guarda en la base de datos los cambios hechos en el formulario.
    private void guardarCambios() { // Guardado.
        String nombreNuevo = txtNombre.getText().trim(); // Nombre escrito.
        if (nombreNuevo.equalsIgnoreCase(nulo(estudiante.getNombreCompleto()))) {
            nombreNuevo = estudiante.getNombreCompleto();
        } // Conserva las mayúsculas originales.
        estudiante.setNombreCompleto(nombreNuevo); // Nombre.
        estudiante.setMatricula(txtMatricula.getText().trim()); // Matrícula.
        String espNueva = txtEspecialidad.getText().trim(); // Especialidad escrita.
        if (espNueva.equalsIgnoreCase(nulo(estudiante.getEspecialidad()))) {
            espNueva = estudiante.getEspecialidad();
        } // Conserva las mayúsculas originales.
        estudiante.setEspecialidad(espNueva); // Especialidad.
        estudiante.setTipoServicio((String) cmbTipo.getSelectedItem()); // Tipo.
        estudiante.setFechaIngreso(parsearFecha(txtFechaIngreso.getText().trim(), estudiante.getFechaIngreso())); // Ingreso.
        estudiante.setFechaFin(parsearFecha(txtFechaFin.getText().trim(), estudiante.getFechaFin())); // Fin.
        try {
            estudiante.setHorasRequeridas(Integer.parseInt(txtHoras.getText().trim()));
        } catch (Exception ex) {
        } // Horas.
        estudiante.setEscuela(txtEscuela.getText().trim()); // Escuela.
        Institucion inst = buscarInstitucionPorNombre(txtEscuela.getText().trim()); // Plantel por nombre.
        if (inst != null) {
            estudiante.setInstitucionId(inst.getId());
        } // Actualiza el plantel.
        try { // Intenta guardar.
            servicio.actualizarEstudiante(estudiante, adminId, null); // Guarda con auditoría (sin cambiar la foto).
            JOptionPane.showMessageDialog(this, "Datos del alumno actualizados.", "Éxito",
                    JOptionPane.INFORMATION_MESSAGE); // Confirma.
        } catch (Exception ex) { // Si falla...
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE); // Muestra error.
        } // Fin del catch.
    } // Fin de guardarCambios.

    // Convierte "07 de septiembre del 2026" a "2026-09-07" (o deja el original si
    // no se entiende).
    private String parsearFecha(String texto, String original) { // Conversión.
        if (texto == null || texto.trim().isEmpty()) {
            return original;
        } // Vacío: deja el original.
        String t = texto.trim(); // Texto limpio.
        if (t.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return t;
        } // Ya está en formato de BD.
        try { // Intenta convertir.
            String[] partes = t.split(" de | del "); // Día, mes y año.
            if (partes.length == 3) { // Tres partes...
                int dia = Integer.parseInt(partes[0].trim()); // Día.
                int mes = 0; // Mes numérico.
                for (int i = 0; i < MESES.length; i++) {
                    if (MESES[i].equals(partes[1].trim())) {
                        mes = i + 1;
                    }
                } // Busca el mes.
                int anio = Integer.parseInt(partes[2].trim()); // Año.
                if (mes > 0) {
                    return String.format("%04d-%02d-%02d", anio, mes, dia);
                } // Fecha BD.
            } // Fin de tres partes.
        } catch (Exception ex) { // Si falla...
            // ...se deja el original.
        } // Fin del catch.
        return original; // Sin cambios.
    } // Fin de parsearFecha.

    // Número siguiente al último folio guardado (vacío si nunca se guardó uno).
    private String siguienteNumeroOficio() { // Siguiente folio.
        String ultimo = ConfiguracionSistema.obtenerUltimoNumeroOficio(); // Último guardado.
        try {
            return String.valueOf(Integer.parseInt(ultimo.trim()) + 1);
        } // Siguiente.
        catch (Exception ex) {
            return "";
        } // Sin último: vacío.
    } // Fin de siguienteNumeroOficio.

    // Busca el plantel por nombre (null si no existe).
    private Institucion buscarInstitucionPorNombre(String nombre) { // Búsqueda.
        try { // Intenta leer.
            for (Institucion inst : new ServicioInstitucion().listar()) { // Recorre planteles.
                if (inst.getNombre() != null && inst.getNombre().equalsIgnoreCase(nombre.trim())) {
                    return inst;
                } // Encontrado.
            } // Fin del recorrido.
        } catch (Exception ex) { // Si falla la lectura...
            // ...se ignora.
        } // Fin del catch.
        return null; // No encontrado.
    } // Fin de buscarInstitucionPorNombre.

    // Busca el plantel por id (null si no existe).
    private Institucion buscarInstitucion(int id) { // Búsqueda.
        try { // Intenta leer.
            for (Institucion inst : new ServicioInstitucion().listar()) { // Recorre planteles.
                if (inst.getId() == id) {
                    return inst;
                } // Encontrado.
            } // Fin del recorrido.
        } catch (Exception ex) { // Si falla la lectura...
            // ...se ignora y se usan los datos del alumno.
        } // Fin del catch.
        return null; // No encontrado.
    } // Fin de buscarInstitucion.

    // Asunto según el tipo de servicio.
    private String asuntoPorTipo(String tipo) { // Asunto.
        if ("PRACTICAS_PROFESIONALES".equals(tipo)) {
            return "Carta de Aceptación de Prácticas Profesionales";
        } // Prácticas.
        if ("ESTADIA_PROFESIONAL".equals(tipo)) {
            return "Carta de Aceptación de Estadía Profesional";
        } // Estadía.
        if ("ESTANCIA_PROFESIONAL".equals(tipo)) {
            return "Carta de Aceptación de Estancia Profesional";
        } // Estancia.
        return "Carta de Aceptación de Servicio Social"; // Servicio social.
    } // Fin de asuntoPorTipo.

    // Nombre del tipo para el cuerpo del oficio.
    private String tipoTexto(String tipo) { // Tipo.
        if ("PRACTICAS_PROFESIONALES".equals(tipo)) {
            return "PRÁCTICAS PROFESIONALES";
        } // Prácticas.
        if ("ESTADIA_PROFESIONAL".equals(tipo)) {
            return "ESTADÍA PROFESIONAL";
        } // Estadía.
        if ("ESTANCIA_PROFESIONAL".equals(tipo)) {
            return "ESTANCIA PROFESIONAL";
        } // Estancia.
        return "SERVICIO SOCIAL"; // Servicio social.
    } // Fin de tipoTexto.

    // Fecha de hoy en texto ("03 de diciembre de 2026").
    private String fechaHoy() { // Hoy.
        LocalDate hoy = LocalDate.now(); // Fecha actual.
        return hoy.getDayOfMonth() + " de " + MESES[hoy.getMonthValue() - 1] + " de " + hoy.getYear(); // Texto.
    } // Fin de fechaHoy.

    // Convierte "2026-09-07" a "07 de septiembre del 2026" (vacío si no hay fecha).
    private String formatearFechaLarga(String fecha) { // Formato.
        if (fecha == null || fecha.trim().isEmpty()) {
            return "";
        } // Sin fecha.
        try { // Intenta convertir.
            LocalDate f = LocalDate.parse(fecha.trim()); // Fecha.
            return f.getDayOfMonth() + " de " + MESES[f.getMonthValue() - 1] + " del " + f.getYear(); // Texto.
        } catch (Exception ex) {
            return fecha;
        } // Fecha rota: la deja como está.
    } // Fin de formatearFechaLarga.

    // Devuelve "" si el valor es null.
    private String nulo(String valor) { // Nulo seguro.
        return valor == null ? "" : valor; // Vacío o valor.
    } // Fin de nulo.
} // Fin de la clase DialogoOficio.