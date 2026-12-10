package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import java.awt.AWTEvent; // Máscara de eventos del ratón.
import java.awt.Toolkit; // Portapapeles del sistema y eventos globales.
import java.awt.datatransfer.DataFlavor; // Sabor de texto del portapapeles.
import java.awt.datatransfer.Transferable; // Contenido del portapapeles.
import java.awt.event.MouseEvent; // Evento del ratón.
import javax.swing.JMenuItem; // Opción del menú.
import javax.swing.JPopupMenu; // Menú contextual.
import javax.swing.text.JTextComponent; // Campo de texto.

/**
 * PortapapelesUtil: copiar y pegar global en todos los campos de texto.
 * CONEXIONES:
 * - Se instala una sola vez desde Main (paso 2c), antes de abrir ventanas.
 * - Escucha todos los clics del programa con un AWTEventListener: al hacer
 *   clic derecho sobre cualquier campo de texto (JTextField, JTextArea,
 *   JPasswordField, combo editable, editor de textos del mini-paint...),
 *   muestra un menú con Cortar, Copiar, Pegar y Seleccionar todo.
 * - Usa el portapapeles del sistema (Toolkit), así copiar y pegar funciona
 *   también con aplicaciones externas (Word, Excel, WhatsApp, navegador).
 * - Ctrl+C, Ctrl+V, Ctrl+X y Ctrl+A ya vienen en Swing por defecto y siguen
 *   funcionando; el menú es lo que faltaba.
 */
public class PortapapelesUtil { // Clase utilitaria estática.

    // Instala el menú contextual en todos los campos de texto del programa.
    public static void instalarGlobal() { // Instalación única.
        Toolkit.getDefaultToolkit().addAWTEventListener(evento -> { // Escucha global.
            if (!(evento instanceof MouseEvent)) { return; } // Solo ratón.
            MouseEvent e = (MouseEvent) evento; // Evento del ratón.
            if (!e.isPopupTrigger()) { return; } // Solo clic derecho.
            if (!(e.getSource() instanceof JTextComponent)) { return; } // Solo campos de texto.
            JTextComponent campo = (JTextComponent) e.getSource(); // Campo clicado.
            if (!campo.isEnabled()) { return; } // Campo apagado: no muestra menú.
            mostrarMenu(campo, e); // Muestra el menú en el punto del clic.
        }, AWTEvent.MOUSE_EVENT_MASK); // Solo eventos del ratón.
    } // Fin de instalarGlobal.

    // Arma y muestra el menú contextual en el punto del clic.
    private static void mostrarMenu(JTextComponent campo, MouseEvent e) { // Menú.
        campo.requestFocusInWindow(); // El campo recibe el foco.
        if (campo.getSelectionStart() == campo.getSelectionEnd()) { // Sin selección...
            try { campo.setCaretPosition(campo.viewToModel(e.getPoint())); } catch (Exception ex) { /* Sin caret: no rompe. */ } // ...mueve el cursor al clic.
        } // Fin de posición del cursor.
        boolean haySeleccion = campo.getSelectedText() != null; // Texto seleccionado.
        JPopupMenu menu = new JPopupMenu(); // Menú contextual.
        JMenuItem itemCortar = new JMenuItem("Cortar"); // Cortar.
        itemCortar.setEnabled(haySeleccion && campo.isEditable()); // Solo con selección y editable.
        itemCortar.addActionListener(ev -> campo.cut()); // Corta al portapapeles.
        menu.add(itemCortar); // Agrega cortar.
        JMenuItem itemCopiar = new JMenuItem("Copiar"); // Copiar.
        itemCopiar.setEnabled(haySeleccion); // Solo con selección.
        itemCopiar.addActionListener(ev -> campo.copy()); // Copia al portapapeles.
        menu.add(itemCopiar); // Agrega copiar.
        JMenuItem itemPegar = new JMenuItem("Pegar"); // Pegar.
        itemPegar.setEnabled(campo.isEditable() && hayTextoEnPortapapeles()); // Solo editable y con texto copiado.
        itemPegar.addActionListener(ev -> campo.paste()); // Pega del portapapeles.
        menu.add(itemPegar); // Agrega pegar.
        menu.addSeparator(); // Separador.
        JMenuItem itemTodo = new JMenuItem("Seleccionar todo"); // Seleccionar todo.
        itemTodo.addActionListener(ev -> campo.selectAll()); // Selecciona todo el texto.
        menu.add(itemTodo); // Agrega seleccionar todo.
        menu.show(campo, e.getX(), e.getY()); // Muestra el menú en el clic.
    } // Fin de mostrarMenu.

    // Dice si el portapapeles del sistema trae texto para pegar.
    private static boolean hayTextoEnPortapapeles() { // Revisión del portapapeles.
        try { // Intenta leer el portapapeles.
            Transferable contenido = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null); // Contenido actual.
            return contenido != null && contenido.isDataFlavorSupported(DataFlavor.stringFlavor); // Trae texto.
        } catch (Exception ex) { // Portapapeles ocupado o sin acceso...
            return false; // ...no ofrece pegar.
        } // Fin del catch.
    } // Fin de hayTextoEnPortapapeles.
} // Fin de la clase PortapapelesUtil.
