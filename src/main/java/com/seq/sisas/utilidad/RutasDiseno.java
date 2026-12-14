package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import java.io.File; // Manejo de carpetas y archivos.
import java.io.FileInputStream; // Lectura del diseño viejo.
import java.io.FileOutputStream; // Escritura del diseño migrado.
import java.io.InputStreamReader; // Lectura con codificación UTF-8.
import java.io.OutputStreamWriter; // Escritura con codificación UTF-8.
import java.nio.charset.StandardCharsets; // Codificación UTF-8.
import java.nio.file.Files; // Copia de archivos.
import java.nio.file.StandardCopyOption; // Reemplazo al copiar.
import java.util.Properties; // Clase de Java para archivos clave=valor.

/**
 * RutasDiseno: carpeta donde viven los diseños personalizados
 * (oficio de aceptación, oficio de liberación y credencial) con sus
 * imágenes agregadas y el membrete.
 * CONEXIONES:
 * - La usan DisenoOficioArchivo, DisenoCredencialArchivo y
 *   DisenoOficioLiberacionArchivo para guardar y cargar.
 * - La usan PanelDisenoOficio, PanelDisenoOficioLiberacion y
 *   PanelDisenoCredencial para copiar las imágenes agregadas.
 * - La usa DialogoRespaldo para incluir los diseños en el respaldo.
 * - Vive en disenos/, junto a datos/ en la carpeta del programa
 *   (C:\SISAS\disenos en la oficina). NO va en Documents: esa carpeta
 *   depende del usuario de Windows que abre el programa (normal o
 *   administrador) y los diseños guardados con un usuario no se veían
 *   con el otro (PASO 113). Junto a datos/ sobrevive igual a las
 *   actualizaciones, porque el instalador no borra esas carpetas.
 * - Al primer uso migra lo que ya estaba en Documents\SISAS\disenos
 *   (PASO 106) o en datos/ (antes del PASO 106), reescribiendo las
 *   rutas viejas de imágenes dentro del archivo copiado.
 */
public class RutasDiseno { // Clase utilitaria estática.

    // Nombre de la subcarpeta de diseños dentro de un respaldo.
    public static final String CARPETA_NOMBRE = "disenos"; // Subcarpeta en el respaldo.

    // Carpeta de diseños junto a datos/: disenos/ en la carpeta del programa.
    public static File carpeta() { // Carpeta de diseños.
        File carpeta = new File(CARPETA_NOMBRE); // Relativa, igual que datos/.
        if (!carpeta.exists()) { carpeta.mkdirs(); } // La crea si no existe.
        return carpeta; // Devuelve la carpeta.
    } // Fin de carpeta.

    // Archivo de diseño dentro de la carpeta de diseños.
    public static File archivo(String nombre) { // Archivo de diseño.
        return new File(carpeta(), nombre); // Archivo en disenos/.
    } // Fin de archivo.

    // Subcarpeta de imágenes dentro de disenos/ ("oficio" o "credencial").
    public static File carpetaImagenes(String sub) { // Subcarpeta.
        File carpeta = new File(carpeta(), sub); // Subcarpeta de imágenes.
        if (!carpeta.exists()) { carpeta.mkdirs(); } // La crea si no existe.
        return carpeta; // Devuelve la subcarpeta.
    } // Fin de carpetaImagenes.

    // Membrete personalizado dentro de disenos/.
    public static File membrete() { // Membrete guardado.
        return new File(carpeta(), "oficio_membrete.png"); // Membrete en disenos/.
    } // Fin de membrete.

    // Membrete viejo en datos/ (compatibilidad con diseños anteriores).
    public static File membreteViejo() { // Membrete viejo.
        return new File("datos/oficio_membrete.png"); // Membrete en datos/.
    } // Fin de membreteViejo.

    // Ruta para guardar dentro de los .properties (con / para que no se escape).
    public static String rutaTexto(File archivo) { // Ruta con diagonales.
        return archivo.getPath().replace('\\', '/'); // Diagonales simples.
    } // Fin de rutaTexto.

    // Carpeta vieja de diseños en Documents (PASO 106), solo para migrar.
    private static File carpetaViejaDocuments() { // Carpeta vieja.
        return new File(System.getProperty("user.home") + File.separator + "Documents" + File.separator + "SISAS" + File.separator + "disenos"); // Documents\SISAS\disenos.
    } // Fin de carpetaViejaDocuments.

