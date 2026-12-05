package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import java.awt.BorderLayout; // Diseño principal.
import java.awt.Color; // Colores institucionales (azul marino y dorado del escudo).
import java.awt.Dimension; // Tamaño fijo del recuadro de imagen.
import java.awt.Font; // Fuentes del cuadro.
import java.awt.GridLayout; // Diseño en cuadrícula para textos.
import java.awt.Image; // Para escalar la imagen.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import java.awt.image.BufferedImage; // Imagen decodificada en memoria.
import java.io.InputStream; // Flujo de lectura del recurso embebido.
import javax.imageio.ImageIO; // Decodificador de png/jpg.
import javax.swing.ImageIcon; // Envoltorio de imagen para Swing.
import javax.swing.JButton; // Botón.
import javax.swing.JDialog; // Ventana modal.
import javax.swing.JFrame; // Ventana padre.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JPanel; // Contenedor.

/**
 * DialogoAcercaDe: cuadro institucional oficial de SISAS v1.0.0.
 * Imagen: escudo propio de la Dirección de Instituciones Formadoras de
 * Docentes en Zona Norte (birrete + libro + laureles, azul marino y dorado),
 * en src/main/resources/imagenes/logo.png. NO usa logos de SEQ.
 * CONEXIONES:
 * - Es abierto desde el menú Ayuda de com.seq.sisas.ui.VentanaPrincipal.
 */
public class DialogoAcercaDe extends JDialog { // Hereda de JDialog (modal).

    // ====== COLORES INSTITUCIONALES (tomados del escudo) ======
    private static final Color AZUL_MARINO = new Color(8, 30, 93); // Azul del escudo.
    private static final Color DORADO = new Color(229, 177, 69); // Dorado del escudo.
    private static final Color GRIS_TEXTO = new Color(60, 60, 60); // Gris oscuro de textos.
    private static final Color GRIS_SUAVE = new Color(110, 110, 110); // Gris claro secundario.
    // ==========================================================

    // ====== EDITA ESTAS DOS LÍNEAS CON TUS DATOS REALES ======
    private static final String CREADOR = "Infra-Red - ROBERTO SMITH HERNANDEZ RAMIREZ"; // Nombre del creador del sistema.
    private static final String VERSION = "Ver. 1.0.0"; // Versión oficial del sistema.
    // ==========================================================

    private JLabel lblImagen; // Recuadro que muestra el escudo institucional.

