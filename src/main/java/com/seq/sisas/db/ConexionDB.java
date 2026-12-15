package com.seq.sisas.db; // Paquete de acceso a datos del sistema SISAS.

import java.io.File; // Para crear la carpeta "datos" si no existe.
import java.sql.Connection; // Representa la conexión activa con la base de datos.
import java.sql.DriverManager; // Fábrica de conexiones JDBC.
import java.sql.SQLException; // Para capturar errores de base de datos.
import java.sql.Statement; // Para ejecutar los PRAGMA de rendimiento.

/**
 * ConexionDB: administra la conexión con la base de datos local SQLite.
 * CONEXIONES:
 * - Es usada por com.seq.sisas.db.InicializadorSistema (creación de tablas).
 * - Es usada por com.seq.sisas.repositorio.* (DAOs).
 * - No depende de ninguna otra clase del sistema.
 *
 * PASO 115: cada conexión activa WAL + synchronous=NORMAL + busy_timeout.
 * En el disco lento de la oficina eso evita los congelamientos al registrar:
 * las escrituras van a un archivo secuencial (sisas.db-wal) sin esperar al
 * disco en cada escaneo, y si la BD está ocupada espera en vez de fallar.
 * El respaldo copia toda la carpeta datos/, así que el .db-wal va incluido;
 * no se debe borrar a mano con el programa abierto.
 */
public class ConexionDB { // Clase utilitaria de conexión.

    // Ruta del archivo de base de datos: carpeta "datos" dentro del proyecto.
    private static final String RUTA_DB = "datos/sisas.db"; // Constante: ubicación única de la BD.

    // Método estático que entrega una conexión lista para usarse.
    public static Connection conectar() throws SQLException { // Lanza SQLException al llamador si falla.

        // Objeto File apuntando a la carpeta contenedora de la BD.
        File carpeta = new File("datos"); // Carpeta "datos" del proyecto.

        // Si la carpeta no existe, la crea para evitar errores de escritura.
        if (!carpeta.exists()) { // Comprueba existencia de la carpeta.
            carpeta.mkdirs(); // Crea "datos" (y carpetas padre si faltaran).
        } // Fin de creación de carpeta.

        // Abre la conexión JDBC contra el archivo SQLite (si no existe, lo crea).
        Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + RUTA_DB); // Conexión nueva.
        try (Statement st = conexion.createStatement()) { // Ajustes de rendimiento de esta conexión.
            st.execute("PRAGMA journal_mode=WAL"); // Escrituras secuenciales rápidas, lectores sin bloqueo.
            st.execute("PRAGMA synchronous=NORMAL"); // Seguro con WAL y mucho más rápido en disco lento.
            st.execute("PRAGMA busy_timeout=5000"); // Si la BD está ocupada, espera hasta 5 s en vez de fallar.
        } // Fin de los PRAGMA.
        return conexion; // Devuelve la conexión lista.
    } // Fin del método conectar.
} // Fin de la clase ConexionDB.
