package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import java.awt.BorderLayout; // Diseño principal.
import javax.swing.JDialog; // Ventana modal.
import javax.swing.JFrame; // Ventana padre.
import javax.swing.JScrollPane; // Barra de desplazamiento.
import javax.swing.JTextArea; // Área de texto con el manual.

/**
 * DialogoAyuda: manual completo y actualizado de todos los módulos del sistema.
 * CONEXIONES:
 * - Es abierto desde el menú Ayuda de com.seq.sisas.ui.VentanaPrincipal.
 * - Actualizado en el PASO 123 con las funciones de la versión 1.0.6.
 */
public class DialogoAyuda extends JDialog { // Hereda de JDialog (modal).

    // Texto del manual, organizado por módulo y actualizado con todas las funciones.
    private static final String TEXTO = // Contenido estático del manual.
        "=== AYUDA SISAS ===\n" + // Título del manual.
        "Sistema de Asistencia de Servicio Social\n" + // Nombre oficial del sistema.
        "Departamento de Gestion y Vinculacion en Zona Norte - SEQ\n\n" + // Dependencia institucional.
        "BARRA DE MENUS\n" + // Encabezado de navegación.
        "   Gestion | Asistencia | Reportes | Administracion | Ayuda | Salir.\n" + // Menús disponibles.
        "   Las ventanas principales se abren maximizadas. En cualquier campo\n" + // Ventanas maximizadas.
        "   de texto, clic derecho: Cortar, Copiar, Pegar y Seleccionar todo.\n\n" + // Portapapeles global.
        "1. GESTION DE ESTUDIANTES\n" + // Encabezado del módulo.
        "   - Buscar: filtra en vivo por nombre, apellidos o CURP.\n" + // Búsqueda en vivo.
        "   - Nuevo: registra alumno por secciones (escolares, personales, foto).\n" + // Formulario por secciones.
        "     Nivel: MEDIA_SUPERIOR o SUPERIOR. Tipo: servicio social, practicas\n" + // Niveles y tipos.
        "     profesionales, estadia o estancia profesional (segun el nivel).\n" + // Tipos por nivel.
        "   - CURP y fecha de nacimiento son opcionales: el folio es el\n" + // Opcionales.
        "     identificador. Matricula, especialidad y fecha fin opcionales.\n" + // Más opcionales.
        "     Genero y estado civil opcionales. Foto de perfil opcional.\n" + // Género y estado civil.
        "   - La columna Asistencia dice En Curso si el alumno esta adentro\n" + // Columna Asistencia.
        "     (entrada sin salida) o Cerrada si ya salio.\n" + // Estado de asistencia.
        "   - Menu de 3 puntos por alumno: Editar, Cambiar Estado, Ver QR,\n" + // Menú contextual.
        "     Ajustar horas, Registrar asistencia manual, Eliminar asistencia,\n" + // Más opciones.
        "     Credencial, Oficio de aceptacion, Oficio de liberacion y Eliminar.\n" + // Documentos y borrado.
        "   - Eliminar asistencia: borra un solo dia cargado por error, con\n" + // Borrado de un día.
        "     motivo y contrasena; las horas se descuentan solas.\n" + // Motivo obligatorio.
        "   - Eliminar: borra todo el rastro (asistencias, QR y foto);\n" + // Borrado seguro.
        "     el folio eliminado NO se reutiliza.\n" + // Regla de folios.
        "   - Un alumno puede tener dos folios: uno por cada tipo de servicio\n" + // Doble folio.
        "     (misma CURP con distinto tipo). Cada folio tiene su propio QR\n" + // QR y horas propios.
        "     y sus propias horas.\n" + // Cierre del doble folio.
        "   - Solo se puede tener una ventana de tarea abierta a la vez:\n" + // Guardia de ventana única.
        "     si intentas abrir otra, el programa avisa y no la abre.\n\n" + // Aviso de la guardia.
        "2. GESTION DE PREPAS Y UNIVERSIDADES\n" + // Encabezado de planteles.
        "   - Registra las escuelas por nombre y nivel (MEDIA_SUPERIOR\n" + // Alta de escuelas.
        "     o SUPERIOR). Sin escuelas registradas no se puede guardar\n" + // Requisito para guardar.
        "     un alumno.\n" + // Cierre del requisito.
        "   - Editar: agrega datos de contacto (clave de centro de trabajo,\n" + // Datos de contacto.
        "     direccion, codigo postal, director o coordinador, telefono\n" + // Campos de contacto.
        "     y correo). Esos datos solo se ven aqui, no en el reporte.\n\n" + // Solo en agregar/editar.
        "3. REGISTRO DE ASISTENCIA (MODO KIOSCO)\n" + // Encabezado del kiosco.
        "   - Se abre en pantalla completa. El alumno escribe su codigo o usa\n" + // Pantalla completa.
        "     lector USB y presiona Enter.\n" + // Formas de escaneo.
        "   - Primer escaneo = ENTRADA, segundo = SALIDA con calculo de horas.\n" + // Movimientos.
        "   - Al completar sus horas avisa 'SERVICIO FINALIZADO'.\n" + // Aviso de finalización.
        "   - La ficha muestra foto y nombre, y se oculta sola a los 5\n" + // Ficha visual.
        "     segundos por privacidad.\n" + // Privacidad automática.
        "   - La X no cierra el kiosco; solo 'Acceso Administrador' con contrasena.\n" + // Seguridad del kiosco.
        "   - Estudiantes activos hoy (menu Asistencia): lista los movimientos\n" + // Monitor de hoy.
        "     del dia con hora de entrada, salida y estado (En curso / Ya salio).\n\n" + // Columnas del monitor.
        "4. OFICIOS Y CREDENCIAL\n" + // Encabezado de documentos.
        "   - Oficio de aceptacion: al registrar un alumno, o desde su menu de\n" + // Oficio de aceptación.
        "     3 puntos. Numero de oficio manual, asunto, fecha, lema anual,\n" + // Campos del formulario.
        "     destinatario, semestre, departamento, horario y vista previa\n" + // Más campos.
        "     editable antes de imprimir (o guardar como PDF).\n" + // Vista previa.
        "   - Oficio de liberacion: desde el menu de 3 puntos, solo cuando el\n" + // Oficio de liberación.
        "     alumno ya finalizo sus horas. Trae departamento y horario\n" + // Campos libres.
        "     libres, y parrafo de presentacion del proyecto opcional.\n" + // Párrafo del proyecto.
        "   - Credencial: desde el menu de 3 puntos; se imprime a medida real\n" + // Credencial.
        "     (7 x 10 cm por cara) con la foto del alumno.\n\n" + // Medida real.
        "5. DISENADORES (MINI-PAINT)\n" + // Encabezado de diseñadores.
        "   - En el menu Reportes: Disenar Oficio de Aceptacion, Disenar Oficio\n" + // Tres diseñadores.
        "     de Liberacion y Disenar Credencial.\n" + // Tercer diseñador.
        "   - Clic: seleccionar. Arrastrar: mover. Esquina inferior derecha:\n" + // Controles básicos.
        "     cambiar tamano. Doble clic en un texto: editarlo.\n" + // Edición de texto.
        "   - Se ve el borde de la hoja y los margenes. Al arrastrar, el bloque\n" + // Borde y márgenes.
        "     se pega solo a bordes y centros cercanos y sale una linea guia.\n" + // Guías de alineación.
        "   - Deshacer (Ctrl+Z) y Rehacer (Ctrl+Y), tambien con botones.\n" + // Deshacer y rehacer.
        "   - Duplicar (Ctrl+D) copia el bloque; Al frente / Atras cambian\n" + // Duplicar y capas.
        "     su capa cuando un bloque tapa a otro.\n" + // Capas.
        "   - Flechas del teclado: mueven el bloque de 1 en 1 (Shift: 10).\n" + // Flechas.
        "   - Zoom - / Zoom + acercan o alejan la hoja; la barra de botones\n" + // Zoom.
        "     se desliza de lado si no caben todas las herramientas.\n" + // Barra deslizable.
        "   - Restablecer: vuelve al diseno de fabrica (se puede deshacer).\n" + // Restablecer diseño.
        "   - El diseno se guarda solo al cerrar el disenador, en la carpeta\n" + // Guardado automático.
        "     disenos/ junto a datos/.\n\n" + // Carpeta de diseños.
        "6. AJUSTE DE HORAS Y ASISTENCIA MANUAL\n" + // Encabezado de ajustes.
        "   - Ajustar horas: agrega o quita horas con motivo obligatorio y\n" + // Ajuste reforzado.
        "     contrasena del administrador. En el reporte los ajustes salen\n" + // Ajustes separados.
        "     en su propia seccion, separados de las horas del kiosco.\n" + // Sección aparte.
        "   - Registrar asistencia manual: carga los dias de una hoja firmada,\n" + // Carga manual.
        "     uno por uno, a un alumno ya registrado. La fecha avanza sola\n" + // Avance de fecha.
        "     al dia siguiente despues de guardar cada dia.\n\n" + // Cierre de la carga.
        "7. REPORTES\n" + // Encabezado de reportes.
        "   - Busque y seleccione al alumno: la lista dice nombre, tipo, nivel\n" + // Lista clara.
        "     y folio, para no confundir folios del mismo alumno.\n" + // Desambiguación.
        "   - Consulte por rango de fechas. La hoja oficial sale paginada\n" + // Consulta y paginado.
        "     (20 movimientos por pagina) con logos, datos, total y firma.\n" + // Hoja oficial.
        "   - Configuracion del Sistema: nombre y cargo de la directora y\n" + // Configuración viva.
        "     lema anual editables sin reinstalar.\n\n" + // Lema anual.
        "8. ADMINISTRACION\n" + // Encabezado de administración.
        "   - Gestion de Administradores: crear, editar, desactivar cuentas y\n" + // CRUD de cuentas.
        "     cambiar contrasena; nadie puede desactivar su propia cuenta.\n" + // Regla de seguridad.
        "   - Visor de Auditoria: historial de solo lectura; doble clic en un\n" + // Auditoría.
        "     renglon abre el detalle completo del movimiento.\n" + // Detalle de auditoría.
        "   - Respaldo de Informacion: respaldar (anual o semestral, incluye\n" + // Respaldo con diseños.
        "     los disenos), restaurar un respaldo, o importar el respaldo de\n" + // Restaurar e importar.
        "     otra PC sin borrar lo que ya hay (copia los dias que falten).\n\n" + // Importador.
        "9. AYUDA\n" + // Encabezado de ayuda.
        "   - Ayuda: este manual. Acerca de: version e imagen institucional.\n\n" + // Opciones del menú.
        "10. SEGURIDAD Y DATOS\n" + // Encabezado de seguridad.
        "   - Toda la informacion vive en esta PC: carpeta datos/ (base de\n" + // Almacenamiento local.
        "     datos, fotos, QR y configuracion) y carpeta disenos/.\n" + // Contenido local.
        "   - Cada accion queda firmada en auditoria con el administrador\n" + // Firma de responsabilidad.
        "     responsable.\n" + // Cierre de la firma.
        "   - Si ocurre un error inesperado, el programa muestra el aviso y\n" + // Manejador global.
        "     sigue abierto en vez de cerrarse.\n" + // Cierre del manejador.
        "   - Actualizar el sistema: 1) Respaldo, 2) Cerrar el programa,\n" + // Pasos de actualización.
        "     3) Instalar la version nueva en la misma carpeta C:\\SISAS\n" + // Instalación encima.
        "     (datos/ y disenos/ se conservan), 4) Abrir.\n"; // Datos conservados.

    // Constructor: owner = ventana principal.
    public DialogoAyuda(JFrame owner) { // Recibe al padre.
        super(owner, true); // true = modal.
        setTitle("Ayuda SISAS"); // Título del panel.
        setSize(620, 560); // Tamaño ampliado para el manual completo.
        setLocationRelativeTo(owner); // Centra sobre el padre.

        JTextArea area = new JTextArea(TEXTO); // Área con el manual actualizado.
        area.setEditable(false); // Solo lectura: el usuario no puede alterarlo.
        area.setLineWrap(true); // Ajuste de línea automático.
        area.setWrapStyleWord(true); // Corta por palabras, no por letras.
        area.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 13)); // Fuente clara tipo manual.
        area.setCaretPosition(0); // Empieza desde arriba.

        add(new JScrollPane(area), BorderLayout.CENTER); // Área con scroll al centro.
    } // Fin del constructor.
} // Fin de la clase DialogoAyuda.