    // Migra un diseño desde Documents\SISAS\disenos o desde datos/ a disenos/,
    // una sola vez. Copia el .properties reescribiendo las rutas viejas de
    // imágenes, las imágenes de su subcarpeta y el membrete. Si ya existe en
    // disenos/, no hace nada. Si algo falla, no rompe: se usa el diseño base.
    public static void migrar(String nombreProperties, String subImagenes) { // Migración única.
        try { // Intenta migrar.
            File destino = archivo(nombreProperties); // Archivo en disenos/.
            if (destino.exists()) { return; } // Ya migrado: no hace nada.
            File origenDocs = new File(carpetaViejaDocuments(), nombreProperties); // Diseño en Documents.
            File origenDatos = new File("datos", nombreProperties); // Diseño en datos/.
            File origen = origenDocs.exists() ? origenDocs : (origenDatos.exists() ? origenDatos : null); // El que exista.
            if (origen == null) { return; } // No hay nada que migrar.
            Properties p = new Properties(); // Contenedor clave=valor.
            try (InputStreamReader reader = new InputStreamReader(new FileInputStream(origen), StandardCharsets.UTF_8)) { // Lector UTF-8.
                p.load(reader); // Carga el diseño viejo.
            } // Cierra el lector.
            for (String clave : p.stringPropertyNames()) { // Recorre las claves.
                String valor = p.getProperty(clave); // Valor actual.
                String nuevo = valor.replace("datos/oficio/", "disenos/oficio/") // Rutas viejas de datos/.
                        .replace("datos/credencial/", "disenos/credencial/"); // Rutas viejas de datos/.
                nuevo = nuevo.replaceAll("(?i)[a-z]:/.*?SISAS/disenos/", "disenos/"); // Rutas viejas de Documents.
                if (!nuevo.equals(valor)) { p.setProperty(clave, nuevo); } // Guarda la ruta nueva.
            } // Fin del recorrido.
            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8)) { // Escritor UTF-8.
                p.store(writer, "Diseno SISAS - editable desde el programa"); // Escribe el diseño migrado.
            } // Cierra el escritor.
            copiarCarpetaSilencio(new File(origen.getParentFile(), "oficio"), carpetaImagenes("oficio")); // Imágenes de oficio.
            copiarCarpetaSilencio(new File(origen.getParentFile(), "credencial"), carpetaImagenes("credencial")); // Imágenes de credencial.
            copiarCarpetaSilencio(new File("datos/oficio"), carpetaImagenes("oficio")); // Imágenes viejas de oficio.
            copiarCarpetaSilencio(new File("datos/credencial"), carpetaImagenes("credencial")); // Imágenes viejas de credencial.
            File membreteDocs = new File(origen.getParentFile(), "oficio_membrete.png"); // Membrete viejo.
            if (!membrete().exists() && membreteDocs.exists()) { // Membrete sin migrar...
                Files.copy(membreteDocs.toPath(), membrete().toPath()); // ...lo copia a disenos/.
            } // Fin de membrete.
            if (!membrete().exists() && membreteViejo().exists()) { // Membrete en datos/...
                Files.copy(membreteViejo().toPath(), membrete().toPath()); // ...lo copia a disenos/.
            } // Fin de membrete viejo.
        } catch (Exception ex) { // Si algo falla...
            // No rompe: el panel usa el diseño base y al guardar se crea el archivo.
        } // Fin del catch.
    } // Fin de migrar.

    // Copia los archivos de una carpeta a otra; silenciosa si falla o no existe.
    private static void copiarCarpetaSilencio(File origen, File destino) { // Copia silenciosa.
        try { // Intenta copiar.
            if (!origen.exists() || !origen.isDirectory()) { return; } // Nada que copiar.
            if (!destino.exists()) { destino.mkdirs(); } // Crea destino.
            File[] archivos = origen.listFiles(); // Archivos de origen.
            if (archivos == null) { return; } // Carpeta vacía.
            for (File f : archivos) { // Recorre los archivos.
                if (f.isFile()) { Files.copy(f.toPath(), new File(destino, f.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING); } // Copia el archivo.
            } // Fin del recorrido.
        } catch (Exception ex) { // Si algo falla...
            // Silencio: la migración no debe romper el arranque.
        } // Fin del catch.
    } // Fin de copiarCarpetaSilencio.
} // Fin de la clase RutasDiseno.
