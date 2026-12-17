# SISAS

**SISAS** = **Sistema Integral de Seguimiento de Asistencia de Servicio Social**.

Sistema de escritorio desarrollado para el Departamento de Educación Media Superior y
Preparatoria Abierta de la Secretaría de Educación de Quintana Roo (SEQ).
Controla el registro de asistencia, horas acumuladas y expedientes oficiales de los
estudiantes de servicio social, con auditoría y seguridad de nivel institucional.

## ¿Qué hace SISAS?

- **Acceso seguro**: login de administradores con contraseña cifrada (BCrypt).
- **Gestión de estudiantes**: registro con CURP y fecha de nacimiento obligatorias,
  edad en vivo, fotografía opcional, código QR único y **folio oficial secuencial
  que jamás se reutiliza**.
- **Kiosco de asistencia**: el alumno registra ENTRADA/SALIDA con su código o lector
  QR USB; muestra ficha con fotografía que se oculta a los 5 segundos por privacidad;
  la pantalla queda bloqueada y solo sale con contraseña del administrador.
- **Ajustes de horas**: agrega o quita horas (pagos dobles/triples o descuentos) con
  motivo y contraseña; queda firmado en auditoría y reflejado en reportes.
- **Reportes oficiales**: vista previa e impresión de hoja con logos SEQ/SEP y firma
  de la dirección (discreta: los ajustes se absorben en el total); solo Vista Previa
  para imprimir y guardar PDF.
- **Administración**: creación y control de administradores, visor de auditoría de
  solo lectura, respaldo general (anual/semestral) con peso informado y restauración
  con resguardo automático.

## Compatibilidad

- **Sistemas operativos**: Windows 10 y Windows 11 (64 bits).
- **Instalador autónomo**: incluye Java embebido; la PC de oficina NO necesita
  instalar Java ni nada más.
- **Hardware**: compatible con lectores de QR USB (modo teclado) y cualquier
  impresora de Windows (incluye "Imprimir en PDF").
- **Archivos que genera/lee**: `.xlsx` (Excel), `.png`/`.jpg` (QR, fotos, logos),
  `.properties` (configuración editable sin reinstalar).
- **Sin internet**: toda la información vive localmente en la carpeta `datos/`.

## Historia del desarrollo

SISAS nació en 2026 como proyecto ante la necesidad real del Departamento
de sustituir el control manual de asistencia de estudiantes de servicio social.
Se construyó con la metodología de **versiones incrementales validadas una por una**:

1. Login seguro, base de datos SQLite y auditoría con responsable.
2. Estudiantes con código QR y folios oficiales.
3. Kiosco de asistencia con cálculo automático de horas.
4. Reportes y expedientes en Excel.
5. Fotografía del estudiante y ficha visual en el kiosco.
6. Búsquedas por nombre/apellidos/CURP.
7. Modo kiosco bloqueado con contraseña y privacidad de 5 segundos.
8. Eliminación segura con folios no reutilizables.
9. Rediseño de interfaz con medidas fijas independientes de la ventana.
10. Hoja oficial con logos y firma (pantalla, impresión y Excel).
11. Gestión de administradores, auditoría, respaldos y ajustes de horas.
12. Empaquetado final como instalador `.exe` para Windows.

Tecnologías: Java 17 (Swing), SQLite, Apache POI, ZXing, BCrypt y jpackage.

## Actualizaciones

