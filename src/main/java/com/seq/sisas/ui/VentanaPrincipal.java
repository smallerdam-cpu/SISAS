package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.Administrador; // Entidad del admin logueado.
import com.seq.sisas.modelo.Estudiante; // Entidad alumno.
import com.seq.sisas.servicio.ServicioEstudiante; // Lógica de alumnos.
import com.seq.sisas.utilidad.VentanasUnicas; // Una sola ventana por módulo.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Color; // Colores del panel.
import java.awt.Font; // Fuentes del panel.
import java.awt.Image; // Escudo del panel.
import java.time.LocalDate; // Fecha de hoy.
import java.time.format.DateTimeFormatter; // Formato de fecha.
import java.util.Locale; // Español para la fecha.
import javax.swing.BorderFactory; // Bordes del panel.
import javax.swing.Box; // Espacios del panel.
import javax.swing.BoxLayout; // Apilado vertical.
import javax.swing.ImageIcon; // Icono del escudo.
import javax.swing.JPanel; // Contenedores del panel.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import javax.swing.JFrame; // Ventana.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JMenu; // Menú desplegable de la barra.
import javax.swing.JMenuBar; // Barra de menú superior.
import javax.swing.JMenuItem; // Opción dentro de un menú.
import javax.swing.JOptionPane; // Diálogo de aviso.

/**
 * VentanaPrincipal (V12): barra de menú ordenada estilo SIOSAD, sin botones
 * flotantes.
 * CONEXIONES:
 * - Recibe Administrador de com.seq.sisas.ui.VentanaLogin.
 * - Desde la barra abre: VentanaGestionEstudiantes, kiosco VentanaAsistencia,
 * VentanaReporters, DialogoAyuda y DialogoAcercaDe.
 */
public class VentanaPrincipal extends JFrame { // Hereda de JFrame.

    // private Administrador adminLogueado; // Admin actual en memoria.

