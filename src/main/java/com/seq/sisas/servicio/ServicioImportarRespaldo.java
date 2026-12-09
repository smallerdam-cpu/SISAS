package com.seq.sisas.servicio; // Paquete de lógica de negocio.

import com.seq.sisas.db.ConexionDB; // Conexión a la base principal.
import com.seq.sisas.utilidad.GeneradorCodigo; // Generador de tokens de 8 caracteres.
import com.seq.sisas.utilidad.GeneradorQR; // Generador de imágenes QR.
import java.io.File; // Archivos de respaldo y fotos.
import java.nio.file.Files; // Copia de archivos moderna.
import java.nio.file.Paths; // Rutas de archivo.
import java.nio.file.StandardCopyOption; // Opción para reemplazar archivo existente.
import java.sql.Connection; // Conexión activa con SQLite.
import java.sql.DriverManager; // Conexión directa al respaldo.
import java.sql.PreparedStatement; // Sentencia SQL preparada.
import java.sql.ResultSet; // Resultado de consultas SELECT.
import java.sql.SQLException; // Errores de BD.
import java.sql.Statement; // Sentencia SQL simple.
import java.time.LocalDateTime; // Fecha y hora actual del sistema.
import java.time.format.DateTimeFormatter; // Formato legible de fecha/hora.
import java.util.ArrayList; // Listas en memoria.
import java.util.HashMap; // Mapa de ids viejos a nuevos.
import java.util.HashSet; // Conjunto de columnas.
import java.util.List; // Listas.
import java.util.Map; // Mapa.
import java.util.Set; // Conjunto.

/**
 * ServicioImportarRespaldo: trae a la base principal los alumnos y sus
 * movimientos de un respaldo (sisas.db) de otra PC, sin borrar ni
 * reemplazar nada de lo que ya está en la principal.
 * CONEXIONES:
 * - Lee con JDBC directo el sisas.db de la carpeta de respaldo elegida.
 * - Escribe en la base principal con com.seq.sisas.db.ConexionDB.
 * - Copia las fotos desde datos/fotos del respaldo a datos/fotos local.
 * - Regenera el QR de cada alumno importado.
 */
public class ServicioImportarRespaldo { // Importador de respaldos de otras PCs.

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // Patrón fijo.

    // Columnas de estudiantes que siempre se copian (existen desde V1).
    private static final String[] COLUMNAS_ESTUDIANTE = { "nombre_completo", "escuela", "contacto",
            "fecha_ingreso", "horas_requeridas", "horas_acumuladas", "codigo_unico", "estado", "curp",
            "fecha_nacimiento", "direccion", "foto", "institucion_id", "nivel", "tipo_servicio", "matricula",
            "especialidad", "fecha_fin", "genero", "estado_civil" }; // Todas las columnas actuales.

    // Resultado del importado: conteos y nombres omitidos para mostrar al usuario.
    public static class Resultado { // Resumen del importado.
        public int institucionesCreadas; // Planteles nuevos en la principal.
        public int estudiantesImportados; // Alumnos nuevos en la principal.
        public int estudiantesOmitidos; // Alumnos que ya estaban (no se duplicaron).
        public int asistenciasImportadas; // Movimientos copiados.
        public int fotosCopiadas; // Fotos copiadas.
        public List<String> omitidos = new ArrayList<>(); // Nombres omitidos con su tipo.
        public List<String> errores = new ArrayList<>(); // Problemas por alumno (no frenan el resto).

        // Texto legible del resultado para mostrar en un diálogo.
        public String resumen() { // Resumen.
            String texto = "Importado terminado:\n"
                    + "- Alumnos nuevos: " + estudiantesImportados + "\n"
                    + "- Alumnos que ya estaban (omitidos): " + estudiantesOmitidos + "\n"
                    + "- Movimientos copiados: " + asistenciasImportadas + "\n"
                    + "- Planteles nuevos: " + institucionesCreadas + "\n"
                    + "- Fotos copiadas: " + fotosCopiadas; // Conteos.
            if (!omitidos.isEmpty()) { // Si hubo omitidos...
                texto += "\n\nOmitidos (ya estaban en la principal):\n- " + String.join("\n- ", omitidos); // Lista.
            } // Fin de omitidos.
            if (!errores.isEmpty()) { // Si hubo errores...
                texto += "\n\nErrores (esos alumnos NO se importaron):\n- " + String.join("\n- ", errores); // Lista.
            } // Fin de errores.
            return texto; // Devuelve el texto.
        } // Fin de resumen.
    } // Fin de Resultado.

