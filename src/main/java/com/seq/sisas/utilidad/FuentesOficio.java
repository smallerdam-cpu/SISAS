package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import java.awt.Font; // Fuente de texto.
import java.awt.FontFormatException; // Error de formato de fuente.
import java.io.IOException; // Error de lectura.
import java.io.InputStream; // Lectura del recurso.

/**
 * FuentesOficio: carga Montserrat desde los recursos del programa.
 * CONEXIONES:
 * - Es usada por el lienzo del oficio de aceptación.
 * - Si los archivos no están, usa SansSerif para que el programa nunca se rompa.
 */
public class FuentesOficio { // Clase utilitaria estática.

    // Rutas de las fuentes dentro del jar (src/main/resources/fuentes/).
    private static final String RUTA_REGULAR = "/fuentes/Montserrat-Regular.ttf"; // Fuente normal.
    private static final String RUTA_BOLD = "/fuentes/Montserrat-Bold.ttf"; // Fuente negrita.

    private static Font regular = null; // Caché de la fuente normal.
    private static Font bold = null; // Caché de la fuente negrita.

    // Devuelve Montserrat normal en el tamaño pedido (o SansSerif si falta el archivo).
    public static Font regular(float tamano) { // Tamaño en puntos.
        if (regular == null) { regular = cargar(RUTA_REGULAR); } // Carga una sola vez.
        return regular.deriveFont(tamano); // Ajusta el tamaño.
    } // Fin de regular.

    // Devuelve Montserrat negrita en el tamaño pedido (o SansSerif negrita si falta el archivo).
    public static Font bold(float tamano) { // Tamaño en puntos.
        if (bold == null) { bold = cargar(RUTA_BOLD); } // Carga una sola vez.
        return bold.deriveFont(Font.BOLD, tamano); // Ajusta estilo y tamaño.
    } // Fin de bold.

    // Carga un TTF desde los recursos; si falla, devuelve SansSerif normal.
    private static Font cargar(String ruta) { // Ruta dentro del jar.
        try (InputStream in = FuentesOficio.class.getResourceAsStream(ruta)) { // Abre el recurso.
            if (in == null) { return new Font("SansSerif", Font.PLAIN, 12); } // No existe: respaldo.
            return Font.createFont(Font.TRUETYPE_FONT, in); // Crea la fuente del archivo.
        } catch (FontFormatException | IOException ex) { // Archivo roto o ilegible...
            return new Font("SansSerif", Font.PLAIN, 12); // ...respaldo para no romper el programa.
        } // Fin del catch.
    } // Fin de cargar.
} // Fin de la clase FuentesOficio.