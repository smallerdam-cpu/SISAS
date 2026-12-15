package com.seq.sisas.app; // Paquete de arranque del sistema SISAS.

import com.seq.sisas.db.InicializadorSistema; // Garantiza que la BD exista.
import com.seq.sisas.ui.VentanaLogin; // Ventana gráfica de autenticación.
import com.seq.sisas.utilidad.TemaSISAS; // Tema claro cálido de alto contraste.
import com.seq.sisas.utilidad.PortapapelesUtil; // Copiar y pegar global.
import com.seq.sisas.utilidad.IconoUtil; // Escudo como icono de todas las ventanas.
import java.sql.SQLException; // Captura errores de base de datos.
import javax.swing.SwingUtilities; // Utilidad para manejar el hilo de interfaz gráfica (EDT).
import javax.swing.JOptionPane; // Muestra el aviso de error sin cerrar el programa.
import javax.swing.UIManager; // Para cambiar el aspecto visual de las ventanas.

/**
 * Main (V1.3): punto de entrada definitivo con Interfaz Gráfica.
 * CONEXIONES:
 * - Ejecuta com.seq.sisas.db.InicializadorSistema para preparar SQLite.
 * - Aplica com.seq.sisas.utilidad.TemaSISAS después del LookAndFeel.
 * - Lanza com.seq.sisas.ui.VentanaLogin en el hilo gráfico de Java.
 */
public class Main { // Clase principal.

    public static void main(String[] args) { // Punto de entrada.

        // 0. Manejador global: si un error inesperado ocurre en cualquier ventana,
        // muestra el aviso y el programa sigue, en vez de cerrarse de golpe.
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread hilo, Throwable error) {
                error.printStackTrace(); // Deja la traza en la consola para diagnosticar.
                JOptionPane.showMessageDialog(null,
                        "Ocurrió un error inesperado, pero el programa sigue abierto.\n"
                        + "Error: " + error.getMessage()
                        + "\n\nSi se repite, anota qué estabas haciendo y avísame.",
                        "Error inesperado",
                        JOptionPane.ERROR_MESSAGE); // Aviso sin cerrar el programa.
            }
        });

        // 1. Preparar la base de datos antes de abrir cualquier ventana.
        try { // Intenta inicializar SQLite.
            InicializadorSistema.inicializar(); // Crea tablas y admin si faltan.
        } catch (SQLException e) { // Si falla la BD, el programa no puede continuar.
            System.out.println("ERROR CRITICO AL INICIAR BD: " + e.getMessage()); // Imprime en consola.
            return; // Aborta la ejecución del programa inmediatamente.
        } // Fin de manejo de error crítico.

        // 2. Configurar el aspecto visual de Windows para que no parezca una app antigua de Java.
        try { // Intenta aplicar el tema nativo del sistema operativo.
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); // Usa los bordes y fuentes de Windows.
        } catch (Exception e) { // Si falla, usa el tema por defecto de Java (no es crítico).
            e.printStackTrace(); // Imprime la traza del error menor.
        } // Fin de configuración visual.

        // 2b. Tema claro cálido de alto contraste (PASO 74): letra más grande y
        // fondo crema para que se lea sin forzar la vista. Va DESPUÉS del LookAndFeel
        // del sistema y ANTES de abrir cualquier ventana, así cubre todas a la vez.
        TemaSISAS.aplicar(); // Aplica fuentes y colores a todas las ventanas.

        // 2c. Portapapeles global (PASO 111): menú de Cortar/Copiar/Pegar con clic
        // derecho en todos los campos de texto, con el portapapeles del sistema.
        PortapapelesUtil.instalarGlobal(); // Activa copiar/pegar en todo el programa.

        // 2d. Icono global (PASO 119): el escudo de SISAS en la barra de título
        // y en la barra de tareas de Windows, en todas las ventanas.
        IconoUtil.instalarGlobal(); // Pone el escudo a cada ventana que abra.

        // 3. Lanzar la interfaz gráfica en el hilo correcto (Event Dispatch Thread).
        // SwingUtilities.invokeLater garantiza que la ventana se construya de forma segura y sin congelamientos.
        SwingUtilities.invokeLater(new Runnable() { // Crea una tarea para el hilo gráfico.
            @Override
            public void run() { // Método que se ejecuta en el hilo de la interfaz.
                VentanaLogin login = new VentanaLogin(); // Instancia la ventana de acceso.
                login.setVisible(true); // La hace visible en pantalla.
            } // Fin del método run.
        }); // Fin de invokeLater.
    } // Fin del método main.
} // Fin de la clase Main.
