package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import java.io.File; // Manejo de carpetas y archivos.
import java.nio.charset.StandardCharsets; // Codificación UTF-8.
import java.nio.file.Files; // Copia y lectura de archivos.
import java.nio.file.StandardCopyOption; // Reemplazo al copiar.

/**
 * RutasDiseno: carpeta externa donde viven los diseños personalizados
 * (oficio de aceptación, oficio de liberación y credencial) con sus
 * imágenes agregadas y el membrete.
 * CONEXIONES:
 * - La usan DisenoOficioArchivo, DisenoCredencialArchivo y
 *   DisenoOficioLiberacionArchivo para guardar y cargar.
 * - La usan PanelDisenoOficio, PanelDisenoOficioLiberacion y
 *   PanelDisenoCredencial para copiar las imágenes agregadas.
 * - La usa DialogoRespaldo para incluir los diseños en el respaldo.
 * - Vive en Documents\SISAS\disenos, fuera de C:\SISAS, así sobrevive
 *   a las actualizaciones del programa (el instalador solo pisa C:\SISAS).
 * - Al primer uso migra lo que ya estaba en datos/ (diseños, imágenes y
 *   membrete) y reescribe las rutas viejas dentro del archivo copiado.
 *   El archivo viejo en datos/ se conserva como copia de seguridad.
 */
public class RutasDiseno { // Clase utilitaria estática.

    // Nombre de la subcarpeta de diseños dentro de un respaldo.
    public static final String CARPETA_NOMBRE = "disenos"; // Subcarpeta en el respaldo.

    // Carpeta externa completa: C:\Users\<usuario>\Documents\SISAS\disenos.
    public static File carpeta() { // Carpeta externa.
        File carpeta = new File(System.getProperty("user.home") + File.separator + "Documents" + File.separator + "SISAS" + File.separator + "disenos"); // Ruta externa.
        if (!carpeta.exists()) { carpeta.mkdirs(); } // La crea si no existe.
        return carpeta; // Devuelve la carpeta.
    } // Fin de carpeta.

    // Archivo de diseño dentro de la carpeta externa.
    public static File archivo(String nombre) { // Archivo externo.
        return new File(carpeta(), nombre); // Archivo en la carpeta externa.
    } // Fin de archivo.

    // Subcarpeta de imágenes dentro de la carpeta externa ("oficio" o "credencial").
    public static File carpetaImagenes(String sub) { // Subcarpeta.
        File carpeta = new File(carpeta(), sub); // Subcarpeta externa.
        if (!carpeta.exists()) { carpeta.mkdirs(); } // La crea si no existe.
        return carpeta; // Devuelve la subcarpeta.
    } // Fin de carpetaImagenes.

    // Membrete personalizado dentro de la carpeta externa.
    public static File membrete() { // Membrete externo.
        return new File(carpeta(), "oficio_membrete.png"); // Membrete externo.
    } // Fin de membrete.

    // Membrete viejo en datos/ (compatibilidad con diseños anteriores).
    public static File membreteViejo() { // Membrete viejo.
        return new File("datos/oficio_membrete.png"); // Membrete en datos/.
    } // Fin de membreteViejo.

    // Ruta para guardar dentro de los .properties (con / para que no se escape).
    public static String rutaTexto(File archivo) { // Ruta con diagonales.
        return archivo.getPath().replace('\\', '/'); // Diagonales simples.
    } // Fin de rutaTexto.

    // Migra un diseño desde datos/ a la carpeta externa, una sola vez.
    // Copia el .properties (reescribiendo las rutas viejas de imágenes),
    // las imágenes de su subcarpeta y el membrete. Si ya existe afuera,
    // no hace nada. Si algo falla, no rompe: se sigue usando datos/.
    public static void migrar(String nombreProperties, String subImagenes) { // Migración única.
        try { // Intenta migrar.
            File destino = archivo(nombreProperties); // Archivo externo.
            if (destino.exists()) { return; } // Ya migrado: no hace nada.
            File origen = new File("datos", nombreProperties); // Archivo viejo.
            if (!origen.exists()) { return; } // No hay nada que migrar.
            String texto = new String(Files.readAllBytes(origen.toPath()), StandardCharsets.UTF_8); // Lee el diseño viejo.
            texto = texto.replace("datos/oficio/", rutaTexto(carpetaImagenes("oficio")) + "/"); // Reescribe imágenes de oficio.
            texto = texto.replace("datos/credencial/", rutaTexto(carpetaImagenes("credencial")) + "/"); // Reescribe imágenes de credencial.
            Files.write(destino.toPath(), texto.getBytes(StandardCharsets.UTF_8)); // Escribe el diseño migrado.
            copiarCarpetaSilencio(new File("datos/oficio"), carpetaImagenes("oficio")); // Copia imágenes de oficio.
            copiarCarpetaSilencio(new File("datos/credencial"), carpetaImagenes("credencial")); // Copia imágenes de credencial.
            if (membreteViejo().exists() && !membrete().exists()) { // Membrete viejo sin migrar...
                Files.copy(membreteViejo().toPath(), membrete().toPath()); // ...lo copia afuera.
            } // Fin de membrete.
        } catch (Exception ex) { // Si algo falla...
            // No rompe: el diseño se sigue leyendo desde datos/.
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