    // Constructor que recibe al administrador logueado.
    public VentanaPrincipal(Administrador adminLogueado) { // Recibe al admin.
        // this.adminLogueado = adminLogueado; // Guarda al admin.

        setTitle("SISAS - Panel Principal"); // Título.
        // setSize(800, 450); // Tamaño initial ordenado y ligero.
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Pantalla completa.
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Cierra todo al salir.
        // setLocationRelativeTo(null); // Centra en pantalla.

        // --- Barra de menú superior en orden de proceso, estilo SIOSAD (PASO 132):
        // Gestión, Asistencia, Reportes, Diseños, Administración, Ayuda, Salir.
        JMenuBar barraMenu = new JMenuBar(); // Barra estilo SIOSAD.

        JMenu menuGestion = new JMenu("Gestión"); // Menú de gestión.
        JMenuItem itemGestion = new JMenuItem("Gestión de Estudiantes"); // Opción que abre el módulo.
        menuGestion.add(itemGestion); // Agrega la opción al menú.
        JMenuItem itemActivos = new JMenuItem("Estudiantes activos el día de hoy"); // Opción que abre el monitor del día.
        menuGestion.add(itemActivos); // Agrega la opción al menú.
        menuGestion.addSeparator(); // Separador.
        JMenuItem itemInstituciones = new JMenuItem("Gestión de Prepas y Universidades"); // Opción que abre el módulo de planteles.
        menuGestion.add(itemInstituciones); // Agrega la opción al menú.

        JMenu menuAsistencia = new JMenu("Asistencia"); // Menú de asistencia.
        JMenuItem itemAsistencia = new JMenuItem("Registro de Asistencia (Kiosco)"); // Opción que abre el kiosco.
        menuAsistencia.add(itemAsistencia); // Agrega la opción al menú.

        JMenu menuReportes = new JMenu("Reportes"); // Menú de reportes.
        JMenuItem itemReportes = new JMenuItem("Hoja de asistencia por alumno"); // Opción que abre reportes.
        menuReportes.add(itemReportes); // Agrega la opción al menú.

        JMenu menuDisenos = new JMenu("Diseños"); // Menú de diseñadores.
        JMenuItem itemDisenoOficio = new JMenuItem("Diseñar Oficio de Aceptación"); // Opción para diseñar el oficio.
        menuDisenos.add(itemDisenoOficio); // Agrega la opción al menú.
        JMenuItem itemDisenoOficioLiberacion = new JMenuItem("Diseñar Oficio de Liberación"); // Opción para diseñar el oficio de liberación.
        menuDisenos.add(itemDisenoOficioLiberacion); // Agrega la opción al menú.
        JMenuItem itemDisenoCredencial = new JMenuItem("Diseñar Credencial"); // Opción para diseñar la credencial.
        menuDisenos.add(itemDisenoCredencial); // Agrega la opción al menú.

        JMenu menuAdmin = new JMenu("Administración"); // Menú de administración.
        JMenuItem itemAdmins = new JMenuItem("Gestión de Administradores"); // Opción que abre el módulo.
        menuAdmin.add(itemAdmins); // Agrega la opción al menú.
        JMenuItem itemAuditoria = new JMenuItem("Visor de Auditoría"); // Opción que abre el historial.
        menuAdmin.add(itemAuditoria); // Agrega la opción al menú.
        menuAdmin.addSeparator(); // Separador.
        JMenuItem itemRespaldo = new JMenuItem("Respaldo de Información"); // Opción que abre el módulo de respaldos.
        menuAdmin.add(itemRespaldo); // Agrega la opción al menú.
        JMenuItem itemConfig = new JMenuItem("Configuración de Firma y Cargo"); // Opción para editar directora sin reinstalar.
        menuAdmin.add(itemConfig); // Agrega la opción al menú.

        JMenu menuAyuda = new JMenu("Ayuda"); // Menú de ayuda.
        JMenuItem itemAyuda = new JMenuItem("Ayuda"); // Opción manual en pantalla.
        JMenuItem itemAcerca = new JMenuItem("Acerca de..."); // Opción cuadro institucional.
        menuAyuda.add(itemAyuda); // Agrega manual.
        menuAyuda.add(itemAcerca); // Agrega acerca de.

        JMenu menuSalir = new JMenu("Salir"); // Menú de salida.
        JMenuItem itemCerrar = new JMenuItem("Cerrar Sesión"); // Opción que cierra la sesión.
        menuSalir.add(itemCerrar); // Agrega la opción al menú.

        barraMenu.add(menuGestion); // 1. Gestión.
        barraMenu.add(menuAsistencia); // 2. Asistencia.
        barraMenu.add(menuReportes); // 3. Reportes.
        barraMenu.add(menuDisenos); // 4. Diseños.
        barraMenu.add(menuAdmin); // 5. Administración.
        barraMenu.add(menuAyuda); // 6. Ayuda.
        barraMenu.add(menuSalir); // 7. Salir.
        setJMenuBar(barraMenu); // Instala la barra en la ventana.

        // --- Acciones de cada opción (abren el módulo directamente) ---
        itemGestion.addActionListener(new ActionListener() { // Escucha clic en Gestión de Estudiantes.
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanasUnicas.mostrar("gestion-estudiantes", () -> new VentanaGestionEstudiantes(adminLogueado)); // Sin duplicar.
            } // Abre el módulo de alumnos.
        }); // Fin del listener.

