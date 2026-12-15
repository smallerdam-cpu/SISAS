package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import com.seq.sisas.modelo.ElementoOficio; // Bloque del diseño.
import java.awt.BasicStroke; // Trazo de guías y bordes.
import java.awt.Color; // Colores de guías y bordes.
import java.awt.Graphics2D; // Dibujo sobre el panel.
import java.util.List; // Lista de bloques del diseño.

/**
 * GuiaAlineacion: borde de la hoja y guías de alineación de los diseñadores.
 * CONEXIONES:
 * - La usan PanelDisenoOficio, PanelDisenoOficioLiberacion y
 *   PanelDisenoCredencial, solo en modo editable (nunca en vista previa ni
 *   en impresión).
 * - Al arrastrar un bloque, ajustar() lo pega (snap) a los bordes y centros
 *   de los demás bloques y a las metas de la hoja (bordes, centro y
 *   márgenes) cuando está a pocos píxeles, y devuelve dónde dibujar las
 *   líneas guía. PASO 120.
 */
public class GuiaAlineacion { // Clase utilitaria de guías.

    private static final int UMBRAL = 6; // Distancia máxima en píxeles para pegarse.
    private static final Color COLOR_GUIA = new Color(230, 0, 140); // Rosa fuerte, se ve sobre todo.
    private static final Color COLOR_BORDE = new Color(110, 110, 110); // Gris del borde de la hoja.
    private static final Color COLOR_MARGEN = new Color(150, 180, 220); // Azul claro de los márgenes.

    // Resultado del ajuste: posición corregida y líneas guía activas.
    public static class Resultado { // Datos para el panel.
        public int x; // Izquierda ajustada del bloque.
        public int y; // Arriba ajustada del bloque.
        public Integer guiaX; // Línea vertical a dibujar (null si ninguna).
        public Integer guiaY; // Línea horizontal a dibujar (null si ninguna).
    } // Fin de Resultado.