    // Importa un respaldo completo a la base principal (todo o nada por alumno).
    public Resultado importar(File carpetaRespaldo, Integer adminId) throws Exception { // Recibe carpeta y admin.
        File dbOrigen = new File(carpetaRespaldo, "sisas.db"); // Base del respaldo.
        if (!dbOrigen.exists()) { // Si no hay base...
            throw new IllegalArgumentException("La carpeta no contiene sisas.db. No es un respaldo válido de SISAS."); // Rechaza.
        } // Fin de validación.
        File dbPrincipal = new File("datos/sisas.db"); // Base principal.
        if (dbPrincipal.exists()
                && dbOrigen.getCanonicalPath().equals(dbPrincipal.getCanonicalPath())) { // Misma base...
            throw new IllegalArgumentException("Elegiste la carpeta de la base principal. Elige el respaldo de la otra PC."); // Rechaza.
        } // Fin de validación.

        Resultado res = new Resultado(); // Resumen vacío.
        Map<Integer, Integer> mapaInstituciones = new HashMap<>(); // Id viejo de plantel a id nuevo.
        Map<Integer, Integer> mapaEstudiantes = new HashMap<>(); // Id viejo de alumno a id nuevo.

        try (Connection conOrigen = DriverManager.getConnection("jdbc:sqlite:" + dbOrigen.getAbsolutePath()); // Origen.
                Connection conDestino = ConexionDB.conectar()) { // Destino (principal).
            conDestino.setAutoCommit(false); // Una sola transacción: todo o nada.
            try {
                importarInstituciones(conOrigen, conDestino, mapaInstituciones, res); // Planteles primero.
                importarEstudiantes(conOrigen, conDestino, carpetaRespaldo, mapaInstituciones, mapaEstudiantes, res); // Alumnos.
                importarAsistencias(conOrigen, conDestino, mapaEstudiantes, res); // Movimientos de los nuevos.
                registrarAuditoria(conDestino, adminId, res); // Rastro del importado.
                conDestino.commit(); // Guarda todo junto.
            } catch (Exception ex) { // Si algo falla...
                conDestino.rollback(); // ...deshace todo lo importado.
                throw ex; // Propaga el error.
            } // Fin del try de transacción.
        } // Cierra ambas conexiones.
        return res; // Devuelve el resumen.
    } // Fin de importar.

    // Copia los planteles del respaldo que no existen en la principal (por nombre).
    private void importarInstituciones(Connection conOrigen, Connection conDestino,
            Map<Integer, Integer> mapa, Resultado res) throws SQLException { // Recibe conexiones y mapa.
        if (!existeTabla(conOrigen, "instituciones")) { return; } // Respaldo sin planteles: se salta.
        Set<String> colsOrigen = columnas(conOrigen, "instituciones"); // Columnas reales del respaldo.
        String[] cols = { "nombre", "nivel", "activo", "clave_centro_trabajo", "direccion", "codigo_postal",
                "director", "telefono", "correo" }; // Columnas a copiar.
        try (Statement st = conOrigen.createStatement(); // Lee el respaldo.
                ResultSet rs = st.executeQuery("SELECT id, " + unir(cols, colsOrigen)
                        + " FROM instituciones")) { // Solo columnas que existen.
            while (rs.next()) { // Recorre planteles del respaldo.
                int idViejo = rs.getInt("id"); // Id en el respaldo.
                String nombre = rs.getString("nombre"); // Nombre (único).
                Integer idNuevo = buscarInstitucionPorNombre(conDestino, nombre); // ¿Ya está en la principal?
                if (idNuevo != null) { // Ya existe...
                    mapa.put(idViejo, idNuevo); // ...reutiliza su id.
                    continue; // Siguiente plantel.
                } // Fin de ya existe.
                String sql = "INSERT INTO instituciones (nombre, nivel, activo, clave_centro_trabajo, direccion, "
                        + "codigo_postal, director, telefono, correo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"; // Inserción.
                try (PreparedStatement ps = conDestino.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) { // Prepara.
                    ps.setString(1, nombre); // Nombre.
                    ps.setString(2, valor(rs, colsOrigen, "nivel", "MEDIA_SUPERIOR")); // Nivel.
                    ps.setInt(3, valorInt(rs, colsOrigen, "activo", 1)); // Activo.
                    ps.setString(4, valor(rs, colsOrigen, "clave_centro_trabajo", null)); // CCT.
                    ps.setString(5, valor(rs, colsOrigen, "direccion", null)); // Dirección.
                    ps.setString(6, valor(rs, colsOrigen, "codigo_postal", null)); // CP.
                    ps.setString(7, valor(rs, colsOrigen, "director", null)); // Director.
                    ps.setString(8, valor(rs, colsOrigen, "telefono", null)); // Teléfono.
                    ps.setString(9, valor(rs, colsOrigen, "correo", null)); // Correo.
                    ps.executeUpdate(); // Inserta.
                    try (ResultSet keys = ps.getGeneratedKeys()) { // Lee el id nuevo.
                        if (keys.next()) { mapa.put(idViejo, keys.getInt(1)); } // Guarda el mapa.
                    } // Cierra llaves.
                    res.institucionesCreadas++; // Cuenta el plantel nuevo.
                } // Cierra inserción.
            } // Fin del while.
        } // Cierra lectura.
    } // Fin de importarInstituciones.

