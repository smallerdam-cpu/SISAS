package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.ElementoOficio; // Bloque del diseño.
import com.seq.sisas.utilidad.RutasDiseno; // Carpeta de diseños.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Dimension; // Medida de la barra de herramientas.
import java.awt.FlowLayout; // Fila de botones.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import java.awt.event.WindowAdapter; // Escucha el cierre de la ventana.
import java.awt.event.WindowEvent; // Evento de cierre.
import java.io.File; // Archivo de imagen.
import javax.swing.JButton; // Botón.
import javax.swing.JComboBox; // Lista desplegable.
import javax.swing.JFileChooser; // Selector de archivos.
import javax.swing.JFrame; // Ventana.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JScrollPane; // Desplazamiento.
import javax.swing.JToggleButton; // Botón de encendido/apagado.
import javax.swing.filechooser.FileNameExtensionFilter; // Filtro de imágenes.

/**
 * VentanaDisenoOficioLiberacion: ventana del diseñador del oficio de liberación.
 * CONEXIONES:
 * - Muestra com.seq.sisas.ui.PanelDisenoOficioLiberacion.
 * - Se abre desde el menú Reportes de com.seq.sisas.ui.VentanaPrincipal.
 */
public class VentanaDisenoOficioLiberacion extends JFrame { // Hereda de JFrame.

    private PanelDisenoOficioLiberacion panel; // Lienzo del oficio.
    private JComboBox<String> cmbAlineacion; // Alineación del texto.
    private JComboBox<String> cmbTamano; // Tamaño de letra.
    private JToggleButton btnNegrita; // Negrita (N).
    private JButton btnDeshacer; // Deshacer (Ctrl+Z).
    private JButton btnRehacer; // Rehacer (Ctrl+Y).
    private JLabel lblZoom; // Porcentaje de acercamiento.