    // Pega el bloque movido a la meta más cercana (bloques y hoja) si está cerca.
    public static Resultado ajustar(ElementoOficio movido, List<ElementoOficio> elementos,
            int[] metasX, int[] metasY) { // Ajuste con guías.
        Resultado r = new Resultado(); // Resultado vacío.
        r.x = movido.getX(); // Parte de la posición actual.
        r.y = movido.getY(); // Parte de la posición actual.

        // --- Eje X: izquierda, centro y derecha del bloque contra las metas ---
        int[] anclasX = { movido.getX(), movido.getX() + movido.getAncho() / 2,
                movido.getX() + movido.getAncho() }; // Puntos que se pueden pegar.
        int mejorDeltaX = UMBRAL + 1; // Mejor distancia encontrada (empieza fuera).
        for (int ancla : anclasX) { // Cada punto del bloque.
            for (int meta : metasX) { // Cada meta de la hoja.
                int delta = meta - ancla; // Cuánto falta para pegarse.
                if (Math.abs(delta) <= UMBRAL && Math.abs(delta) < Math.abs(mejorDeltaX)) { // La más cercana...
                    mejorDeltaX = delta; // ...se queda.
                    r.guiaX = meta; // Línea guía en la meta.
                } // Fin de comparación.
            } // Fin de metas de la hoja.
            for (ElementoOficio otro : elementos) { // Cada bloque del diseño.
                if (otro == movido) { continue; } // No contra sí mismo.
                int[] metasOtro = { otro.getX(), otro.getX() + otro.getAncho() / 2,
                        otro.getX() + otro.getAncho() }; // Izquierda, centro y derecha del otro.
                for (int meta : metasOtro) { // Cada punto del otro bloque.
                    int delta = meta - ancla; // Cuánto falta para pegarse.
                    if (Math.abs(delta) <= UMBRAL && Math.abs(delta) < Math.abs(mejorDeltaX)) { // La más cercana...
                        mejorDeltaX = delta; // ...se queda.
                        r.guiaX = meta; // Línea guía en la meta.
                    } // Fin de comparación.
                } // Fin de puntos del otro.
            } // Fin de bloques.
        } // Fin de anclas X.
        if (r.guiaX != null) { r.x = movido.getX() + mejorDeltaX; } // Aplica el pegado en X.

        // --- Eje Y: arriba, centro y abajo del bloque contra las metas ---
        int[] anclasY = { movido.getY(), movido.getY() + movido.getAlto() / 2,
                movido.getY() + movido.getAlto() }; // Puntos que se pueden pegar.
        int mejorDeltaY = UMBRAL + 1; // Mejor distancia encontrada (empieza fuera).
        for (int ancla : anclasY) { // Cada punto del bloque.
            for (int meta : metasY) { // Cada meta de la hoja.
                int delta = meta - ancla; // Cuánto falta para pegarse.
                if (Math.abs(delta) <= UMBRAL && Math.abs(delta) < Math.abs(mejorDeltaY)) { // La más cercana...
                    mejorDeltaY = delta; // ...se queda.
                    r.guiaY = meta; // Línea guía en la meta.
                } // Fin de comparación.
            } // Fin de metas de la hoja.
            for (ElementoOficio otro : elementos) { // Cada bloque del diseño.
                if (otro == movido) { continue; } // No contra sí mismo.
                int[] metasOtro = { otro.getY(), otro.getY() + otro.getAlto() / 2,
                        otro.getY() + otro.getAlto() }; // Arriba, centro y abajo del otro.
                for (int meta : metasOtro) { // Cada punto del otro bloque.
                    int delta = meta - ancla; // Cuánto falta para pegarse.
                    if (Math.abs(delta) <= UMBRAL && Math.abs(delta) < Math.abs(mejorDeltaY)) { // La más cercana...
                        mejorDeltaY = delta; // ...se queda.
                        r.guiaY = meta; // Línea guía en la meta.
                    } // Fin de comparación.
                } // Fin de puntos del otro.
            } // Fin de bloques.
        } // Fin de anclas Y.
        if (r.guiaY != null) { r.y = movido.getY() + mejorDeltaY; } // Aplica el pegado en Y.

        return r; // Devuelve posición ajustada y guías.
    } // Fin de ajustar.

    // Dibuja el borde de la hoja (o de una cara de la credencial).
    public static void dibujarBordeHoja(Graphics2D g2, int x, int y, int ancho, int alto) { // Borde gris.
        g2.setColor(COLOR_BORDE); // Gris visible sobre el membrete.
        g2.setStroke(new BasicStroke(1)); // Línea fina.
        g2.drawRect(x, y, ancho - 1, alto - 1); // Rectángulo del borde.
    } // Fin de dibujarBordeHoja.

    // Dibuja los márgenes de texto como líneas punteadas verticales.
    public static void dibujarMargenes(Graphics2D g2, int[] margenesX, int alto) { // Márgenes del oficio.
        g2.setColor(COLOR_MARGEN); // Azul claro, no estorba.
        g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0,
                new float[] { 6, 6 }, 0)); // Trazo punteado.
        for (int x : margenesX) { // Cada margen.
            g2.drawLine(x, 0, x, alto); // Línea de arriba a abajo.
        } // Fin de márgenes.
        g2.setStroke(new BasicStroke(1)); // Restablece el trazo normal.
    } // Fin de dibujarMargenes.

    // Dibuja las líneas guía activas mientras se arrastra un bloque.
    public static void dibujarGuias(Graphics2D g2, Integer guiaX, Integer guiaY,
            int ancho, int alto) { // Guías de alineación.
        g2.setColor(COLOR_GUIA); // Rosa fuerte.
        g2.setStroke(new BasicStroke(1)); // Línea fina.
        if (guiaX != null) { g2.drawLine(guiaX, 0, guiaX, alto); } // Guía vertical completa.
        if (guiaY != null) { g2.drawLine(0, guiaY, ancho, guiaY); } // Guía horizontal completa.
    } // Fin de dibujarGuias.
} // Fin de la clase GuiaAlineacion.