        itemActivos.addActionListener(new ActionListener() { // Escucha clic en Estudiantes activos.
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanasUnicas.mostrar("estudiantes-activos", () -> new VentanaEstudiantesActivos()); // Sin duplicar.
            } // Abre el monitor del día.
        }); // Fin del listener.

        itemInstituciones.addActionListener(new ActionListener() { // Escucha clic en Gestión de Prepas y Universidades.
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanasUnicas.mostrar("instituciones", () -> new VentanaGestionInstituciones(adminLogueado)); // Sin duplicar.
            } // Abre el módulo de planteles.
        }); // Fin del listener.

        itemAsistencia.addActionListener(new ActionListener() { // Escucha clic en Registro de Asistencia.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                setVisible(false); // Oculta el panel: el alumno no ve otras opciones.
                new VentanaAsistencia(adminLogueado, VentanaPrincipal.this).setVisible(true); // Abre el kiosco seguro.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        itemReportes.addActionListener(new ActionListener() { // Escucha clic en Reportes y Excel.
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanasUnicas.mostrar("reportes", () -> new VentanaReportes(adminLogueado)); // Sin duplicar.
            } // Abre el módulo de reportes.
        }); // Fin del listener.

        itemConfig.addActionListener(new ActionListener() { // Escucha clic en configuración.
            @Override
            public void actionPerformed(ActionEvent e) {
                new DialogoConfiguracion(VentanaPrincipal.this).setVisible(true);
            } // Abre el diálogo de configuración.
        }); // Fin del listener.

        itemDisenoOficio.addActionListener(new ActionListener() { // Escucha clic en diseñar oficio.
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanasUnicas.mostrar("diseno-oficio", () -> new VentanaDisenoOficio()); // Sin duplicar.
            } // Abre el diseñador del oficio.
        }); // Fin del listener.

        itemDisenoOficioLiberacion.addActionListener(new ActionListener() { // Escucha clic en diseñar oficio de liberación.
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanasUnicas.mostrar("diseno-liberacion", () -> new VentanaDisenoOficioLiberacion()); // Sin duplicar.
            } // Abre el diseñador del oficio de liberación.
        }); // Fin del listener.

        itemDisenoCredencial.addActionListener(new ActionListener() { // Escucha clic en diseñar credencial.
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanasUnicas.mostrar("diseno-credencial", () -> new VentanaDisenoCredencial()); // Sin duplicar.
            } // Abre el diseñador de la credencial.
        }); // Fin del listener.

        itemAdmins.addActionListener(new ActionListener() { // Escucha clic en Gestión de Administradores.
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanasUnicas.mostrar("administradores", () -> new VentanaGestionAdministradores(adminLogueado)); // Sin duplicar.
            } // Abre el módulo de cuentas.
        }); // Fin del listener.

        itemAuditoria.addActionListener(new ActionListener() { // Escucha clic en Visor de Auditoría.
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanasUnicas.mostrar("auditoria", () -> new VentanaAuditoria()); // Sin duplicar.
            } // Abre el historial de solo lectura.
        }); // Fin del listener.

        itemRespaldo.addActionListener(new ActionListener() { // Escucha clic en Respaldo de Información.
            @Override
            public void actionPerformed(ActionEvent e) {
                new DialogoRespaldo(VentanaPrincipal.this).setVisible(true);
            } // Abre el diálogo de respaldo.
        }); // Fin del listener.

        itemAyuda.addActionListener(new ActionListener() { // Escucha clic en Ayuda.
            @Override
            public void actionPerformed(ActionEvent e) {
                new DialogoAyuda(VentanaPrincipal.this).setVisible(true);
            } // Abre el manual.
        }); // Fin del listener.

        itemAcerca.addActionListener(new ActionListener() { // Escucha clic en Acerca de.
            @Override
            public void actionPerformed(ActionEvent e) {
                new DialogoAcercaDe(VentanaPrincipal.this).setVisible(true);
            } // Abre el cuadro institucional.
        }); // Fin del listener.

        itemCerrar.addActionListener(new ActionListener() { // Escucha clic en Cerrar Sesión.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                dispose(); // Cierra el panel.
                new VentanaLogin().setVisible(true); // Vuelve al login.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        // --- Panel principal estilo SIOSAD (PASO 132): encabezado con usuario,
        // escudo al centro y barra de estado abajo. ---
        String fechaHoy = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", new Locale("es", "MX"))); // Fecha larga.
        fechaHoy = Character.toUpperCase(fechaHoy.charAt(0)) + fechaHoy.substring(1); // Primera letra mayúscula.

        JPanel encabezado = new JPanel(new BorderLayout()); // Encabezado del panel.
        encabezado.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16)); // Margen interno.
        JLabel lblBienvenida = new JLabel("Bienvenido, " + adminLogueado.getNombreCompleto()); // Saludo personalizado.
        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 20)); // Fuente destacada.
        lblBienvenida.setForeground(new Color(8, 30, 93)); // Azul marino del escudo.
        encabezado.add(lblBienvenida, BorderLayout.WEST); // Usuario a la izquierda.
        JLabel lblFecha = new JLabel(fechaHoy); // Fecha de hoy.
        lblFecha.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Fuente normal.
        encabezado.add(lblFecha, BorderLayout.EAST); // Fecha a la derecha.
        add(encabezado, BorderLayout.NORTH); // Encabezado arriba.

        JPanel centro = new JPanel(); // Zona central.
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS)); // Apila escudo y textos.
        centro.add(Box.createVerticalGlue()); // Empuja el bloque al centro.
        try { // Intenta cargar el escudo.
            ImageIcon escudo = new ImageIcon(getClass().getResource("/imagenes/logo.png")); // Escudo oficial.
            Image escalado = escudo.getImage().getScaledInstance(220, 220, Image.SCALE_SMOOTH); // Tamaño del panel.
            JLabel lblEscudo = new JLabel(new ImageIcon(escalado)); // Etiqueta con el escudo.
            lblEscudo.setAlignmentX(0.5f); // Centrado.
            centro.add(lblEscudo); // Agrega el escudo.
        } catch (Exception ex) { // Si falta el recurso, el panel sigue sin escudo.
        } // Fin del escudo.
        JLabel lblSistema = new JLabel("Sistema Integral de Seguimiento de Asistencia de Servicio Social"); // Nombre completo.
        lblSistema.setFont(new Font("Segoe UI", Font.BOLD, 18)); // Fuente destacada.
        lblSistema.setForeground(new Color(8, 30, 93)); // Azul marino del escudo.
        lblSistema.setAlignmentX(0.5f); // Centrado.
        centro.add(Box.createVerticalStrut(12)); // Espacio.
        centro.add(lblSistema); // Agrega el nombre.
        JLabel lblDependencia = new JLabel("Departamento de Gestión y Vinculación en Zona Norte"); // Dependencia.
        lblDependencia.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Fuente normal.
        lblDependencia.setAlignmentX(0.5f); // Centrado.
        centro.add(Box.createVerticalStrut(4)); // Espacio.
        centro.add(lblDependencia); // Agrega la dependencia.
        centro.add(Box.createVerticalGlue()); // Empuja el bloque al centro.
        add(centro, BorderLayout.CENTER); // Zona central.

        JPanel barraEstado = new JPanel(new BorderLayout()); // Barra de estado estilo SIOSAD.
        barraEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(180, 198, 231)), // Línea superior azul.
                BorderFactory.createEmptyBorder(4, 16, 4, 16))); // Margen interno.
        JLabel lblUsuario = new JLabel("Usuario: " + adminLogueado.getNombreCompleto()); // Usuario en sesión.
        barraEstado.add(lblUsuario, BorderLayout.WEST); // A la izquierda.
        JLabel lblVersion = new JLabel("SISAS - Panel Principal"); // Identificación.
        barraEstado.add(lblVersion, BorderLayout.EAST); // A la derecha.
        add(barraEstado, BorderLayout.SOUTH); // Barra de estado abajo.

        // --- Aviso al arrancar: alumnos con datos incompletos por actualizar. ---
        try { // Intenta revisar los datos.
            ServicioEstudiante servicioEst = new ServicioEstudiante(); // Lógica de alumnos.
            int incompletos = 0; // Contador.
            for (Estudiante est : servicioEst.listarEstudiantes()) { // Recorre alumnos.
                boolean sinNivel = est.getNivel() == null || est.getNivel().trim().isEmpty(); // Sin nivel.
                boolean sinTipo = est.getTipoServicio() == null || est.getTipoServicio().trim().isEmpty(); // Sin tipo.
                boolean sinEscuela = est.getInstitucionId() == 0; // Sin plantel ligado.
                if (sinNivel || sinTipo || sinEscuela) { incompletos++; } // Falta algo.
            } // Fin del recorrido.
            if (incompletos > 0) { // Si hay alumnos por actualizar...
                JOptionPane.showMessageDialog(this,
                        "Hay " + incompletos + " alumno(s) con datos incompletos (nivel, tipo o escuela).\nActualízalos en Gestión > Gestión de Estudiantes.",
                        "Datos incompletos", JOptionPane.WARNING_MESSAGE); // Avisa una vez al arrancar.
            } // Fin del aviso.
        } catch (Exception ex) { // Si falla la revisión, no bloquea el arranque.
            System.out.println("SISAS: no se pudo revisar alumnos incompletos: " + ex.getMessage()); // Solo consola.
        } // Fin de revisión.
    } // Fin del constructor.
} // Fin de la clase VentanaPrincipal.