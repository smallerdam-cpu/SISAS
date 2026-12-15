package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import com.seq.sisas.modelo.ElementoOficio; // Bloque del diseño.
import java.util.ArrayDeque; // Pilas de deshacer y rehacer.
import java.util.ArrayList; // Copia de la lista de bloques.
import java.util.Deque; // Interfaz de pila.
import java.util.List; // Lista de bloques del diseño.

/**
 * HistorialDiseno: deshacer y rehacer de los diseñadores (mini-paint).
 * CONEXIONES:
 * - Lo usan PanelDisenoOficio, PanelDisenoOficioLiberacion y
 *   PanelDisenoCredencial.
 * - Antes de cada cambio el panel llama registrar() y se guarda una copia
 *   completa del diseño; deshacer() devuelve el diseño anterior y rehacer()
 *   el que se había deshecho. PASO 121.
 */
public class HistorialDiseno { // Historial de un diseñador.

    private static final int MAXIMO = 50; // Pasos que se recuerdan como máximo.

    private final Deque<List<ElementoOficio>> pilaDeshacer = new ArrayDeque<>(); // Diseños anteriores.
    private final Deque<List<ElementoOficio>> pilaRehacer = new ArrayDeque<>(); // Diseños deshechos.

    // Guarda una copia del diseño actual antes de un cambio.
    public void registrar(List<ElementoOficio> actual) { // Antes de cambiar.
        pilaDeshacer.push(copiar(actual)); // Copia a la pila de deshacer.
        while (pilaDeshacer.size() > MAXIMO) { pilaDeshacer.removeLast(); } // Olvida lo más viejo.
        pilaRehacer.clear(); // Un cambio nuevo borra el rehacer.
    } // Fin de registrar.

    // Devuelve el diseño anterior, o null si no hay nada que deshacer.
    public List<ElementoOficio> deshacer(List<ElementoOficio> actual) { // Paso atrás.
        if (pilaDeshacer.isEmpty()) { return null; } // Nada que deshacer.
        pilaRehacer.push(copiar(actual)); // El actual se podrá rehacer.
        return pilaDeshacer.pop(); // Diseño anterior.
    } // Fin de deshacer.

    // Devuelve el diseño que se había deshecho, o null si no hay.
    public List<ElementoOficio> rehacer(List<ElementoOficio> actual) { // Paso adelante.
        if (pilaRehacer.isEmpty()) { return null; } // Nada que rehacer.
        pilaDeshacer.push(copiar(actual)); // El actual se podrá deshacer.
        return pilaRehacer.pop(); // Diseño rehecho.
    } // Fin de rehacer.

    // Dice si hay un cambio que deshacer.
    public boolean puedeDeshacer() { return !pilaDeshacer.isEmpty(); } // Hay paso atrás.

    // Dice si hay un cambio que rehacer.
    public boolean puedeRehacer() { return !pilaRehacer.isEmpty(); } // Hay paso adelante.

    // Copia completa de la lista de bloques (cada bloque nuevo).
    private List<ElementoOficio> copiar(List<ElementoOficio> lista) { // Copia profunda.
        List<ElementoOficio> copia = new ArrayList<>(); // Lista nueva.
        for (ElementoOficio el : lista) { // Cada bloque.
            copia.add(copiarElemento(el)); // Copia de cada bloque.
        } // Fin del recorrido.
        return copia; // Devuelve la copia.
    } // Fin de copiar.

    // Copia un solo bloque con todos sus datos (para duplicar en el diseñador).
    public static ElementoOficio copiarElemento(ElementoOficio el) { // Copia de un bloque.
            ElementoOficio c = new ElementoOficio(); // Bloque nuevo.
            c.setTipo(el.getTipo()); // Tipo.
            c.setTexto(el.getTexto()); // Texto.
            c.setRutaImagen(el.getRutaImagen()); // Ruta de imagen.
            c.setX(el.getX()); // Izquierda.
            c.setY(el.getY()); // Arriba.
            c.setAncho(el.getAncho()); // Ancho.
            c.setAlto(el.getAlto()); // Alto.
            c.setTamano(el.getTamano()); // Tamaño de letra.
            c.setNegrita(el.isNegrita()); // Negrita.
            c.setAlineacion(el.getAlineacion()); // Alineación.
            c.setInterlineado(el.getInterlineado()); // Interlineado.
            c.setRotacion(el.getRotacion()); // Giro.
            c.setFondo(el.isFondo()); // Si es fondo.
            c.setColor(el.getColor()); // Color del texto.
            return c; // Devuelve la copia del bloque.
    } // Fin de copiarElemento.
} // Fin de la clase HistorialDiseno.
