package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import java.awt.Color; // Colores del tema.
import java.awt.Font; // Fuentes del tema.
import javax.swing.UIManager; // Ajustes globales de la interfaz.
import javax.swing.plaf.FontUIResource; // Fuente válida para UIManager.

/**
 * TemaSISAS: tema claro cálido de alto contraste para que el programa se lea
 * sin forzar la vista (letra más grande, fondo crema en vez de blanco puro,
 * tablas con filas más altas, colores del escudo de la Dirección).
 * Se aplica UNA sola vez en Main, DESPUÉS del LookAndFeel del sistema y
 * ANTES de abrir cualquier ventana, y cubre todas las ventanas a la vez.
 * NO toca el reporte (la hoja oficial se dibuja blanca a mano, es papel)
 * ni el Acerca de (ese cuadro pone sus propios colores).
 * OJO (PASO 74, corrección): a los botones NO se les pone fondo azul marino
 * aquí, porque el tema de Windows IGNORA el fondo del botón pero SÍ aplica
 * el color de la letra: letra blanca sobre botón gris claro = texto
 * invisible (pasó en el login). Los botones quedan con su fondo nativo
 * de Windows y letra casi negra en negrita, siempre visible.
 * CONEXIONES:
 * - Es llamado desde com.seq.sisas.app.Main, paso 2b.
 */
public class TemaSISAS { // Utilidad de tema, sin instancia.

    // ====== COLORES DEL TEMA (crema + azul marino del escudo) ======
    private static final Color FONDO_CREMA = new Color(250, 246, 239); // Crema suave, baja el brillo del blanco puro.
    private static final Color TEXTO = new Color(26, 26, 26); // Casi negro, máximo contraste.
    private static final Color AZUL_MARINO = new Color(8, 30, 93); // Azul del escudo.
    private static final Color BLANCO = Color.WHITE; // Blanco para campos y tablas.
    private static final Color GRIS_LINEA = new Color(210, 205, 195); // Líneas de la tabla.
    private static final Color AZUL_ENCABEZADO = new Color(180, 198, 231); // Encabezado de tabla, azul Excel.
    // ================================================================

    // Aplica el tema a toda la interfaz. Llamar una sola vez al arrancar.
    public static void aplicar() { // Sin instancia, solo ajustes globales.
        Font fuente = new FontUIResource("Segoe UI", Font.PLAIN, 15); // Letra base más grande.
        Font fuenteNegrita = new FontUIResource("Segoe UI", Font.BOLD, 15); // Negrita para títulos y botones.

        UIManager.put("Label.font", fuente); // Etiquetas más grandes.
        UIManager.put("Label.foreground", TEXTO); // Texto casi negro.
        UIManager.put("Panel.background", FONDO_CREMA); // Fondo crema de ventanas y paneles.

        UIManager.put("Button.font", fuenteNegrita); // Botones en negrita.
        // Sin Button.background ni letra blanca: Windows ignora el fondo del
        // botón pero aplica el color de letra, y la letra blanca se pierde.
        UIManager.put("Button.foreground", TEXTO); // Letra casi negra, siempre visible.

        UIManager.put("TextField.font", fuente); // Campos de texto más grandes.
        UIManager.put("TextField.background", BLANCO); // Campos blancos sobre crema.
        UIManager.put("TextField.foreground", TEXTO); // Texto casi negro.
        UIManager.put("TextArea.font", fuente); // Áreas de texto (Ayuda) más grandes.
        UIManager.put("TextArea.background", BLANCO); // Áreas blancas sobre crema.
        UIManager.put("TextArea.foreground", TEXTO); // Texto casi negro.

        UIManager.put("ComboBox.font", fuente); // Listas desplegables más grandes.
        UIManager.put("ComboBox.background", BLANCO); // Listas blancas.
        UIManager.put("ComboBox.foreground", TEXTO); // Texto casi negro.

        UIManager.put("Table.font", fuente); // Tablas con letra más grande.
        UIManager.put("Table.background", BLANCO); // Tablas blancas.
        UIManager.put("Table.foreground", TEXTO); // Texto casi negro.
        UIManager.put("Table.rowHeight", 28); // Filas más altas, se leen sin apretarse.
        UIManager.put("Table.selectionBackground", AZUL_MARINO); // Fila elegida azul marino.
        UIManager.put("Table.selectionForeground", BLANCO); // Letra blanca en la fila elegida.
        UIManager.put("Table.gridColor", GRIS_LINEA); // Líneas suaves de la tabla.
        UIManager.put("TableHeader.font", fuenteNegrita); // Encabezados en negrita.
        UIManager.put("TableHeader.background", AZUL_ENCABEZADO); // Encabezados azul claro.
        UIManager.put("TableHeader.foreground", AZUL_MARINO); // Encabezados azul marino.

        UIManager.put("Menu.font", fuente); // Menús más grandes.
        UIManager.put("MenuBar.background", FONDO_CREMA); // Barra de menús crema.
        UIManager.put("MenuItem.font", fuente); // Opciones de menú más grandes.
        UIManager.put("CheckBox.font", fuente); // Casillas más grandes.
        UIManager.put("CheckBox.background", FONDO_CREMA); // Casillas sobre crema.
        UIManager.put("RadioButton.font", fuente); // Botones de opción más grandes.
        UIManager.put("RadioButton.background", FONDO_CREMA); // Opciones sobre crema.

        UIManager.put("OptionPane.background", FONDO_CREMA); // Avisos con fondo crema.
        UIManager.put("OptionPane.messageFont", fuente); // Mensajes de aviso más grandes.
        UIManager.put("OptionPane.messageForeground", TEXTO); // Mensajes casi negros.

        UIManager.put("TitledBorder.font", fuenteNegrita); // Títulos de sección en negrita.
        UIManager.put("TitledBorder.titleColor", AZUL_MARINO); // Títulos azul marino.
        UIManager.put("ScrollPane.background", FONDO_CREMA); // Fondo crema detrás de las barras.
        UIManager.put("TabbedPane.font", fuente); // Pestañas más grandes.
        UIManager.put("List.font", fuente); // Listas más grandes.
    } // Fin de aplicar.
} // Fin de la clase TemaSISAS.
