package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import com.seq.sisas.modelo.ElementoOficio; // Bloque del diseño.
import java.io.File; // Manejo del archivo de diseño.
import java.io.FileInputStream; // Lectura del archivo.
import java.io.FileOutputStream; // Escritura del archivo.
import java.io.InputStreamReader; // Lectura con codificación UTF-8 (acentos).
import java.io.OutputStreamWriter; // Escritura con codificación UTF-8.
import java.nio.charset.StandardCharsets; // Constante de codificación UTF-8.
import java.util.ArrayList; // Lista de elementos.
import java.util.List; // Lista.
import java.util.Properties; // Clase de Java para archivos clave=valor.

/**
 * DisenoOficioLiberacionArchivo: guarda y carga el diseño del oficio de liberación en disco.
 * CONEXIONES:
 * - Es usado por com.seq.sisas.ui.PanelDisenoOficioLiberacion.
 * - El archivo vive en Documents\SISAS\disenos, fuera de la instalación,
 *   así sobrevive a las actualizaciones (ver RutasDiseno).
 * - Si el archivo no existe, el panel usa el diseño base de la plantilla.
 */
public class DisenoOficioLiberacionArchivo { // Clase utilitaria estática.

    // Nombre del archivo en la carpeta externa de diseños.
    private static final String NOMBRE = "oficio_liberacion_diseno.properties"; // Archivo de diseño en disco.

    // Guarda los elementos en el archivo; crea la carpeta si no existe.
    public static void guardar(List<ElementoOficio> elementos) throws Exception { // Lanza Exception si falla I/O.
        Properties p = new Properties(); // Contenedor clave=valor.
        p.setProperty("cantidad", String.valueOf(elementos.size())); // Número de bloques.
        for (int i = 0; i < elementos.size(); i++) { // Recorre los bloques.
            ElementoOficio el = elementos.get(i); // Bloque actual.
            String k = "el." + i + "."; // Prefijo de sus claves.
            p.setProperty(k + "tipo", el.getTipo()); // Tipo.
            p.setProperty(k + "texto", el.getTexto()); // Texto.
            p.setProperty(k + "rutaImagen", el.getRutaImagen()); // Ruta de imagen.
            p.setProperty(k + "x", String.valueOf(el.getX())); // Posición izquierda.
            p.setProperty(k + "y", String.valueOf(el.getY())); // Posición superior.
            p.setProperty(k + "ancho", String.valueOf(el.getAncho())); // Ancho.
            p.setProperty(k + "alto", String.valueOf(el.getAlto())); // Alto.
            p.setProperty(k + "tamano", String.valueOf(el.getTamano())); // Tamaño de fuente.
            p.setProperty(k + "negrita", String.valueOf(el.isNegrita())); // Negrita.
            p.setProperty(k + "alineacion", el.getAlineacion()); // Alineación.
            p.setProperty(k + "interlineado", String.valueOf(el.getInterlineado())); // Interlineado.
            p.setProperty(k + "rotacion", String.valueOf(el.getRotacion())); // Rotación.
            p.setProperty(k + "fondo", String.valueOf(el.isFondo())); // Si es fondo.
            p.setProperty(k + "color", el.getColor() == null ? "NEGRO" : el.getColor()); // Color del texto.
        } // Fin del recorrido.
        File f = RutasDiseno.archivo(NOMBRE); // Archivo destino en la carpeta externa.
        File carpeta = f.getParentFile(); // Carpeta externa de diseños.
        if (carpeta != null && !carpeta.exists()) { carpeta.mkdirs(); } // La crea si no existe.
        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8)) { // Escritor UTF-8.
            p.store(writer, "Diseno Oficio Liberacion SISAS - editable desde el programa"); // Escribe el archivo con comentario.
        } // Cierra el escritor.
    } // Fin de guardar.

    // Carga el diseño guardado; null si no existe o está roto (usa el diseño base).
    public static List<ElementoOficio> cargar() { // Lectura con respaldo.
        RutasDiseno.migrar(NOMBRE, "oficio"); // Migra el diseño viejo de datos/ una sola vez.
        File f = RutasDiseno.archivo(NOMBRE); // Archivo de diseño en la carpeta externa.
        if (!f.exists()) { return null; } // No hay diseño guardado.
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) { // Lector UTF-8.
            Properties p = new Properties(); // Contenedor clave=valor.
            p.load(reader); // Carga las claves guardadas.
            int n = entero(p.getProperty("cantidad", "0"), 0); // Número de bloques.
            List<ElementoOficio> lista = new ArrayList<>(); // Lista vacía.
            for (int i = 0; i < n; i++) { // Recorre los bloques.
                String k = "el." + i + "."; // Prefijo de sus claves.
                ElementoOficio el = new ElementoOficio(); // Bloque vacío.
                el.setTipo(p.getProperty(k + "tipo", "TEXTO")); // Tipo.
                el.setTexto(p.getProperty(k + "texto", "")); // Texto.
                el.setRutaImagen(p.getProperty(k + "rutaImagen", "")); // Ruta de imagen.
                el.setX(entero(p.getProperty(k + "x"), 0)); // Posición izquierda.
                el.setY(entero(p.getProperty(k + "y"), 0)); // Posición superior.
                el.setAncho(entero(p.getProperty(k + "ancho"), 100)); // Ancho.
                el.setAlto(entero(p.getProperty(k + "alto"), 20)); // Alto.
                el.setTamano(entero(p.getProperty(k + "tamano"), 12)); // Tamaño de fuente.
                el.setNegrita(Boolean.parseBoolean(p.getProperty(k + "negrita", "false"))); // Negrita.
                el.setAlineacion(p.getProperty(k + "alineacion", "IZQUIERDA")); // Alineación.
                el.setInterlineado(doble(p.getProperty(k + "interlineado"), 1.0)); // Interlineado.
                el.setRotacion(entero(p.getProperty(k + "rotacion"), 0)); // Rotación.
                el.setFondo(Boolean.parseBoolean(p.getProperty(k + "fondo", "false"))); // Si es fondo.
                el.setColor(p.getProperty(k + "color", "NEGRO")); // Color del texto.
                lista.add(el); // Agrega el bloque.
            } // Fin del recorrido.
            return lista; // Devuelve el diseño.
        } catch (Exception ex) { // Si el archivo está roto...
            return null; // ...usa el diseño base.
        } // Fin del catch.
    } // Fin de cargar.

    // Convierte un texto a entero; si falla, devuelve el valor por defecto.
    private static int entero(String valor, int porDefecto) { // Conversión segura.
        try { return Integer.parseInt(valor); } // Convierte.
        catch (Exception ex) { return porDefecto; } // Valor roto: defecto.
    } // Fin de entero.

    // Convierte un texto a decimal; si falla, devuelve el valor por defecto.
    private static double doble(String valor, double porDefecto) { // Conversión segura.
        try { return Double.parseDouble(valor); } // Convierte.
        catch (Exception ex) { return porDefecto; } // Valor roto: defecto.
    } // Fin de doble.
} // Fin de la clase DisenoOficioLiberacionArchivo.