- 2026-11-10: DialogoEstudiante ("Registrar Estudiante") — vista previa de la foto 120x120 al cargar imagen; campos de texto con tamaño fijo 200x26 (110x26 fecha de nacimiento) que ya no se encogen al cargar la foto; estado de foto corto ("Foto cargada"); diálogo ampliado a 680x620.
- 2026-11-10: VentanaPrincipal ("SISAS - Panel Principal") — ahora abre a pantalla completa.
- 2026-11-12: Base de datos — tabla instituciones (nombre único, nivel PREPA/UNIVERSIDAD) y migración V8 en estudiantes: institucion_id, nivel, tipo_servicio
matricula, especialidad, fecha_fin. Sin cambios en UI todavía.
- 2026-11-13: Registro prepa/universidad — Gestión de Prepas y Universidades en el menú Gestión (crear por nombre y nivel); DialogoEstudiante con Nivel PREPA/UNIVERSIDAD, Escuela como lista filtrada por nivel, Tipo SERVICIO_SOCIAL/PRACTICAS_PROFESIONALES solo para UNIVERSIDAD, y campos matrícula, especialidad y fecha fin; la hoja de reporte muestra nivel, tipo, matrícula, especialidad y fecha fin; se quitó Exportar Excel, el reporte queda solo en Vista Previa para imprimir y guardar PDF.
- 2026-11-20: Gestión de Prepas y Universidades — ahora se pueden editar instituciones y agregarles CCT, dirección, CP, director o coordinador, teléfono y correo (solo en agregar/editar, no en el reporte impreso); corrección del error "no such column: 'clave_centro_trabajo'" al abrir Gestión (los SELECTs del DAO ya piden las 6 columnas de contacto) y del cierre inesperado al dar Editar en Gestión de Estudiantes.
- 2026-11-24: Reporte oficial — encabezado con dirección y jefatura centrados entre los logos en dos líneas, título un poco más abajo y logos más grandes conservando su proporción.
- 2026-12-03: Reporte oficial v1.1 — encabezado centrado a lo ancho, Departamento de Gestión y Vinculación en Zona Norte, título REPORTE DE ASISTENCIA DE SERVICIO SOCIAL / PRÁCTICAS PROFESIONALES, logo Quintana Roo más a la derecha, Estado CERRADA se imprime como COMPLETADA y firmas en dos bloques (Autoriza a la izquierda, directora a la derecha).
- 2026-12-03: Registro de estudiantes v1.1 — niveles MEDIA_SUPERIOR y SUPERIOR (los valores viejos PREPA/UNIVERSIDAD se muestran convertidos al editar) y tipos por nivel: Media Superior servicio social y prácticas; Superior suma estadía y estancia profesional.
- 2026-12-03: Servicio de instituciones v1.1 — crear y editar aceptan niveles MEDIA_SUPERIOR y SUPERIOR.
- 2026-12-03: Gestión de instituciones v1.1 — combo de nivel con MEDIA_SUPERIOR y SUPERIOR (los valores viejos se muestran convertidos al editar).
- 2026-12-03: Base de datos v1.1 — migración V10 convierte los niveles viejos (PREPA a MEDIA_SUPERIOR, UNIVERSIDAD a SUPERIOR) en instituciones y estudiantes al arrancar.
- 2026-12-03: Panel principal v1.1 — al arrancar avisa cuántos alumnos tienen datos incompletos (sin nivel, sin tipo o sin escuela) para actualizarlos.
- 2026-12-03: Reporte v1.1 — los ajustes de horas se listan en su propia sección con subtotal, separados de las horas de kiosco; el ajuste con motivo y contraseña ya existía y no cambió.
- 2026-12-03: Reporte v1.1 — el título dice solo el tipo de servicio del alumno (servicio social, prácticas, estadía o estancia); sin tipo guardado queda el título genérico.
- 2026-12-03: Base de datos v1.1 — migración V11: la CURP ya no es única sola, es única por CURP + tipo de servicio, para que un alumno pueda tener dos folios (uno por servicio).
- 2026-12-03: Doble folio v1.1 — nuevo método para buscar alumno por CURP + tipo de servicio; el registro lo usará en el siguiente paso.
- 2026-12-03: Doble folio v1.1 — registrar un alumno ya no rechaza la CURP sola: solo rechaza la misma CURP con el mismo tipo de servicio, así un alumno puede tener dos folios.
- 2026-12-03: Oficio de aceptación — lema anual editable en configuración (se cambia cada año sin recompilar) y guardar() ya no borra las demás claves.
- 2026-12-03: Oficio de aceptación — fuentes Montserrat (Regular/Bold) y membrete del oficio agregados como recursos del programa, con FuentesOficio para cargarlos.
- 2026-12-03: Oficio de aceptación — lienzo del oficio con el membrete y los textos del diseño base (vista del diseño, aún sin edición).
- 2026-12-03: Oficio de aceptación — mini-paint del diseño: seleccionar, mover, cambiar tamaño, rotar, eliminar, agregar imágenes y cambiar el membrete, con el diseño guardado en datos/oficio_diseno.properties.
- 2026-12-03: Oficio de aceptación — mini-paint del diseño: seleccionar, mover, cambiar tamaño, rotar, eliminar, agregar imágenes, cambiar el membrete y formato de texto (alineación, tamaño, negrita), con el diseño guardado en datos/oficio_diseno.properties.
- 2026-12-03: Oficio de aceptación — formulario con los datos del alumno pre-llenados, negritas elegibles en el cuerpo (nombre, matrícula, especialidad, tipo) y vista previa del oficio para imprimir o guardar en PDF.
- 2026-12-04: Oficio de aceptación — ventanas con minimizar y movimiento libre, guardar cambios del alumno desde el formulario y número de oficio persistente (el siguiente ya viene sugerido).
- 2026-12-04: Oficio de aceptación — al registrar o editar un alumno, el programa pregunta si se genera su oficio de aceptación.
- 2026-12-04: Registro de estudiantes — género y estado civil (campos nuevos en el modelo).
- 2026-12-04: Registro de estudiantes — migración V12 agrega género y estado civil a la base de datos.
- 2026-12-04: Registro de estudiantes — DAO guarda y lee género y estado civil.
- 2026-12-04: Registro de estudiantes — género y estado civil en el formulario (listas opcionales).
- 2026-12-04: Historial de hoja firmada — el servicio ya puede registrar un día manual con fecha, entrada y salida.
- 2026-12-04: Historial de hoja firmada — ventana para cargar los días uno por uno (avanza la fecha sola al guardar).
- 2026-12-04: Historial de hoja firmada — opción "Registrar asistencia manual" en el menú de Gestión de Estudiantes.
- 2026-12-04: Registro de estudiantes — la ventana ahora tiene barra de desplazamiento y los botones Guardar/Cancelar siempre visibles en pantallas chicas.
- 2026-12-04: Registro de estudiantes — corrección: el campo Horas requeridas estaba tapado por el combo de Estado civil, ahora tiene su propia fila.
- 2026-12-04: Registro de estudiantes — corrección: la etiqueta de Estado civil estaba perdida y el combo quedaba en su lugar.
- 2026-12-04: Registro de estudiantes — formulario por secciones (escolares, personales, foto), CURP y fecha de nacimiento opcionales (el folio es el identificador) y corrección del oficio al registrar.
- 2026-12-04: Main con manejador global de errores — si ocurre un error inesperado en cualquier ventana, muestra el aviso y el programa sigue abierto en vez de cerrarse.
- 2026-12-04: Guardia de una sola tarea (GestorVentanas) — si intentas abrir otra ventana de trabajo con una tarea sin guardar ni cerrar, avisa y no la abre; el registro de estudiante ya es ventana con minimizar y se puede estirar.
- 2026-12-04: Vista previa del reporte ya es ventana con minimizar y se puede estirar, con la guardia de una sola tarea.
- 2026-12-04: Oficio de aceptación con la guardia de una sola tarea — no se abre si hay otra tarea en curso, y al guardar con Sí al oficio el registro se cierra primero para que el oficio sí abra.
- 2026-12-04: Ajuste de horas y asistencia manual ya son ventanas con minimizar y se pueden estirar, con la guardia de una sola tarea.
- 2026-12-04: Diálogos chicos (Configuración, Administrador, Respaldo, Acerca de) ya se pueden estirar.
- 2026-12-04: Ayuda actualizada — sin Excel, CURP y fecha de nacimiento opcionales, niveles y tipos v1.1, doble folio, oficio, ajuste y asistencia manual, y guardia de una sola tarea.
- 2026-12-04: Acerca de oficial v1.0.0 — escudo propio de la Dirección (birrete, libro y laureles), escala proporcional sin estirar, descripción en 2 líneas, dependencia Departamento de Gestión y Vinculación en Zona Norte, sin logos SEQ.
- 2026-12-04: Botón de 3 puntos con fuente Segoe UI Symbol: Segoe UI no tiene el glifo ⋮ y salía un cuadro vacío.
- 2026-12-04: Tema claro cálido de alto contraste — fondo crema, letra 15, filas de tabla más altas; botones con fondo nativo de Windows y letra oscura (el tema de Windows ignora el fondo del botón); no toca el reporte ni el Acerca de.
- 2026-12-04: Diálogos chicos (Configuración, Administrador, Ajuste de Horas, Asistencia Manual) con tamaño automático y campos flexibles: ya no se aplastan con la letra 15.
- 2026-12-04: Menú de 3 puntos con MenuUtil: se abre hacia arriba cuando no cabe abajo, nunca se esconde bajo la barra de Windows; botones de Gestión sin ancho fijo.
-2026-12-07 - PASO 80: Eliminar asistencia (borra un día cargado mal o un ajuste erróneo) con motivo obligatorio, resta las horas y firma en auditoría.
-2026-12-07 - PASO 81: Diálogo Eliminar asistencia (tabla de movimientos, motivo obligatorio y contraseña del admin).
-2026-12-07 - PASO 82: Ítem Eliminar asistencia en el menú ⋮ (abre el diálogo de borrado con motivo y contraseña).
-2026-12-07 - PASO 83: Reporte oficial paginado (20 movimientos por hoja, ajustes/total/firmas en la última, "Página X de Y" en todas).
-2026-12-07 - Version 1.0.1: eliminar asistencia (PASO 80-82) y reporte paginado (PASO 83).
-2026-12-08 - PASO 85: Tabla de Gestión sin CURP, con columnas Tipo y Nivel.
-2026-12-08 - PASO 86: Campos de fecha con guion automático (aaaa-mm-dd).
-2026-12-08 - PASO 87: Vista previa de foto al agregar y al editar estudiante.
-2026-12-08 - PASO 88: Oficio con opción Matrícula o Número de control.
-2026-12-08 - PASO 89: Oficio con Carrera (Superior) o Especialidad (Media Superior).
-2026-12-08 - PASO 90: Logo SEQ arriba del título en el inicio de sesión.
2026-12-08 - Version 1.0.2: columnas Tipo y Nivel (PASO 85), auto-formato de fechas (PASO 86), vista previa de foto (PASO 87), Matrícula o Número de control (PASO 88), Carrera/Especialidad (PASO 89) y -logo SEQ en el login (PASO 90).
-2026-12-08 - PASO 92: Imprimir credencial desde Gestión (diseño base fijo como el ejemplo).
-2026-12-08 - PASO 93: Mini-paint para diseñar la credencial (mover, agrandar, rotar, color).
-2026-12-08 - PASO 94: La vista previa de la credencial usa el diseño guardado del mini-paint (lo diseñado es lo que se imprime).
-2026-12-08 - Version 1.0.3: Credencial con mini-paint y vista previa con diseno guardado (PASO 92-94).
-2026-12-09 - PASO 96: La credencial imprime a medida real, 7 cm x 10 cm por cara.
-2026-12-09 - PASO 97: Lienzo y archivo de diseño del oficio de liberación (base del docx).
-2026-12-09 - PASO 98: Mini-paint para diseñar el oficio de liberación (mover, agrandar, rotar, membrete).
-2026-12-09 - PASO 99: Formulario y vista previa del oficio de liberación (No. manual, departamento y horario libres).
-2026-12-09 - PASO 100: Opción "Oficio de liberación" en Gestión (solo para estudiantes FINALIZADOS).
-2026-12-09 - FIX: En Reportes, el desplegable muestra nombre, tipo y folio para distinguir los 2 servicios de un mismo alumno.
-2026-12-09 - PASO 101: Motor para importar un respaldo (sisas.db) de otra PC sin borrar la base principal.
-2026-12-09 - PASO 103: El importador copia los días que faltan a los alumnos que ya estaban (y recalcula sus horas); el resumen sale con scroll.
-2026-12-09 - Version 1.0.4: credencial a medida real 7x10 cm, oficio de liberación, importar respaldo de otra PC y fix de Reportes (tipo y folio).
-2026-12-10 - PASO 105: oficio de liberación muestra el tipo completo con su nivel y El/La en minúscula.
-2026-12-10 - PASO 106: diseños de oficios y credencial guardados en Documents\SISAS\disenos, con migración y respaldo.
-2026-12-10 - PASO 107: columna Asistencia en Gestión de Estudiantes, al lado de Estado.
-2026-12-10 - PASO 108: monitor diario de estudiantes activos (entradas de hoy y en curso) en el menú Gestión.
-2026-12-10 - PASO 109: Gestión, Reportes, Instituciones, Auditoría y Administradores abren maximizadas.
-2026-12-10 - PASO 110: ventana de Respaldo rediseñada en 3 secciones numeradas con botones de ancho completo.
-2026-12-10 - PASO 111: menú Cortar/Copiar/Pegar con clic derecho en todos los campos de texto (portapapeles del sistema).
-2026-12-10 - PASO 112: oficio de liberación con el texto del docx corregido (negritas, matrícula solo el número) y párrafo de presentación del proyecto manual.
-2026-12-10 - Version 1.0.5: oficio de liberación con texto nuevo y párrafo manual, portapapeles global, respaldo rediseñado, ventanas en pantalla completa, monitor de activos hoy, columna Asistencia y diseños persistentes.
-2026-12-14 - PASO 113: los diseños viven en disenos/ junto a datos/ (ya no en Documents, que dependía del usuario de Windows) y el diseñador guarda solo al cerrarse.
-2026-12-14 - PASO 114: oficio de liberación sin "de la [NIVEL],", [ESPECIALIDAD] en negrita, tipo sin nivel, "como parte de su preparación profesional" y párrafo del proyecto sin negrita.
-2026-12-14 - PASO 114: oficio de liberación sin "de la [NIVEL],", [ESPECIALIDAD] en negrita, tipo sin nivel, "como parte de su preparación profesional" y párrafo del proyecto sin negrita.
-2026-12-14 - PASO 115: kiosco en pantalla completa, escaneo en hilo de fondo con cola y SQLite en modo WAL; la ventana ya no se congela al registrar.
-2026-12-14 - PASO 116: en Reportes el desplegable muestra tipo, nivel y folio sin cortarse, línea de información del alumno sobre la tabla y la tabla se limpia al cambiar de folio.
-2026-12-14 - PASO 117: el monitor de estudiantes activos muestra todos los movimientos de hoy con hora de salida y estado (En curso / Ya salió / Ajuste).
-2026-12-14 - PASO 118: doble clic en un renglón de Auditoría abre la ventana de detalle completo con Aceptar/Cerrar; columna Detalle más ancha.
-2026-12-14 - PASO 119: el escudo de SISAS es el icono de todas las ventanas y de la barra de tareas.
-2026-12-14 - PASO 120: los diseñadores de oficio de aceptación, oficio de liberación y credencial muestran borde de hoja, márgenes y guías de alineación con pegado al arrastrar.
-2026-12-14 - PASO 121: deshacer (Ctrl+Z), rehacer (Ctrl+Y) y restablecer diseño de fábrica en los tres diseñadores.
-2026-12-14 - PASO 122: la hoja de reporte ya no imprime "null" en CURP ni escuela cuando el dato no se capturó.
-2026-12-14 - PASO 123: Ayuda reescrita con todas las funciones actuales (kiosco, oficios, credencial, diseñadores, respaldo e importador).
-2026-12-14 - PASO 124: duplicar bloque (Ctrl+D) y capas Al frente/Atrás en los tres diseñadores.
-2026-12-14 - PASO 125: flechas del teclado mueven el bloque seleccionado (1 px, Shift 10 px) en los tres diseñadores.
-2026-12-14 - PASO 126: zoom 50%-200% y barra de herramientas con desplazamiento horizontal en los tres diseñadores; Ayuda con duplicar, capas, flechas y zoom.
-2026-12-14 - PASO 127: la barra de herramientas de los diseñadores ya no corta los botones.
-2026-12-14 - PASO 128: cinta de herramientas estilo Word (Archivo, Editar, Bloque, Texto, Vista) en los tres diseñadores.
-2026-12-14 - PASO 129: todas las tablas con filas alternadas blanco/azul claro estilo Excel y encabezado azul.
-2026-12-14 - Version 1.0.6: diseños en disenos/ con guardado al cerrar, oficio de liberación corregido, kiosco maximizado sin congelamientos, Reportes y monitor claros, detalle de Auditoría, icono del escudo, hoja sin CURP null, Ayuda actualizada, diseñadores con guías, deshacer/rehacer, restablecer, capas, duplicar, flechas, zoom, cinta estilo Word y tablas estilo Excel.
-2026-12-15 - PASO 131: oficio de liberación con etiqueta carrera/especialidad y matrícula/control en todas las PCs; departamento y horario se recuerdan.
-2026-12-15 - Version 1.0.7: oficio de liberación con etiquetas completas en todas las PCs y departamento/horario recordados-2026-12-16 - PASO 132: menús en orden de proceso (Gestión, Asistencia, Reportes, Diseños, Administración, Ayuda, Salir) y panel principal con encabezado, escudo y barra de estado estilo SIOSAD.
-2026-12-16 - PASO 133: una sola ventana por módulo; si está minimizada, el menú la restaura en vez de duplicarla.
-2026-12-16 - PASO 134: formulario Nuevo/Editar en cajas con marco y dos columnas, estilo Inscripción SIOSAD.
-2026-12-16 - PASO 135: criterios de búsqueda en Gestión (nombre/CURP, nivel, tipo, estado y conteo), estilo Consulta Integral SIOSAD.
2026-12-16 - Version 1.0.8: panel y menús en orden estilo SIOSAD, una ventana por módulo, formulario en cajas y criterios de búsqueda.

## Creador

Desarrollado por **Roberto Smith Hernandez Ramirez**,
proyecto, Quintana Roo, México, 2026.
