package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import java.awt.BorderLayout; // Diseño principal.
import javax.swing.JDialog; // Ventana modal.
import javax.swing.JFrame; // Ventana padre.
import javax.swing.JScrollPane; // Barra de desplazamiento.
import javax.swing.JTextArea; // Área de texto con el manual.

/**
 * DialogoAyuda (V17): manual completo y actualizado de todos los módulos del sistema.
 * CONEXIONES:
 * - Es abierto desde el menú Ayuda de com.seq.sisas.ui.VentanaPrincipal.
 */
public class DialogoAyuda extends JDialog { // Hereda de JDialog (modal).

    // Texto del manual, organizado por módulo y actualizado con todas las funciones.
    private static final String TEXTO = // Contenido estático del manual.
        "=== AYUDA SISAS ===\n" + // Título del manual.
        "Sistema de Asistencia de Servicio Social\n" + // Nombre oficial del sistema.
        "Departamento de Gestion y Vinculacion en Zona Norte - SEQ\n\n" + // Dependencia institucional.
        "BARRA DE MENUS\n" + // Encabezado de navegación.
        "   Gestion | Asistencia | Reportes | Administracion | Ayuda | Salir.\n\n" + // Menús disponibles.
        "1. GESTION DE ESTUDIANTES\n" + // Encabezado del módulo.
        "   - Buscar: filtra en vivo por nombre, apellidos o CURP.\n" + // Búsqueda en vivo.
        "   - Nuevo: registra alumno por secciones (escolares, personales, foto).\n" + // Formulario por secciones.
        "     Nivel: MEDIA_SUPERIOR o SUPERIOR. Tipo: servicio social, practicas\n" + // Niveles y tipos.
        "     profesionales, estadia o estancia profesional (segun el nivel).\n" + // Tipos por nivel.
        "   - CURP y fecha de nacimiento son opcionales: el folio es el\n" + // Opcionales (PASO 64/65).
        "     identificador. Matricula, especialidad y fecha fin opcionales.\n" + // Más opcionales.
        "     Genero y estado civil opcionales. Foto de perfil opcional y\n" + // Género y estado civil.
        "     edad en vivo al escribir la fecha de nacimiento.\n" + // Edad en vivo.
        "   - Editar: actualiza datos y fotografia.\n" + // Edición.
        "   - Cambiar Estado: activa o inactiva al alumno.\n" + // Estados.
        "   - Ver QR: muestra el codigo QR del alumno.\n" + // Visor de QR.
        "   - Eliminar: borra todo el rastro (asistencias, QR y foto);\n" + // Borrado seguro.
        "     el folio eliminado NO se reutiliza.\n" + // Regla de folios.
        "   - Un alumno puede tener dos folios: uno por cada tipo de servicio\n" + // Doble folio v1.1.
        "     (misma CURP con distinto tipo). Cada folio tiene su propio QR\n" + // QR y horas propios.
        "     y sus propias horas.\n" + // Cierre del doble folio.
        "   - La columna Horas se muestra cerrada (ej. 0h 20m / 450h).\n\n" + // Formato humano.
        "   - Menu de 3 puntos por alumno: Ajustar horas, Oficio de\n" + // Menú contextual.
        "     aceptacion y Registrar asistencia manual.\n" + // Opciones del menú.
        "   - Solo se puede tener una ventana de tarea abierta a la vez:\n" + // Guardia (PASO 67).
        "     si intentas abrir otra, el programa avisa y no la abre.\n" + // Aviso de la guardia.
        "     Guardala o cierrala antes de abrir otra.\n\n" + // Cierre de la guardia.
        "2. GESTION DE PREPAS Y UNIVERSIDADES\n" + // Encabezado de planteles.
        "   - Registra las escuelas por nombre y nivel (MEDIA_SUPERIOR\n" + // Alta de escuelas.
        "     o SUPERIOR). Sin escuelas registradas no se puede guardar\n" + // Requisito para guardar.
        "     un alumno.\n" + // Cierre del requisito.
        "   - Editar: agrega datos de contacto (clave de centro de trabajo,\n" + // Datos de contacto.
        "     direccion, codigo postal, director o coordinador, telefono\n" + // Campos de contacto.
        "     y correo). Esos datos solo se ven aqui, no en el reporte.\n\n" + // Solo en agregar/editar.
        "3. REGISTRO DE ASISTENCIA (MODO KIOSCO)\n" + // Encabezado del kiosco.
        "   - El alumno escribe su codigo o usa lector USB y presiona Enter.\n" + // Formas de escaneo.
        "   - Primer escaneo = ENTRADA, segundo = SALIDA con calculo de horas.\n" + // Movimientos.
        "   - Al completar sus horas avisa 'SERVICIO FINALIZADO'.\n" + // Aviso de finalización.
        "   - La ficha centrada muestra foto y 'ENTRADA - Bienvenido' o 'SALIDA',\n" + // Ficha visual.
        "     y se oculta sola a los 5 segundos por privacidad.\n" + // Privacidad automática.
        "   - La X no cierra el kiosco; solo 'Acceso Administrador' con contrasena.\n\n" + // Seguridad del kiosco.
        "4. OFICIO DE ACEPTACION\n" + // Encabezado del oficio.
        "   - Al registrar o editar un alumno, el programa pregunta si deseas\n" + // Pregunta al guardar.
        "     generar el oficio de aceptacion con sus datos.\n" + // Generación del oficio.
        "   - El formulario trae numero de oficio, asunto, fecha, lema anual,\n" + // Campos del formulario.
        "     destinatario, semestre, departamento, horas, plazo y horario.\n" + // Más campos.
        "     Elige en negrita nombre, matricula, especialidad y tipo.\n" + // Negritas elegibles.
        "   - Vista previa: revisa la hoja antes de imprimir (o guardar PDF).\n" + // Vista previa.
        "   - Disenar Oficio (menu Reportes): mueve, cambia tamano, rota y\n" + // Mini-paint.
        "     edita los textos y el membrete; el diseno se guarda.\n\n" + // Diseño guardado.
        "5. AJUSTE DE HORAS Y ASISTENCIA MANUAL\n" + // Encabezado de ajustes.
        "   - Ajustar horas: agrega o quita horas con motivo obligatorio y\n" + // Ajuste reforzado.
        "     contrasena del administrador. En el reporte los ajustes salen\n" + // Ajustes separados.
        "     en su propia seccion, separados de las horas del kiosco.\n" + // Sección aparte.
        "   - Registrar asistencia manual: carga los dias de una hoja firmada,\n" + // Carga manual.
        "     uno por uno, a un alumno ya registrado. La fecha avanza sola\n" + // Avance de fecha.
        "     al dia siguiente despues de guardar cada dia.\n\n" + // Cierre de la carga.
        "6. REPORTES\n" + // Encabezado de reportes.
        "   - Busque y seleccione al alumno; consulte por rango de fechas.\n" + // Consulta con filtros.
        "   - Vista Previa: hoja oficial con logos, datos, tabla, total y firma\n" + // Hoja oficial.
        "     de la directora; boton Imprimir (o guardar como PDF).\n" + // Impresión.
        "   - El titulo del reporte dice solo el tipo del alumno (servicio\n" + // Título por tipo.
        "     social, practicas, estadia o estancia). Estado CERRADA se\n" + // CERRADA a COMPLETADA.
        "     muestra como COMPLETADA.\n" + // Cierre del título.
        "   - Configuracion del Sistema: nombre y cargo de la directora y\n" + // Configuración viva.
        "     lema anual editables sin reinstalar (se guardan en\n" + // Lema anual.
        "     datos/configuracion.properties).\n\n" + // Archivo de configuración.
        "7. ADMINISTRACION\n" + // Encabezado de administración.
        "   - Gestion de Administradores: crear, editar, desactivar cuentas y\n" + // CRUD de cuentas.
        "     cambiar contrasena; nadie puede desactivar su propia cuenta.\n" + // Regla de seguridad.
        "   - Visor de Auditoria: historial de solo lectura de quien hizo que y\n" + // Auditoría.
        "     cuando, con busqueda por accion, detalle o responsable.\n" + // Búsqueda de auditoría.
        "   - Respaldo de Informacion: copia general anual o semestral con peso\n" + // Respaldo con periodo.
        "     informado; Restaurar valida el respaldo (sisas.db) y resguarda lo\n" + // Restauración segura.
        "     actual en datos_respaldo_previo antes de aplicar.\n\n" + // Resguardo automático.
        "8. AYUDA\n" + // Encabezado de ayuda.
        "   - Ayuda: este manual. Acerca de: version e imagen institucional.\n\n" + // Opciones del menú.
        "9. SEGURIDAD Y DATOS\n" + // Encabezado de seguridad.
        "   - Toda la informacion vive en la PC: carpeta datos/ (base de datos,\n" + // Almacenamiento local.
        "     fotos, QR, reportes y configuracion).\n" + // Contenido de datos/.
        "   - Cada accion queda firmada en auditoria con el administrador\n" + // Firma de responsabilidad.
        "     responsable.\n" + // Cierre de la firma.
        "   - Si ocurre un error inesperado, el programa muestra el aviso y\n" + // Manejador global.
        "     sigue abierto en vez de cerrarse.\n" + // Cierre del manejador.
        "   - Procedimiento de actualizacion del sistema: 1) Respaldo, 2) Cerrar,\n" + // Pasos de actualización.
        "     3) Instalar el programa nuevo en la misma carpeta C:\\SISAS\n" + // Instalación encima.
        "     conservando datos/, 4) Abrir (las migraciones de base de datos\n" + // Datos conservados.
        "     corren solas al arrancar).\n"; // Migraciones automáticas.

    // Constructor: owner = ventana principal.
    public DialogoAyuda(JFrame owner) { // Recibe al padre.
        super(owner, true); // true = modal.
        setTitle("Ayuda SISAS"); // Título del panel.
        setSize(560, 480); // Tamaño ampliado para el manual completo.
        setLocationRelativeTo(owner); // Centra sobre el padre.

        JTextArea area = new JTextArea(TEXTO); // Área con el manual actualizado.
        area.setEditable(false); // Solo lectura: el usuario no puede alterarlo.
        area.setLineWrap(true); // Ajuste de línea automático.
        area.setWrapStyleWord(true); // Corta por palabras, no por letras.
        area.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 13)); // Fuente clara tipo manual.

        add(new JScrollPane(area), BorderLayout.CENTER); // Área con scroll al centro.
    } // Fin del constructor.
} // Fin de la clase DialogoAyuda.