    // Copia los alumnos del respaldo que no están en la principal (por código,
    // CURP + tipo, o nombre + tipo + ingreso).
    private void importarEstudiantes(Connection conOrigen, Connection conDestino, File carpetaRespaldo,
            Map<Integer, Integer> mapaInst, Map<Integer, Integer> mapaEst, Resultado res) throws Exception { // Recibe datos.
        Set<String> colsOrigen = columnas(conOrigen, "estudiantes"); // Columnas reales del respaldo.
        List<String> colsSelect = new ArrayList<>(); // Columnas a leer.
        for (String c : COLUMNAS_ESTUDIANTE) { // Recorre columnas actuales.
            if (colsOrigen.contains(c)) { colsSelect.add(c); } // Solo las que existen en el respaldo.
        } // Fin del recorrido.
        String sqlLectura = "SELECT id, " + String.join(", ", colsSelect) + " FROM estudiantes ORDER BY id"; // Lectura.
        try (Statement st = conOrigen.createStatement(); // Lee el respaldo.
                ResultSet rs = st.executeQuery(sqlLectura)) { // Ejecuta.
            while (rs.next()) { // Recorre alumnos del respaldo.
                int idViejo = rs.getInt("id"); // Id en el respaldo.
                String nombre = rs.getString("nombre_completo"); // Nombre.
                String tipo = valor(rs, colsOrigen, "tipo_servicio", null); // Tipo.
                String codigo = rs.getString("codigo_unico"); // Código QR.
                String curp = valor(rs, colsOrigen, "curp", null); // CURP.
                String ingreso = rs.getString("fecha_ingreso"); // Fecha de ingreso.
                if (existeEstudiante(conDestino, codigo, curp, tipo, nombre, ingreso)) { // Ya está en la principal...
                    res.estudiantesOmitidos++; // Cuenta el omitido.
                    res.omitidos.add(nombre + " (" + tipoCorto(tipo) + ")"); // Anota quién se omitió.
                    continue; // Siguiente alumno.
                } // Fin de ya existe.
                String codigoNuevo = codigo; // Código a guardar.
                while (existeCodigo(conDestino, codigoNuevo)) { // Si el código choca con otro alumno...
                    codigoNuevo = GeneradorCodigo.generar(); // ...genera uno nuevo.
                } // Fin del while.
                String fotoVieja = valor(rs, colsOrigen, "foto", null); // Foto en el respaldo.
                String fotoNueva = fotoVieja; // Foto a guardar.
                if (fotoVieja != null && !fotoVieja.isEmpty() && !codigoNuevo.equals(codigo)) { // Cambió el código...
                    fotoNueva = codigoNuevo + extension(fotoVieja); // ...la foto se renombra con el código nuevo.
                } // Fin de renombre.
                Integer instVieja = valorIntObj(rs, colsOrigen, "institucion_id"); // Plantel en el respaldo.
                Integer instNueva = instVieja == null ? null : mapaInst.get(instVieja); // Plantel en la principal.
                String sql = "INSERT INTO estudiantes (nombre_completo, escuela, contacto, fecha_ingreso, "
                        + "horas_requeridas, horas_acumuladas, codigo_unico, estado, curp, fecha_nacimiento, "
                        + "direccion, foto, institucion_id, nivel, tipo_servicio, matricula, especialidad, "
                        + "fecha_fin, genero, estado_civil) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"; // Inserción.
                try (PreparedStatement ps = conDestino.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) { // Prepara.
                    ps.setString(1, nombre); // Nombre.
                    ps.setString(2, rs.getString("escuela")); // Escuela.
                    ps.setString(3, rs.getString("contacto")); // Contacto.
                    ps.setString(4, ingreso); // Ingreso.
                    ps.setInt(5, rs.getInt("horas_requeridas")); // Horas requeridas.
                    ps.setDouble(6, rs.getDouble("horas_acumuladas")); // Horas acumuladas.
                    ps.setString(7, codigoNuevo); // Código (nuevo si chocó).
                    ps.setString(8, rs.getString("estado")); // Estado.
                    ps.setString(9, curp); // CURP.
                    ps.setString(10, valor(rs, colsOrigen, "fecha_nacimiento", null)); // Fecha nacimiento.
                    ps.setString(11, valor(rs, colsOrigen, "direccion", null)); // Dirección.
                    ps.setString(12, fotoNueva); // Foto.
                    if (instNueva == null) { ps.setNull(13, java.sql.Types.INTEGER); } // Sin plantel.
                    else { ps.setInt(13, instNueva); } // Plantel mapeado.
                    ps.setString(14, valor(rs, colsOrigen, "nivel", null)); // Nivel.
                    ps.setString(15, tipo); // Tipo.
                    ps.setString(16, valor(rs, colsOrigen, "matricula", null)); // Matrícula.
                    ps.setString(17, valor(rs, colsOrigen, "especialidad", null)); // Especialidad.
                    ps.setString(18, valor(rs, colsOrigen, "fecha_fin", null)); // Fecha fin.
                    ps.setString(19, valor(rs, colsOrigen, "genero", null)); // Género.
                    ps.setString(20, valor(rs, colsOrigen, "estado_civil", null)); // Estado civil.
                    ps.executeUpdate(); // Inserta.
                    int idNuevo = -1; // Id nuevo.
                    try (ResultSet keys = ps.getGeneratedKeys()) { // Lee el id nuevo.
                        if (keys.next()) { idNuevo = keys.getInt(1); } // Guarda el id.
                    } // Cierra llaves.
                    mapaEst.put(idViejo, idNuevo); // Mapa viejo a nuevo.
                    res.estudiantesImportados++; // Cuenta el alumno nuevo.
                    copiarFoto(carpetaRespaldo, fotoVieja, fotoNueva, res); // Copia su foto si tiene.
                    try { GeneradorQR.generarImagen(codigoNuevo, "datos/qr"); } // Regenera su QR.
                    catch (Exception ex) { res.errores.add("QR de " + nombre + ": " + ex.getMessage()); } // QR falló (no frena).
                } catch (SQLException ex) { // Si este alumno falla...
                    res.errores.add(nombre + " (" + tipoCorto(tipo) + "): " + ex.getMessage()); // ...se anota y se sigue.
                } // Fin del catch por alumno.
            } // Fin del while.
        } // Cierra lectura.
    } // Fin de importarEstudiantes.

