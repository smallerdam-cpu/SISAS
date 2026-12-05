package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import java.awt.Component; // Componente que abre el menú.
import java.awt.Dimension; // Tamaño del menú.
import java.awt.GraphicsConfiguration; // Pantalla donde está el componente.
import java.awt.Insets; // Bordes de la pantalla (barra de Windows).
import java.awt.Point; // Posición en pantalla.
import java.awt.Rectangle; // Área útil de la pantalla.
import java.awt.Toolkit; // Medidas de la pantalla.
import javax.swing.JPopupMenu; // Menú desplegable.

/**
 * MenuUtil: abre un menú desplegable sin que se esconda bajo la barra de Windows.
 * El menú normal de Java usa toda la pantalla (incluida la barra de tareas),
 * así que un menú que se abre hacia abajo desde un botón de abajo se pierde
 * por debajo de la barra. Aquí se mide el área ÚTIL (pantalla menos la barra)
 * y si el menú no cabe abajo, se abre ARRIBA del botón.
 * CONEXIONES:
 * - Es usado por com.seq.sisas.ui.VentanaGestionEstudiantes (menú de 3 puntos),
 *   el único menú desplegable del programa.
 */
public class MenuUtil { // Utilidad de menús, sin instancia.

    // Muestra el menú junto a su botón: abajo si cabe, arriba si no.
    public static void mostrar(JPopupMenu menu, Component invoker) { // Recibe menú y botón.
        Dimension tamMenu = menu.getPreferredSize(); // Alto y ancho del menú.
        Point pos = invoker.getLocationOnScreen(); // Posición del botón en pantalla.

        // Área útil: la pantalla menos la barra de Windows (y cualquier borde).
        GraphicsConfiguration gc = invoker.getGraphicsConfiguration(); // Pantalla del botón.
        Rectangle pantalla = gc.getBounds(); // Pantalla completa.
        Insets bordes = Toolkit.getDefaultToolkit().getScreenInsets(gc); // Barra de Windows y bordes.
        int utilY = pantalla.y + bordes.top; // Arriba útil.
        int utilAlto = pantalla.height - bordes.top - bordes.bottom; // Alto útil.
        int utilX = pantalla.x + bordes.left; // Izquierda útil.
        int utilAncho = pantalla.width - bordes.left - bordes.right; // Ancho útil.

        int x = 0; // Pegado al borde izquierdo del botón.
        int y = invoker.getHeight(); // Abajo del botón, como siempre.
        if (pos.y + y + tamMenu.height > utilY + utilAlto) { // Si no cabe abajo...
            y = -tamMenu.height; // ...se abre ARRIBA del botón.
        } // Fin de ajuste vertical.
        if (pos.x + x + tamMenu.width > utilX + utilAncho) { // Si no cabe a la derecha...
            x = invoker.getWidth() - tamMenu.width; // ...se corre a la izquierda.
        } // Fin de ajuste horizontal.

        menu.show(invoker, x, y); // Muestra el menú ya ajustado.
    } // Fin de mostrar.
} // Fin de la clase MenuUtil.
