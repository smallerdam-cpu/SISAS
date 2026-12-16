package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import java.awt.Frame; // Estados de ventana (minimizada, maximizada).
import java.awt.event.WindowAdapter; // Escucha el cierre de la ventana.
import java.awt.event.WindowEvent; // Evento de ventana.
import java.util.HashMap; // Registro de ventanas abiertas.
import java.util.Map; // Mapa clave -> ventana.
import java.util.function.Supplier; // Creador de la ventana si no existe.
import javax.swing.JFrame; // Ventana del módulo.

/**
 * VentanasUnicas: una sola ventana por módulo, como SIOSAD.
 * CONEXIONES:
 * - Lo usa com.seq.sisas.ui.VentanaPrincipal en cada opción del menú.
 * - Si la ventana ya existe (aunque esté minimizada), la restaura y la
 *   trae al frente en vez de abrir una duplicada. PASO 133.
 */
public class VentanasUnicas { // Registro de ventanas únicas.

    private static final Map<String, JFrame> ABIERTAS = new HashMap<>(); // Ventanas vivas por clave.

    // Muestra la ventana del módulo: la crea si no existe o restaura la que ya está.
    public static void mostrar(String clave, Supplier<JFrame> creador) { // Abrir o restaurar.
        JFrame existente = ABIERTAS.get(clave); // ¿Ya está abierta?
        if (existente != null && existente.isDisplayable()) { // Sí, sigue viva...
            if ((existente.getExtendedState() & Frame.ICONIFIED) != 0) { // ...y minimizada:
                existente.setExtendedState(Frame.MAXIMIZED_BOTH); // la restaura maximizada.
            } // Fin de restauración.
            existente.setVisible(true); // La muestra.
            existente.toFront(); // La trae al frente.
            existente.requestFocus(); // Le da el foco.
            return; // No abre duplicada.
        } // Fin de ventana existente.
        JFrame nueva = creador.get(); // Crea la ventana del módulo.
        ABIERTAS.put(clave, nueva); // La registra.
        nueva.addWindowListener(new WindowAdapter() { // Al cerrarla...
            @Override
            public void windowClosed(WindowEvent e) { // ...se quita del registro.
                ABIERTAS.remove(clave, nueva); // Solo si sigue siendo esta.
            } // Fin de windowClosed.
        }); // Fin del listener.
        nueva.setVisible(true); // La muestra.
    } // Fin de mostrar.
} // Fin de la clase VentanasUnicas.