    // Copia los movimientos de los alumnos recién importados (con el id nuevo).
    private void importarAsistencias(Connection conOrigen, Connection conDestino,
            Map<Integer, Integer> mapaEst, Resultado res) throws SQLException { // Recibe conexiones y mapa.
        if (mapaEst.isEmpty() || !existeTabla(conOrigen, "asistencias")) { return; } // Nada que copiar.
        String sqlLectura = "SELECT fecha, hora_entrada, hora_salida, minutos, estado FROM asistencias "
                + "WHERE estudiante_id = ? ORDER BY fecha, id"; // Movimientos del alumno viejo.
        String sqlInsertar = "INSERT INTO asistencias (estudiante_id, fecha, hora_entrada, hora_salida, "
                + "minutos, estado) VALUES (?, ?, ?, ?, ?, ?)"; // Inserción.
        try (PreparedStatement psLeer = conOrigen.prepareStatement(sqlLectura); // Lee el respaldo.
                PreparedStatement psInsertar = conDestino.prepareStatement(sqlInsertar)) { // Escribe la principal.
            for (Map.Entry<Integer, Integer> par : mapaEst.entrySet()) { // Recorre alumnos importados.
                psLeer.setInt(1, par.getKey()); // Id viejo.
                try (ResultSet rs = psLeer.executeQuery()) { // Movimientos de ese alumno.
                    while (rs.next()) { // Recorre movimientos.
                        psInsertar.setInt(1, par.getValue()); // Id nuevo.
                        psInsertar.setString(2, rs.getString("fecha")); // Fecha.
                        psInsertar.setString(3, rs.getString("hora_entrada")); // Entrada.
                        psInsertar.setString(4, rs.getString("hora_salida")); // Salida.
                        psInsertar.setInt(5, rs.getInt("minutos")); // Minutos.
                        psInsertar.setString(6, rs.getString("estado")); // Estado.
                        psInsertar.executeUpdate(); // Inserta.
                        res.asistenciasImportadas++; // Cuenta el movimiento.
                    } // Fin del while.
                } // Cierra movimientos.
            } // Fin del for.
        } // Cierra sentencias.
    } // Fin de importarAsistencias.

