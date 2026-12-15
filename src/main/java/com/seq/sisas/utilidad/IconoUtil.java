package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import java.awt.AWTEvent; // Eventos globales de ventana.
import java.awt.Image; // Imagen del escudo.
import java.awt.Toolkit; // Registro de escuchadores globales.
import java.awt.Window; // Ventana que se abre.
import java.awt.event.AWTEventListener; // Escuchador de eventos globales.
import java.awt.event.WindowEvent; // Evento de apertura de ventana.
import java.net.URL; // Ruta del logo dentro del programa.
import javax.swing.ImageIcon; // Carga la imagen del logo.
import javax.swing.JDialog; // Diálogos del sistema.
import javax.swing.JFrame; // Ventanas del sistema.

/**
 * IconoUtil: pone el escudo de SISAS como icono de todas las ventanas.
 * CONEXIONES:
 * - Es instalado una sola vez desde com.seq.sisas.app.Main.
 * - Escucha la apertura de cualquier ventana y le pone el logo oficial
 *   (/imagenes/logo.png), así la barra de título y la barra de tareas de
 *   Windows muestran el escudo y no el icono genérico de Java. PASO 119.
 * - El icono del instalador y del acceso directo se pone al empaquetar,
 *   con jpackage --icon sisas.ico.
 */
public class IconoUtil { // Clase utilitaria de icono global.

    private static Image icono; // Escudo cargado una sola vez.

    // Instala el escuchador global que pone el escudo a cada ventana que abre.
    public static void instalarGlobal() { // Se llama una vez al arrancar.
        URL ruta = IconoUtil.class.getResource("/imagenes/logo.png"); // Logo dentro del programa.
        if (ruta == null) { return; } // Sin logo, las ventanas quedan como están.
        icono = new ImageIcon(ruta).getImage(); // Carga la imagen del escudo.
        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() { // Escucha todas las ventanas.
            @Override
            public void eventDispatched(AWTEvent evento) { // Llega un evento de ventana.
                if (evento.getID() != WindowEvent.WINDOW_OPENED) { return; } // Solo al abrirse.
                Window ventana = ((WindowEvent) evento).getWindow(); // Ventana que se abrió.
                if (ventana instanceof JFrame) { ((JFrame) ventana).setIconImage(icono); } // Ventana principal.
                else if (ventana instanceof JDialog) { ((JDialog) ventana).setIconImage(icono); } // Diálogo.
            } // Fin de eventDispatched.
        }, AWTEvent.WINDOW_EVENT_MASK); // Solo eventos de ventana.
    } // Fin de instalarGlobal.
} // Fin de la clase IconoUtil.