    // Constructor: arma la ventana con la barra y el lienzo.
    public VentanaDisenoOficioLiberacion() { // Sin parámetros.
        setTitle("SISAS - Diseñar Oficio de Liberación"); // Título.
        setSize(780, 1000); // Tamaño de la ventana.
        setLocationRelativeTo(null); // Centra en pantalla.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana.
        panel = new PanelDisenoOficioLiberacion(); // Crea el lienzo.

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT)); // Fila de botones.
        JButton btnAgregar = new JButton("Agregar imagen"); // Botón agregar.
        JButton btnRotar = new JButton("Rotar"); // Botón rotar.
        JButton btnEliminar = new JButton("Eliminar"); // Botón eliminar.
        JButton btnMembrete = new JButton("Cambiar membrete"); // Botón membrete.
        JButton btnGuardar = new JButton("Guardar diseño"); // Botón guardar.
        barra.add(btnAgregar); // Agrega agregar.
        barra.add(btnRotar); // Agrega rotar.
        barra.add(btnEliminar); // Agrega eliminar.
        barra.add(btnMembrete); // Agrega membrete.
        barra.add(btnGuardar); // Agrega guardar.
        btnDeshacer = new JButton("Deshacer"); // Botón deshacer.
        btnDeshacer.setToolTipText("Deshacer el último cambio (Ctrl+Z)"); // Ayuda del botón.
        btnRehacer = new JButton("Rehacer"); // Botón rehacer.
        btnRehacer.setToolTipText("Rehacer el cambio deshecho (Ctrl+Y)"); // Ayuda del botón.
        JButton btnRestablecer = new JButton("Restablecer"); // Botón diseño de fábrica.
        btnRestablecer.setToolTipText("Volver al diseño de fábrica (se puede deshacer)"); // Ayuda del botón.
        barra.add(btnDeshacer); // Agrega deshacer.
        barra.add(btnRehacer); // Agrega rehacer.
        barra.add(btnRestablecer); // Agrega restablecer.
        JButton btnDuplicar = new JButton("Duplicar"); // Botón duplicar bloque.
        btnDuplicar.setToolTipText("Duplicar el bloque seleccionado (Ctrl+D)"); // Ayuda del botón.
        JButton btnFrente = new JButton("Al frente"); // Botón capa superior.
        btnFrente.setToolTipText("Traer el bloque seleccionado al frente de todos"); // Ayuda del botón.
        JButton btnAtras = new JButton("Atrás"); // Botón capa inferior.
        btnAtras.setToolTipText("Enviar el bloque seleccionado atrás de todos"); // Ayuda del botón.
        barra.add(btnDuplicar); // Agrega duplicar.
        barra.add(btnFrente); // Agrega al frente.
        barra.add(btnAtras); // Agrega atrás.
        JButton btnZoomMenos = new JButton("Zoom -"); // Botón alejar.
        btnZoomMenos.setToolTipText("Alejar la hoja"); // Ayuda del botón.
        lblZoom = new JLabel("100%"); // Porcentaje actual.
        JButton btnZoomMas = new JButton("Zoom +"); // Botón acercar.
        btnZoomMas.setToolTipText("Acercar la hoja"); // Ayuda del botón.
        barra.add(btnZoomMenos); // Agrega zoom menos.
        barra.add(lblZoom); // Agrega porcentaje.
        barra.add(btnZoomMas); // Agrega zoom más.

        barra.add(new JLabel("Texto:")); // Etiqueta de texto.
        cmbAlineacion = new JComboBox<>(new String[]{"IZQUIERDA", "CENTRO", "DERECHA", "JUSTIFICADO"}); // Alineaciones.
        cmbTamano = new JComboBox<>(new String[]{"8", "10", "12", "14", "16", "18", "20", "24", "28", "32"}); // Tamaños.
        btnNegrita = new JToggleButton("N"); // Botón negrita.
        btnNegrita.setToolTipText("Negrita"); // Ayuda del botón.
        barra.add(cmbAlineacion); // Agrega alineación.
        barra.add(cmbTamano); // Agrega tamaño.
        barra.add(btnNegrita); // Agrega negrita.

        JLabel lblAyuda = new JLabel("Clic: seleccionar. Arrastrar: mover. Esquina inferior derecha: tamaño. Doble clic en un texto: editarlo. Ctrl+Z: deshacer. Flechas: mover fino."); // Ayuda.
        JScrollPane barraScroll = new JScrollPane(barra, // Barra con desplazamiento.
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, // Sin desplazamiento vertical.
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED); // Horizontal si no caben los botones.
        barraScroll.setBorder(null); // Sin borde extra.
        barraScroll.setPreferredSize(new Dimension(0, // Alto fijo de la barra:
                barra.getPreferredSize().height // ...botones completos...
                + barraScroll.getHorizontalScrollBar().getPreferredSize().height + 4)); // ...más su desplazamiento.
        add(barraScroll, BorderLayout.NORTH); // Barra arriba, deslizable.
        add(new JScrollPane(panel), BorderLayout.CENTER); // Lienzo con desplazamiento.
        add(lblAyuda, BorderLayout.SOUTH); // Ayuda abajo.

        panel.setAlCambiarSeleccion(new Runnable() { // Aviso de selección.
            @Override
            public void run() { actualizarControlesTexto(); } // Actualiza los controles.
        }); // Fin del aviso.
        actualizarControlesTexto(); // Estado inicial (nada seleccionado).

        btnAgregar.addActionListener(new ActionListener() { // Escucha clic en agregar.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                File f = elegirImagen(); // Pide el PNG.
                if (f == null) { return; } // Canceló.
                try { panel.agregarImagen(f); } // Agrega la imagen.
                catch (Exception ex) { JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "No se pudo agregar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); } // Muestra error.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnRotar.addActionListener(new ActionListener() { // Escucha clic en rotar.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                if (panel.getSeleccionado() == null) { JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "Seleccione primero una imagen.", "Aviso", JOptionPane.WARNING_MESSAGE); return; } // Sin selección.
                panel.rotarSeleccionado(); // Gira 90 grados.
                actualizarBotonesHistorial(); // Sincroniza deshacer/rehacer.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnEliminar.addActionListener(new ActionListener() { // Escucha clic en eliminar.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                if (panel.getSeleccionado() == null) { JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "Seleccione primero un elemento.", "Aviso", JOptionPane.WARNING_MESSAGE); return; } // Sin selección.
                panel.eliminarSeleccionado(); // Borra el bloque.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnMembrete.addActionListener(new ActionListener() { // Escucha clic en membrete.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                File f = elegirImagen(); // Pide el PNG.
                if (f == null) { return; } // Canceló.
                try { panel.cambiarMembrete(f); JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "Membrete cambiado. Se usará en los próximos oficios.", "Éxito", JOptionPane.INFORMATION_MESSAGE); } // Cambia el fondo.
                catch (Exception ex) { JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "No se pudo cambiar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); } // Muestra error.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnGuardar.addActionListener(new ActionListener() { // Escucha clic en guardar.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                try { panel.guardarDiseno(); JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "Diseño guardado en " + RutasDiseno.carpeta().getAbsolutePath() + ".", "Éxito", JOptionPane.INFORMATION_MESSAGE); } // Guarda el diseño.
                catch (Exception ex) { JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "No se pudo guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); } // Muestra error.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnDeshacer.addActionListener(new ActionListener() { // Escucha clic en deshacer.
            @Override
            public void actionPerformed(ActionEvent e) { panel.deshacer(); } // Deshace el último cambio.
        }); // Fin del listener.

        btnRehacer.addActionListener(new ActionListener() { // Escucha clic en rehacer.
            @Override
            public void actionPerformed(ActionEvent e) { panel.rehacer(); } // Rehace el cambio deshecho.
        }); // Fin del listener.

        btnRestablecer.addActionListener(new ActionListener() { // Escucha clic en restablecer.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                int ok = JOptionPane.showConfirmDialog(VentanaDisenoOficioLiberacion.this,
                        "¿Restablecer el diseño a como viene de fábrica?\nPodrá deshacerlo con Ctrl+Z.",
                        "Restablecer diseño", JOptionPane.OK_CANCEL_OPTION); // Confirmación.
                if (ok == JOptionPane.OK_OPTION) { panel.restablecerDiseno(); } // Vuelve al diseño base.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnDuplicar.addActionListener(new ActionListener() { // Escucha clic en duplicar.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                if (panel.getSeleccionado() == null) { JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "Seleccione primero un elemento.", "Aviso", JOptionPane.WARNING_MESSAGE); return; } // Sin selección.
                panel.duplicarSeleccionado(); // Duplica el bloque.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnFrente.addActionListener(new ActionListener() { // Escucha clic en al frente.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                if (panel.getSeleccionado() == null) { JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "Seleccione primero un elemento.", "Aviso", JOptionPane.WARNING_MESSAGE); return; } // Sin selección.
                panel.traerAlFrente(); // Capa superior.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnAtras.addActionListener(new ActionListener() { // Escucha clic en atrás.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                if (panel.getSeleccionado() == null) { JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "Seleccione primero un elemento.", "Aviso", JOptionPane.WARNING_MESSAGE); return; } // Sin selección.
                panel.enviarAtras(); // Capa inferior.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnZoomMenos.addActionListener(new ActionListener() { // Escucha clic en zoom menos.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                panel.setZoom(panel.getZoom() / 1.25); // Aleja un paso.
                actualizarZoom(); // Muestra el porcentaje.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnZoomMas.addActionListener(new ActionListener() { // Escucha clic en zoom más.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                panel.setZoom(panel.getZoom() * 1.25); // Acerca un paso.
                actualizarZoom(); // Muestra el porcentaje.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        addWindowListener(new WindowAdapter() { // Al cerrar la ventana...
            @Override
            public void windowClosing(WindowEvent e) { // ...guarda el diseño solo.
                try { panel.guardarDiseno(); } // Guarda sin preguntar.
                catch (Exception ex) { JOptionPane.showMessageDialog(VentanaDisenoOficioLiberacion.this, "No se pudo guardar el diseño: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); } // Muestra error.
            } // Fin de windowClosing.
        }); // Fin del listener de cierre.

        cmbAlineacion.addActionListener(new ActionListener() { // Escucha cambio de alineación.
            @Override
            public void actionPerformed(ActionEvent e) { // Al cambiar...
                panel.setAlineacionSeleccionada((String) cmbAlineacion.getSelectedItem()); // Aplica al texto.
                actualizarBotonesHistorial(); // Sincroniza deshacer/rehacer.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        cmbTamano.addActionListener(new ActionListener() { // Escucha cambio de tamaño.
            @Override
            public void actionPerformed(ActionEvent e) { // Al cambiar...
                try { panel.setTamanoSeleccionado(Integer.parseInt((String) cmbTamano.getSelectedItem())); } // Aplica al texto.
                catch (Exception ex) { // Valor roto...
                    // ...se ignora.
                } // Fin del catch.
                actualizarBotonesHistorial(); // Sincroniza deshacer/rehacer.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnNegrita.addActionListener(new ActionListener() { // Escucha clic en negrita.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                panel.setNegritaSeleccionada(btnNegrita.isSelected()); // Aplica al texto.
                actualizarBotonesHistorial(); // Sincroniza deshacer/rehacer.
            } // Fin de actionPerformed.
        }); // Fin del listener.
    } // Fin del constructor.

    // Actualiza los controles de texto según el bloque seleccionado.
    private void actualizarControlesTexto() { // Sincroniza.
        ElementoOficio el = panel.getSeleccionado(); // Bloque actual.
        boolean esTexto = el != null && "TEXTO".equals(el.getTipo()); // Si es texto.
        cmbAlineacion.setEnabled(esTexto); // Activa si es texto.
        cmbTamano.setEnabled(esTexto); // Activa si es texto.
        btnNegrita.setEnabled(esTexto); // Activa si es texto.
        if (esTexto) { // Si es texto...
            cmbAlineacion.setSelectedItem(el.getAlineacion()); // Muestra su alineación.
            cmbTamano.setSelectedItem(String.valueOf(el.getTamano())); // Muestra su tamaño.
            btnNegrita.setSelected(el.isNegrita()); // Muestra su negrita.
        } // Fin de si es texto.
        actualizarBotonesHistorial(); // Sincroniza deshacer/rehacer.
    } // Fin de actualizarControlesTexto.

    // Muestra el porcentaje de acercamiento actual junto a los botones Zoom.
    private void actualizarZoom() { // Sincroniza porcentaje.
        lblZoom.setText(Math.round(panel.getZoom() * 100) + "%"); // Porcentaje redondo.
    } // Fin de actualizarZoom.

    // Activa o desactiva Deshacer/Rehacer según el historial del panel.
    private void actualizarBotonesHistorial() { // Sincroniza botones.
        btnDeshacer.setEnabled(panel.puedeDeshacer()); // Hay paso atrás.
        btnRehacer.setEnabled(panel.puedeRehacer()); // Hay paso adelante.
    } // Fin de actualizarBotonesHistorial.

    // Pide un PNG o JPG con el selector de archivos (null si cancela).
    private File elegirImagen() { // Selector.
        JFileChooser ch = new JFileChooser(); // Selector.
        ch.setFileFilter(new FileNameExtensionFilter("Imágenes PNG/JPG", "png", "jpg", "jpeg")); // Solo imágenes.
        return ch.showOpenDialog(this) == JFileChooser.APPROVE_OPTION ? ch.getSelectedFile() : null; // Archivo o null.
    } // Fin de elegirImagen.
} // Fin de la clase VentanaDisenoOficioLiberacion.