    // Copia la foto del alumno desde el respaldo a datos/fotos local.
    private void copiarFoto(File carpetaRespaldo, String fotoVieja, String fotoNueva, Resultado res) { // Recibe nombres.
        if (fotoVieja == null || fotoVieja.isEmpty() || fotoNueva == null) { return; } // Sin foto.
        File origen = new File(new File(carpetaRespaldo, "fotos"), fotoVieja); // Foto en el respaldo.
        if (!origen.exists()) { return; } // El respaldo no trae la foto.
        try { // Intenta copiar.
            File destinoCarpeta = new File("datos/fotos"); // Carpeta local.
            if (!destinoCarpeta.exists()) { destinoCarpeta.mkdirs(); } // La crea si falta.
            Files.copy(origen.toPath(), Paths.get("datos/fotos", fotoNueva),
                    StandardCopyOption.REPLACE_EXISTING); // Copia (reemplaza si ya existe).
            res.fotosCopiadas++; // Cuenta la foto.
        } catch (Exception ex) { // Si la copia falla...
            res.errores.add("Foto " + fotoVieja + ": " + ex.getMessage()); // ...se anota y se sigue.
        } // Fin del catch.
    } // Fin de copiarFoto.

    // Registra el importado en auditoría.
    private void registrarAuditoria(Connection conDestino, Integer adminId, Resultado res) throws SQLException { // Recibe datos.
        String detalle = "Importados " + res.estudiantesImportados + " alumnos, " + res.asistenciasImportadas
                + " movimientos, " + res.institucionesCreadas + " planteles; omitidos " + res.estudiantesOmitidos + "."; // Detalle.
        try (PreparedStatement ps = conDestino.prepareStatement(
                "INSERT INTO auditoria (administrador_id, accion, detalle, fecha_hora) VALUES (?, ?, ?, ?)")) { // Inserta.
            if (adminId == null) { ps.setNull(1, java.sql.Types.INTEGER); } // Sin admin.
            else { ps.setInt(1, adminId); } // Admin responsable.
            ps.setString(2, "IMPORTAR_RESPALDO"); // Acción.
            ps.setString(3, detalle); // Detalle.
            ps.setString(4, LocalDateTime.now().format(FORMATO)); // Fecha y hora.
            ps.executeUpdate(); // Guarda el rastro.
        } // Cierra inserción.
    } // Fin de registrarAuditoria.

