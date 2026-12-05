package com.seq.sisas.utilidad; // Utilidad de control de ventanas abiertas.

import javax.swing.JOptionPane; // Muestra el aviso de tarea en curso.

/**
 * GestorVentanas: permite una sola ventana de tarea abierta a la vez.
 * Cuando una ventana de trabajo se abre, se registra aquí; si el usuario
 * intenta abrir otra, se le avisa que debe guardar o cerrar la primera.
 * Así el programa no se rompe por dos tareas a la vez sobre el mismo alumno.
 */
public final class GestorVentanas { // Clase de utilidad, no se instancia.

    private static String ventanaAbierta = null; // Nombre de la tarea en curso, o null si no hay.

    private GestorVentanas() { // Constructor privado: nadie crea instancias.
    }

    /**
     * Intenta abrir una ventana de tarea.
     * @param nombre nombre que se muestra en el aviso (ej. "Registro de estudiante").
     * @return true si se puede abrir, false si ya hay otra tarea en curso (ya avisó al usuario).
     */
    public static synchronized boolean intentarAbrir(String nombre) {
        if (ventanaAbierta != null) { // Ya hay una tarea abierta.
            JOptionPane.showMessageDialog(null,
                    "Ya tienes abierta la ventana de " + ventanaAbierta + ".\n"
                    + "Guárdala o ciérrala antes de abrir otra.",
                    "Tarea en curso",
                    JOptionPane.WARNING_MESSAGE); // Aviso sin abrir la segunda ventana.
            return false; // No se abre.
        }
        ventanaAbierta = nombre; // Registra la tarea en curso.
        return true; // Sí se puede abrir.
    }

    /** Libera la tarea cuando la ventana se cierra. */
    public static synchronized void cerrar() {
        ventanaAbierta = null; // Ya no hay tarea en curso.
    }
}