    // Constructor: owner = ventana principal.
    public DialogoAcercaDe(JFrame owner) { // Recibe al padre.
        super(owner, true); // true = modal.
        setTitle("Acerca de SISAS"); // Título del cuadro.
        setSize(500, 560); // Tamaño del cuadro, con aire para el escudo y los textos.
        setLocationRelativeTo(owner); // Centra sobre el padre.
        getContentPane().setBackground(Color.WHITE); // Fondo blanco institucional.

        lblImagen = new JLabel("SIN IMAGEN", JLabel.CENTER); // Recuadro por defecto si no hay recurso.
        lblImagen.setOpaque(true); // Fondo sólido.
        lblImagen.setBackground(Color.WHITE); // Blanco, igual que el cuadro.
        lblImagen.setPreferredSize(new Dimension(160, 160)); // Recuadro cuadrado para el escudo.
        cargarImagenEmbebida(); // Busca el escudo dentro del sistema.
        if (lblImagen.getIcon() != null) { // Si el escudo cargó...
            setIconImage(((ImageIcon) lblImagen.getIcon()).getImage()); // ...también es el icono de esta ventana.
        } // Fin del icono de ventana.

        JLabel lblNombre = new JLabel("SISAS", JLabel.CENTER); // Nombre del sistema.
        lblNombre.setFont(new Font("Arial", Font.BOLD, 26)); // Fuente grande.
        lblNombre.setForeground(AZUL_MARINO); // Azul marino del escudo.
        JLabel lblDescripcion = new JLabel("<html><center>Software estatal desarrollado especialmente para la<br>Dirección de Instituciones Formadoras de Docentes en Zona Norte</center></html>", JLabel.CENTER); // Descripción oficial en 2 líneas (HTML centra y parte el texto, ya no se corta).
        lblDescripcion.setFont(new Font("Arial", Font.PLAIN, 13)); // Fuente de lectura.
        lblDescripcion.setForeground(GRIS_TEXTO); // Gris oscuro.
        JLabel lblVersion = new JLabel(VERSION, JLabel.CENTER); // Etiqueta de versión.
        lblVersion.setFont(new Font("Arial", Font.BOLD, 13)); // Versión en negrita.
        lblVersion.setForeground(AZUL_MARINO); // Azul marino del escudo.
        JLabel lblCreador = new JLabel("Creador: " + CREADOR, JLabel.CENTER); // Etiqueta de creador.
        lblCreador.setFont(new Font("Arial", Font.PLAIN, 12)); // Fuente pequeña.
        lblCreador.setForeground(GRIS_SUAVE); // Gris claro.
        JLabel lblDependencia = new JLabel("Departamento de Gestión y Vinculación en Zona Norte", JLabel.CENTER); // Dependencia (departamento de la Dirección).
        lblDependencia.setFont(new Font("Arial", Font.PLAIN, 12)); // Fuente pequeña.
        lblDependencia.setForeground(AZUL_MARINO); // Azul marino del escudo.

        JPanel panelTextos = new JPanel(new GridLayout(5, 1, 3, 6)); // Cuadrícula vertical de textos.
        panelTextos.setBackground(Color.WHITE); // Fondo blanco.
        panelTextos.add(lblNombre); // Agrega nombre.
        panelTextos.add(lblDescripcion); // Agrega descripción.
        panelTextos.add(lblVersion); // Agrega versión.
        panelTextos.add(lblCreador); // Agrega creador.
        panelTextos.add(lblDependencia); // Agrega dependencia.

        JButton btnAceptar = new JButton("Aceptar"); // Único botón, cierra el cuadro (como en SIOSAD).
        btnAceptar.addActionListener(new ActionListener() { // Escucha clic en aceptar.
            @Override
            public void actionPerformed(ActionEvent e) { dispose(); } // Cierra el cuadro.
        }); // Fin del listener.
        JPanel panelBotones = new JPanel(); // Panel inferior centrado.
        panelBotones.setBackground(Color.WHITE); // Fondo blanco.
        panelBotones.add(btnAceptar); // Agrega aceptar.

        JPanel separador = new JPanel(); // Línea dorada entre el escudo y los textos.
        separador.setBackground(DORADO); // Dorado del escudo.
        separador.setPreferredSize(new Dimension(1, 2)); // Línea fina de 2 px.

        JPanel panelImagen = new JPanel(new BorderLayout()); // Panel centrado para el recuadro.
        panelImagen.setBackground(Color.WHITE); // Fondo blanco.
        panelImagen.add(lblImagen, BorderLayout.CENTER); // Agrega el escudo al centro.
        panelImagen.add(separador, BorderLayout.SOUTH); // Agrega la línea dorada abajo.

        add(panelImagen, BorderLayout.NORTH); // Escudo arriba.
        add(panelTextos, BorderLayout.CENTER); // Textos al centro.
        add(panelBotones, BorderLayout.SOUTH); // Botón abajo.
    } // Fin del constructor.

    // Lee el escudo compilado dentro del sistema (recurso de classpath).
    private void cargarImagenEmbebida() { // Carga el escudo embebido.
        String ruta = "/imagenes/logo.png"; // Escudo oficial de la Dirección.
        InputStream is = getClass().getResourceAsStream(ruta); // Busca el recurso dentro de classes/jar.
        if (is != null) { // Si la imagen existe en el sistema...
            try { // Intenta decodificarla.
                BufferedImage img = ImageIO.read(is); // Convierte el flujo en imagen.
                // Escala GUARDANDO la proporción: cabe en 150x150 sin estirarse.
                int anchoMax = 150; // Ancho máximo del recuadro.
                int altoMax = 150; // Alto máximo del recuadro.
                double escala = Math.min((double) anchoMax / img.getWidth(), (double) altoMax / img.getHeight()); // Factor por el lado más grande.
                int nuevoAncho = (int) (img.getWidth() * escala); // Ancho final proporcional.
                int nuevoAlto = (int) (img.getHeight() * escala); // Alto final proporcional.
                Image escalada = img.getScaledInstance(nuevoAncho, nuevoAlto, Image.SCALE_SMOOTH); // Escala suave.
                lblImagen.setIcon(new ImageIcon(escalada)); // Pone el escudo.
                lblImagen.setText(""); // Quita el texto por defecto.
                is.close(); // Cierra el flujo de lectura.
            } catch (Exception ex) { // Si falla la decodificación...
                // ...se mantiene el texto "SIN IMAGEN" sin romper el cuadro.
            } // Fin del catch.
        } // Fin de validación de recurso.
    } // Fin de cargarImagenEmbebida.
} // Fin de la clase DialogoAcercaDe.