    // ¿El alumno ya está en la principal? (código, CURP + tipo, o nombre + tipo + ingreso).
    private boolean existeEstudiante(Connection con, String codigo, String curp, String tipo, String nombre,
            String ingreso) throws SQLException { // Recibe datos.
        if (codigo != null && existeCodigo(con, codigo)) { return true; } // Mismo código QR.
        if (curp != null && !curp.trim().isEmpty() && tipo != null) { // Con CURP y tipo...
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM estudiantes WHERE curp = ? AND tipo_servicio = ?")) { // Busca CURP + tipo.
                ps.setString(1, curp); // CURP.
                ps.setString(2, tipo); // Tipo.
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) { return true; } } // Encontrado.
            } // Cierra búsqueda.
        } // Fin de CURP + tipo.
        if (nombre != null && tipo != null && ingreso != null) { // Con nombre, tipo e ingreso...
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM estudiantes WHERE nombre_completo = ? AND tipo_servicio = ? AND fecha_ingreso = ?")) { // Busca.
                ps.setString(1, nombre); // Nombre.
                ps.setString(2, tipo); // Tipo.
                ps.setString(3, ingreso); // Ingreso.
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) { return true; } } // Encontrado.
            } // Cierra búsqueda.
        } // Fin de nombre + tipo + ingreso.
        return false; // No está: se importa.
    } // Fin de existeEstudiante.

    // ¿Ya existe ese código único en la principal?
    private boolean existeCodigo(Connection con, String codigo) throws SQLException { // Recibe código.
        if (codigo == null) { return false; } // Sin código.
        try (PreparedStatement ps = con.prepareStatement("SELECT id FROM estudiantes WHERE codigo_unico = ?")) { // Busca.
            ps.setString(1, codigo); // Código.
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); } // True si existe.
        } // Cierra búsqueda.
    } // Fin de existeCodigo.

    // Busca un plantel por nombre en la principal (null si no existe).
    private Integer buscarInstitucionPorNombre(Connection con, String nombre) throws SQLException { // Recibe nombre.
        try (PreparedStatement ps = con.prepareStatement("SELECT id FROM instituciones WHERE nombre = ?")) { // Busca.
            ps.setString(1, nombre); // Nombre.
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt("id") : null; } // Id o null.
        } // Cierra búsqueda.
    } // Fin de buscarInstitucionPorNombre.

    // ¿Existe esa tabla en esa base?
    private boolean existeTabla(Connection con, String tabla) throws SQLException { // Recibe tabla.
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name = ?")) { // Busca en el catálogo.
            ps.setString(1, tabla); // Tabla.
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); } // True si existe.
        } // Cierra búsqueda.
    } // Fin de existeTabla.

    // Columnas reales de una tabla (para respaldos viejos sin alguna columna nueva).
    private Set<String> columnas(Connection con, String tabla) throws SQLException { // Recibe tabla.
        Set<String> cols = new HashSet<>(); // Conjunto vacío.
        try (Statement st = con.createStatement(); // Lee la estructura.
                ResultSet rs = st.executeQuery("PRAGMA table_info(" + tabla + ")")) { // Estructura.
            while (rs.next()) { cols.add(rs.getString("name")); } // Guarda cada columna.
        } // Cierra lectura.
        return cols; // Devuelve el conjunto.
    } // Fin de columnas.

    // Une columnas con su valor o NULL cuando la columna no existe en el respaldo.
    private String unir(String[] cols, Set<String> existentes) { // Recibe columnas.
        List<String> partes = new ArrayList<>(); // Partes del SELECT.
        for (String c : cols) { partes.add(existentes.contains(c) ? c : "NULL AS " + c); } // Columna o NULL.
        return String.join(", ", partes); // Devuelve la lista.
    } // Fin de unir.

    // Valor de texto de una columna (o el valor por defecto si no existe en el respaldo).
    private String valor(ResultSet rs, Set<String> cols, String nombre, String defecto) throws SQLException { // Recibe datos.
        return cols.contains(nombre) ? rs.getString(nombre) : defecto; // Valor o defecto.
    } // Fin de valor.

    // Valor entero de una columna (o el valor por defecto si no existe).
    private int valorInt(ResultSet rs, Set<String> cols, String nombre, int defecto) throws SQLException { // Recibe datos.
        return cols.contains(nombre) ? rs.getInt(nombre) : defecto; // Valor o defecto.
    } // Fin de valorInt.

    // Valor entero como objeto (null si la columna no existe o el valor es null).
    private Integer valorIntObj(ResultSet rs, Set<String> cols, String nombre) throws SQLException { // Recibe datos.
        if (!cols.contains(nombre)) { return null; } // No existe la columna.
        int v = rs.getInt(nombre); // Valor.
        return rs.wasNull() ? null : v; // Null si era null.
    } // Fin de valorIntObj.

    // Extensión de un nombre de archivo (con el punto, o "" si no tiene).
    private String extension(String nombre) { // Recibe nombre.
        int p = nombre.lastIndexOf('.'); // Último punto.
        return p >= 0 ? nombre.substring(p) : ""; // Extensión o vacío.
    } // Fin de extension.

    // Etiqueta corta del tipo (igual que en Gestión de Estudiantes).
    private String tipoCorto(String tipo) { // Convierte tipo a etiqueta corta.
        if ("SERVICIO_SOCIAL".equals(tipo)) { return "Servicio"; } // Servicio social.
        if ("PRACTICAS_PROFESIONALES".equals(tipo)) { return "Práctica"; } // Prácticas profesionales.
        if ("ESTADIA_PROFESIONAL".equals(tipo)) { return "Estadía"; } // Estadía profesional.
        if ("ESTANCIA_PROFESIONAL".equals(tipo)) { return "Estancia"; } // Estancia profesional.
        return tipo == null ? "" : tipo; // Tipo desconocido: lo deja como está.
    } // Fin de tipoCorto.
} // Fin de la clase ServicioImportarRespaldo.
