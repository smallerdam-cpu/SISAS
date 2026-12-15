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
import javax.swing.JTextArea; // Área de texto.
import javax.swing.JCheckBox; // Casilla de verificación.

/**
 * DialogoOficioLiberacion: formulario del oficio de liberación con los datos del alumno.
 * CONEXIONES:
 * - Es abierto por com.seq.sisas.ui.VentanaGestionEstudiantes (al finalizar sus horas).
 * - Abre com.seq.sisas.ui.DialogoVistaPreviaOficioLiberacion con los datos llenados.
 */
public class DialogoOficioLiberacion extends JFrame { // Hereda de JFrame (con minimizar).

    private static final int ANCHO_CAMPO = 320; // Ancho fijo de las casillas.
    private static final int ALTO_CAMPO = 26; // Alto fijo de las casillas.
    private static final int ESPACIO = 6; // Margen entre componentes.
    private static final String[] MESES = { "enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto",
            "septiembre", "octubre", "noviembre", "diciembre" }; // Meses en español.

    private JFrame owner; // Ventana padre.
    private Estudiante estudiante; // Alumno del oficio.
    private ServicioEstudiante servicio; // Lógica de alumnos.
    private Integer adminId; // Admin responsable.
    private JTextField txtNumero; // Número de oficio (manual).
    private JTextField txtAnio; // Año del oficio.
    private JTextField txtAsunto; // Asunto (tipo de servicio).
    private JTextField txtFecha; // Fecha del oficio.
    private JTextField txtLema; // Lema anual.
    private JTextField txtNombreDest; // Nombre del destinatario.
    private JTextField txtCargoDest; // Cargo del destinatario.
    private JTextField txtEscuela; // Escuela.
    private JTextField txtNombre; // Nombre del alumno.
    private JTextField txtMatricula; // Matrícula.
    private JComboBox<String> cmbEtiquetaMatricula; // Matrícula o Número de control.
    private JComboBox<String> cmbElLa; // El o La (según género).
    private JTextField txtEspecialidad; // Especialidad.
    private JComboBox<String> cmbTipo; // Tipo de servicio.
    private JTextField txtFechaIngreso; // Fecha de ingreso.
    private JTextField txtFechaFin; // Fecha de fin.
    private JTextField txtDepartamento; // Departamento (campo libre).
    private JTextField txtHoras; // Horas acumuladas.
    private JTextField txtHorario; // Horario (campo libre).
    private JTextField txtFirmaNombre; // Nombre de quien firma.
    private JTextField txtFirmaCargo; // Cargo de quien firma.
    private JCheckBox chkParrafoProyecto; // Incluye el párrafo del proyecto.
    private JTextArea txtParrafoProyecto; // Texto del párrafo del proyecto.

    // Constructor: recibe al padre y al alumno del oficio.
    public DialogoOficioLiberacion(JFrame owner, Estudiante estudiante, Integer adminId) { // Recibe datos.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana.
        this.owner = owner; // Guarda al padre.
        this.estudiante = estudiante; // Guarda al alumno.
        this.servicio = new ServicioEstudiante(); // Inicializa el servicio.
        this.adminId = adminId; // Guarda al admin.
        setTitle("Oficio de Liberación - " + estudiante.getNombreCompleto()); // Título.
        setSize(560, 720); // Tamaño del diálogo.
        setLocationRelativeTo(owner); // Centra sobre el padre.

        Institucion inst = buscarInstitucion(estudiante.getInstitucionId()); // Plantel del alumno.
        String escuela = inst == null ? nulo(estudiante.getEscuela()) : inst.getNombre(); // Nombre del plantel.
        String director = inst == null ? "" : nulo(inst.getDirector()); // Director del plantel.

        txtNumero = campo(""); // Número manual (no hay consecutivo).
        txtAnio = campo(String.valueOf(LocalDate.now().getYear())); // Año actual.
        txtAsunto = campo(tipoTitulo(estudiante.getTipoServicio())); // Asunto según el tipo.
        txtFecha = campo(fechaHoy()); // Fecha de hoy.
        txtLema = campo(ConfiguracionSistema.obtenerLemaAnual()); // Lema anual.
        txtNombreDest = campo(director); // Director del plantel.
        txtCargoDest = campo("DIRECTORA DE " + escuela.toUpperCase()); // Cargo del destinatario.
        txtEscuela = campo(escuela); // Escuela.
        txtNombre = campo(nulo(estudiante.getNombreCompleto()).toUpperCase()); // Nombre en mayúsculas.
        txtMatricula = campo(nulo(estudiante.getMatricula())); // Matrícula.
        cmbEtiquetaMatricula = new JComboBox<>(new String[] { "Matrícula", "Número de control" }); // Tipo de identificador.
        cmbElLa = new JComboBox<>(new String[] { "el", "la" }); // El o la, en minúscula (va en medio de la frase).
        cmbElLa.setSelectedItem("Femenino".equalsIgnoreCase(nulo(estudiante.getGenero())) ? "la" : "el"); // Por género.
        cmbElLa.setPreferredSize(new Dimension(ANCHO_CAMPO, ALTO_CAMPO)); // Medida fija.
        txtEspecialidad = campo(nulo(estudiante.getEspecialidad()).toUpperCase()); // Especialidad en mayúsculas.
        cmbTipo = new JComboBox<>(new String[] { "SERVICIO_SOCIAL", "PRACTICAS_PROFESIONALES", "ESTADIA_PROFESIONAL",
                "ESTANCIA_PROFESIONAL" }); // Tipos.
        cmbTipo.setSelectedItem(estudiante.getTipoServicio()); // Tipo del alumno.
        cmbTipo.setPreferredSize(new Dimension(ANCHO_CAMPO, ALTO_CAMPO)); // Medida fija.
        txtFechaIngreso = campo(formatearFechaLarga(estudiante.getFechaIngreso())); // Fecha de ingreso.
        txtFechaFin = campo(formatearFechaLarga(estudiante.getFechaFin())); // Fecha de fin.
        txtDepartamento = campo(ConfiguracionSistema.obtenerDepartamentoOficio()); // Último usado (PASO 131).
        txtHoras = campo(formatoHoras(estudiante.getHorasAcumuladas())); // Horas acumuladas.
        txtHorario = campo(ConfiguracionSistema.obtenerHorarioOficio()); // Último usado (PASO 131).
        txtFirmaNombre = campo(ConfiguracionSistema.obtenerNombreDirectora()); // Nombre de quien firma.
        txtFirmaCargo = campo(ConfiguracionSistema.obtenerCargoDirectora()); // Cargo de quien firma.

        String etiquetaEsp = "SUPERIOR".equals(estudiante.getNivel()) ? "Carrera" : "Especialidad"; // Etiqueta según nivel.

        chkParrafoProyecto = new JCheckBox("Incluir párrafo de presentación del proyecto",
                !"SERVICIO_SOCIAL".equals(estudiante.getTipoServicio())); // Prácticas/estadía/estancia sí, servicio no.
        txtParrafoProyecto = new JTextArea("Asimismo, realizó la presentación de su proyecto de prácticas profesionales, como parte de las actividades correspondientes a la conclusión de su proceso formativo."); // Texto del docx.
        txtParrafoProyecto.setLineWrap(true); // Salto por palabras.
        txtParrafoProyecto.setWrapStyleWord(true); // No corta palabras.
        txtParrafoProyecto.setEnabled(chkParrafoProyecto.isSelected()); // Solo si se incluye.
        chkParrafoProyecto.addActionListener(new ActionListener() { // Escucha la casilla.
            @Override
            public void actionPerformed(ActionEvent e) { // Al cambiar...
                txtParrafoProyecto.setEnabled(chkParrafoProyecto.isSelected()); // ...activa o apaga el texto.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        JPanel panel = new JPanel(new GridBagLayout()); // Cuadrícula que no estira.
        GridBagConstraints gbc = new GridBagConstraints(); // Reglas de colocación.
        gbc.insets = new Insets(ESPACIO, ESPACIO, ESPACIO, ESPACIO); // Margen uniforme.
        int fila = 0; // Fila actual.
        agregarFila(panel, gbc, fila++, "No. de oficio:", panelNumero()); // Número y año.
        agregarFila(panel, gbc, fila++, "Asunto:", txtAsunto); // Asunto.
        agregarFila(panel, gbc, fila++, "Fecha del oficio:", txtFecha); // Fecha.
        agregarFila(panel, gbc, fila++, "Lema anual:", txtLema); // Lema.
        agregarFila(panel, gbc, fila++, "Nombre destinatario:", txtNombreDest); // Destinatario.
        agregarFila(panel, gbc, fila++, "Cargo destinatario:", txtCargoDest); // Cargo.
        agregarFila(panel, gbc, fila++, "Escuela:", txtEscuela); // Escuela.
        agregarFila(panel, gbc, fila++, "Nombre del alumno:", txtNombre); // Alumno.
        agregarFila(panel, gbc, fila++, "Matrícula:", panelMatricula()); // Matrícula.
        agregarFila(panel, gbc, fila++, "El/La:", cmbElLa); // El o La.
        agregarFila(panel, gbc, fila++, etiquetaEsp + ":", txtEspecialidad); // Especialidad o carrera.
        agregarFila(panel, gbc, fila++, "Tipo de servicio:", cmbTipo); // Tipo.
        agregarFila(panel, gbc, fila++, "Fecha ingreso:", txtFechaIngreso); // Ingreso.
        agregarFila(panel, gbc, fila++, "Fecha fin:", txtFechaFin); // Fin.
        agregarFila(panel, gbc, fila++, "Departamento:", txtDepartamento); // Departamento.
        agregarFila(panel, gbc, fila++, "Horas acumuladas:", txtHoras); // Horas.
        agregarFila(panel, gbc, fila++, "Horario:", txtHorario); // Horario.
        JPanel panelParrafo = new JPanel(new BorderLayout(0, 4)); // Casilla arriba, texto abajo.
        panelParrafo.add(chkParrafoProyecto, BorderLayout.NORTH); // Casilla.
        JScrollPane scrollParrafo = new JScrollPane(txtParrafoProyecto); // Texto con desplazamiento.
        scrollParrafo.setPreferredSize(new Dimension(ANCHO_CAMPO, 64)); // Alto del párrafo.
        panelParrafo.add(scrollParrafo, BorderLayout.CENTER); // Texto.
        agregarFila(panel, gbc, fila++, "Párrafo del proyecto:", panelParrafo); // Párrafo manual.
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
                    JOptionPane.showMessageDialog(DialogoOficioLiberacion.this, "Escriba el número de oficio.", "Aviso",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                } // Falta el número.
                if (txtDepartamento.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(DialogoOficioLiberacion.this, "Escriba el departamento.", "Aviso",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                } // Falta el departamento.
                if (txtHorario.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(DialogoOficioLiberacion.this, "Escriba el horario.", "Aviso",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                } // Falta el horario.
                guardarUltimosDatos(); // Recuerda departamento y horario (PASO 131).
                new DialogoVistaPreviaOficioLiberacion(owner, armarDatos()).setVisible(true); // Abre la vista previa.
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

    // Tipo para el cuerpo del oficio: solo el nombre, sin el nivel (PASO 114).
    private String tipoAbrev(String tipo) { // Tipo.
        if ("PRACTICAS_PROFESIONALES".equals(tipo)) { return "Prácticas Profesionales"; } // Prácticas.
        if ("ESTADIA_PROFESIONAL".equals(tipo)) { return "Estadía Profesional"; } // Estadía.
        if ("ESTANCIA_PROFESIONAL".equals(tipo)) { return "Estancia Profesional"; } // Estancia.
        return "Servicio Social"; // Servicio social.
    } // Fin de tipoAbrev.

    // Arma el mapa de datos para reemplazar los [DATOS] del diseño.
    private Map<String, String> armarDatos() { // Mapa.
        Map<String, String> datos = new HashMap<>(); // Mapa vacío.
        datos.put("NÚMERO", txtNumero.getText().trim()); // Número.
        datos.put("AÑO", txtAnio.getText().trim()); // Año.
        datos.put("ASUNTO", txtAsunto.getText().trim()); // Asunto.
        datos.put("FECHA OFICIO", txtFecha.getText().trim()); // Fecha.
        datos.put("LEMA ANUAL", txtLema.getText().trim()); // Lema.
        datos.put("NOMBRE DESTINATARIO", txtNombreDest.getText().trim()); // Destinatario.
        datos.put("CARGO DESTINATARIO", txtCargoDest.getText().trim()); // Cargo.
        datos.put("ESCUELA", txtEscuela.getText().trim()); // Escuela.
        String elLa = (String) cmbElLa.getSelectedItem(); // El o La.
        datos.put("EL_LA", elLa); // El o La.
        datos.put("ALUMNO_A", "la".equals(elLa) ? "alumna" : "alumno"); // Alumno o alumna.
        datos.put("NOMBRE DEL ALUMNO", txtNombre.getText().trim()); // Alumno (la negrita va en el diseño).
        datos.put("MATRÍCULA", txtMatricula.getText().trim()); // Matrícula (solo el número).
        datos.put("matrícula o número de control", txtMatricula.getText().trim()); // Solo el número, según el docx.
        datos.put("ETIQUETA MATRÍCULA", etiquetaMatricula()); // Palabra elegida (diseños viejos).
        datos.put("NIVEL", "SUPERIOR".equals(estudiante.getNivel()) ? "Superior" : "Media Superior"); // Nivel.
        datos.put("ESPECIALIDAD", txtEspecialidad.getText().trim()); // Especialidad.
        datos.put("CARRERA O ESPECIALIDAD", txtEspecialidad.getText().trim()); // Carrera o especialidad, según el docx.
        datos.put("ETIQUETA ESPECIALIDAD", etiquetaEspecialidad()); // Palabra elegida (diseños viejos).
        datos.put("TIPO ABREV", tipoAbrev((String) cmbTipo.getSelectedItem())); // Tipo sin nivel.
        datos.put("PARRAFO PROYECTO", chkParrafoProyecto.isSelected() ? txtParrafoProyecto.getText().trim() : ""); // Párrafo manual.
        datos.put("DEPARTAMENTO", txtDepartamento.getText().trim()); // Departamento.
        datos.put("HORAS", txtHoras.getText().trim()); // Horas acumuladas.
        datos.put("HORARIO", txtHorario.getText().trim()); // Horario.
        datos.put("PERIODO", periodoTexto()); // Periodo ingreso-fin.
        datos.put("NOMBRE DE LA FIRMA", txtFirmaNombre.getText().trim()); // Firma nombre.
        datos.put("CARGO DE LA FIRMA", txtFirmaCargo.getText().trim()); // Firma cargo.
        return datos; // Devuelve el mapa.
    } // Fin de armarDatos.

    // Recuerda departamento y horario para el próximo oficio (PASO 131).
    private void guardarUltimosDatos() { // Guardado silencioso.
        try { // Intenta guardar en la configuración.
            ConfiguracionSistema.guardarDatosOficioLiberacion(
                    txtDepartamento.getText().trim(), txtHorario.getText().trim()); // Últimos usados.
        } catch (Exception ex) { // Si falla, no estorba el oficio.
        } // Fin del guardado.
    } // Fin de guardarUltimosDatos.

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
        estudiante.setEscuela(txtEscuela.getText().trim()); // Escuela.
        Institucion inst = buscarInstitucionPorNombre(txtEscuela.getText().trim()); // Plantel por nombre.
        if (inst != null) {
            estudiante.setInstitucionId(inst.getId());
        } // Actualiza el plantel.
        guardarUltimosDatos(); // Recuerda departamento y horario (PASO 131).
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

    // Nombre del tipo para el asunto (con mayúscula inicial, no todo en mayúsculas).
    private String tipoTitulo(String tipo) { // Título.
        if ("PRACTICAS_PROFESIONALES".equals(tipo)) { return "Prácticas Profesionales"; } // Prácticas.
        if ("ESTADIA_PROFESIONAL".equals(tipo)) { return "Estadía Profesional"; } // Estadía.
        if ("ESTANCIA_PROFESIONAL".equals(tipo)) { return "Estancia Profesional"; } // Estancia.
        return "Servicio Social"; // Servicio social.
    } // Fin de tipoTitulo.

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

    // Periodo del oficio: "21 de mayo al 21 de agosto del 2025" (usa las fechas
    // del formulario, por si se corrigieron).
    private String periodoTexto() { // Periodo.
        String ingreso = parsearFecha(txtFechaIngreso.getText().trim(), estudiante.getFechaIngreso()); // Ingreso en BD.
        String fin = parsearFecha(txtFechaFin.getText().trim(), estudiante.getFechaFin()); // Fin en BD.
        String inicio = diaMes(ingreso); // Día y mes de ingreso.
        String finLargo = formatearFechaLarga(fin); // Fecha de fin larga.
        if (!inicio.isEmpty() && !finLargo.isEmpty()) { return inicio + " al " + finLargo; } // Ambas fechas.
        if (!inicio.isEmpty()) { return inicio; } // Solo ingreso.
        return finLargo; // Solo fin o vacío.
    } // Fin de periodoTexto.

    // Día y mes de una fecha: "21 de mayo" (vacío si no hay fecha).
    private String diaMes(String fecha) { // Día y mes.
        if (fecha == null || fecha.trim().isEmpty()) {
            return "";
        } // Sin fecha.
        try { // Intenta convertir.
            LocalDate f = LocalDate.parse(fecha.trim()); // Fecha.
            return f.getDayOfMonth() + " de " + MESES[f.getMonthValue() - 1]; // Texto.
        } catch (Exception ex) {
            return fecha;
        } // Fecha rota: la deja como está.
    } // Fin de diaMes.

    // Horas acumuladas con decimales limpios: 480, 208.5 o 378.32 (sin ceros de más).
    private String formatoHoras(double horas) { // Horas limpias.
        long minutos = Math.round(horas * 60); // Minutos totales.
        if (minutos % 60 == 0) { return String.valueOf(minutos / 60); } // Horas exactas.
        String texto = String.format(java.util.Locale.US, "%.2f", minutos / 60.0); // Dos decimales.
        while (texto.endsWith("0")) { texto = texto.substring(0, texto.length() - 1); } // Quita ceros.
        if (texto.endsWith(".")) { texto = texto.substring(0, texto.length() - 1); } // Quita el punto.
        return texto; // Horas limpias.
    } // Fin de formatoHoras.

    // Devuelve "" si el valor es null.
    private String nulo(String valor) { // Nulo seguro.
        return valor == null ? "" : valor; // Vacío o valor.
    } // Fin de nulo.
} // Fin de la clase DialogoOficioLiberacion.
