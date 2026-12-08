package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import java.awt.Color; // Colores de textos y fondo.
import java.awt.Dimension; // Medida fija del lienzo.
import java.awt.Font; // Fuentes de los textos.
import java.awt.FontMetrics; // Ancho de textos para centrar.
import java.awt.Graphics; // Lápiz de dibujo.
import java.awt.Graphics2D; // Lápiz avanzado.
import java.awt.RenderingHints; // Suavizado de textos e imágenes.
import java.awt.image.BufferedImage; // Imágenes en memoria.
import java.io.File; // Foto del alumno en disco.
import java.io.InputStream; // Lectura de recursos.
import java.util.HashMap; // Datos de la credencial.
import java.util.Map; // Mapa de datos.
import javax.imageio.ImageIO; // Lectura de PNG/JPG.
import javax.swing.JPanel; // Lienzo base.

/**
 * PanelCredencial: dibuja la credencial del alumno como sale en el ejemplo
 * (Doc7.docx): una hoja con las dos caras lado a lado, reverso a la izquierda
 * y anverso a la derecha. Diseño base fijo; el mini-paint (PASO 93) lo hará
 * editable. Medidas sacadas del PDF Doc7.pdf (carta): cada cara mide
 * 7.8 x 10.9 cm en el papel; el lienzo 730x520 es esa hoja escalada.
 * CONEXIONES:
 * - Es usado por com.seq.sisas.ui.DialogoVistaPreviaCredencial.
 * - Las imágenes viven en src/main/resources/imagenes/credencial/.
 * - La foto del alumno vive en datos/fotos/ (campo foto del registro).
 */
public class PanelCredencial extends JPanel { // Lienzo de la credencial.

    public static final int ANCHO = 730; // Ancho de la hoja (dos caras).
    public static final int ALTO = 520; // Alto de la hoja.

    private static final int CARA_ANCHO = 350; // Ancho de cada cara.
    private static final int CARA_ALTO = 500; // Alto de cada cara.
    private static final int CARA_Y = 10; // Arriba de las caras.
    private static final int REVERSO_X = 10; // Izquierda del reverso.
    private static final int ANVERSO_X = 370; // Izquierda del anverso.

    private static final Color ROJO_NOMBRE = new Color(193, 39, 79); // Rojo del nombre.
    private static final Color DORADO_TIPO = new Color(176, 141, 87); // Dorado del tipo de servicio.
    private static final Color GRIS_BORDE = new Color(180, 180, 180); // Borde de cada cara.

    private Map<String, String> datos = new HashMap<>(); // Datos de la credencial.

    // Constructor: lienzo blanco con la medida de la hoja.
    public PanelCredencial() { // Crea el panel.
        setPreferredSize(new Dimension(ANCHO, ALTO)); // Medida fija.
        setBackground(Color.WHITE); // Fondo blanco como la tarjeta.
    } // Fin del constructor.

    // Recibe los datos (FOTO, NOMBRE1, NOMBRE2, TIPO, EXPEDICION, VENCIMIENTO, FECHA_LARGA).
    public void aplicarDatos(Map<String, String> datos) { // Asigna los datos.
        this.datos = datos; // Guarda el mapa.
        repaint(); // Redibuja con los datos nuevos.
    } // Fin de aplicarDatos.

    // Dibuja las dos caras.
    @Override
    protected void paintComponent(Graphics g) { // Pinta la hoja.
        super.paintComponent(g); // Limpia el fondo.
        Graphics2D g2 = (Graphics2D) g; // Lápiz avanzado.
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Suaviza textos.
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); // Suaviza letras.
        dibujarReverso(g2); // Cara izquierda.
        dibujarAnverso(g2); // Cara derecha.
    } // Fin de paintComponent.

    // Reverso: logo SEP, dependencia, tipo grande, fechas y onda Q.
    private void dibujarReverso(Graphics2D g2) { // Cara izquierda.
        g2.setClip(REVERSO_X, CARA_Y, CARA_ANCHO, CARA_ALTO); // Recorta al borde de la cara.
        int cx = REVERSO_X + CARA_ANCHO / 2; // Centro horizontal de la cara.

        BufferedImage sep = cargar("/imagenes/credencial/logo_sep.png"); // Logo EDUCACIÓN.
        if (sep != null) { g2.drawImage(sep, 46, 34, 273, 65, this); } // Logo arriba centrado.

        g2.setColor(Color.BLACK); // Texto negro.
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Fuente de la dependencia.
        centrar(g2, "SERVICIOS EDUCATIVOS DE QUINTANA ROO", cx, 143); // Primera línea.
        centrar(g2, "EDUCACIÓN MEDIA SUPERIOR Y SUPERIOR", cx, 162); // Segunda línea.
        centrar(g2, "ZONA NORTE", cx, 180); // Tercera línea.

        String[] tipo = partirDosLineas(datos.getOrDefault("TIPO", "")); // Tipo en dos renglones.
        g2.setColor(DORADO_TIPO); // Dorado del tipo.
        g2.setFont(new Font("Segoe UI", Font.BOLD, 38)); // Tipo grande.
        centrar(g2, tipo[0], cx, 243); // Primera palabra.
        if (tipo.length > 1) { centrar(g2, tipo[1], cx, 303); } // Segunda palabra.

        g2.setColor(Color.BLACK); // Texto negro.
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // Etiquetas de fechas.
        g2.drawString("Fecha de Expedición", 16, 347); // Etiqueta izquierda.
        g2.drawString("Fecha de Vencimiento", 189, 347); // Etiqueta derecha.
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Valores de fechas.
        g2.drawString(datos.getOrDefault("EXPEDICION", ""), 16, 370); // Expedición.
        g2.drawString(datos.getOrDefault("VENCIMIENTO", ""), 189, 370); // Vencimiento.

        g2.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Lugar.
        centrar(g2, "Cancún, Quintana Roo", cx, 488); // Lugar de expedición.

        BufferedImage onda = cargar("/imagenes/credencial/onda_q.png"); // Onda Q magenta.
        if (onda != null) { g2.drawImage(onda, REVERSO_X, 184, 171, 333, this); } // Onda abajo a la izquierda (se recorta al borde).
        BufferedImage seq = cargar("/imagenes/credencial/logo_seq_q.png"); // Logo Q SEQ.
        if (seq != null) { g2.drawImage(seq, 211, 449, 145, 59, this); } // Logo abajo a la derecha.

        g2.setClip(null); // Quita el recorte.
        g2.setColor(GRIS_BORDE); // Borde gris.
        g2.drawRect(REVERSO_X, CARA_Y, CARA_ANCHO, CARA_ALTO); // Contorno de la cara.
    } // Fin de dibujarReverso.

    // Anverso: logo Quintana Roo, foto, nombre, tipo y fecha.
    private void dibujarAnverso(Graphics2D g2) { // Cara derecha.
        g2.setClip(ANVERSO_X, CARA_Y, CARA_ANCHO, CARA_ALTO); // Recorta al borde de la cara.
        int cx = ANVERSO_X + CARA_ANCHO / 2; // Centro horizontal de la cara.

        BufferedImage escudo = cargar("/imagenes/credencial/escudo_qroo.png"); // Escudo del estado.
        if (escudo != null) { g2.drawImage(escudo, 464, 34, 36, 56, this); } // Escudo arriba a la izquierda.
        BufferedImage qroo = cargar("/imagenes/credencial/logo_quintanaroo.jpg"); // Logo QUINTANA ROO.
        if (qroo != null) { g2.drawImage(qroo, 504, 34, 150, 59, this); } // Logo arriba al centro.

        dibujarFoto(g2); // Foto del alumno al centro.

        g2.setColor(ROJO_NOMBRE); // Rojo del nombre.
        g2.setFont(new Font("Segoe UI", Font.BOLD, 24)); // Nombres grandes.
        centrar(g2, datos.getOrDefault("NOMBRE1", ""), cx, 321); // Nombres.
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22)); // Apellidos.
        centrar(g2, datos.getOrDefault("NOMBRE2", ""), cx, 358); // Apellidos.

        g2.setColor(DORADO_TIPO); // Dorado del tipo.
        g2.setFont(new Font("Segoe UI", Font.BOLD, 19)); // Tipo de servicio.
        centrar(g2, datos.getOrDefault("TIPO", ""), cx, 411); // Tipo en un renglón.

        g2.setColor(Color.BLACK); // Texto negro.
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Fecha larga.
        centrar(g2, datos.getOrDefault("FECHA_LARGA", ""), cx, 443); // Quintana Roo, mes año.

        BufferedImage barra = cargar("/imagenes/credencial/barra_footer.png"); // Barra magenta del pie.
        if (barra != null) { g2.drawImage(barra, ANVERSO_X, 467, 351, 42, this); } // Barra abajo a todo lo ancho.

        g2.setClip(null); // Quita el recorte.
        g2.setColor(GRIS_BORDE); // Borde gris.
        g2.drawRect(ANVERSO_X, CARA_Y, CARA_ANCHO, CARA_ALTO); // Contorno de la cara.
    } // Fin de dibujarAnverso.

    // Foto del registro (datos/fotos/) o recuadro "Sin foto" si no tiene.
    private void dibujarFoto(Graphics2D g2) { // Foto al centro del anverso.
        int x = 466; // Foto centrada (158 de ancho).
        int y = 101; // Arriba de la foto.
        int w = 158; // Ancho de la foto.
        int h = 183; // Alto de la foto.
        BufferedImage foto = null; // Foto cargada.
        String nombreFoto = datos.getOrDefault("FOTO", ""); // Nombre del archivo.
        if (!nombreFoto.isEmpty()) { // Si hay foto registrada...
            try { foto = ImageIO.read(new File("datos/fotos/" + nombreFoto)); } catch (Exception ex) { foto = null; } // Lee la foto o queda en null.
        } // Fin de lectura.
        if (foto != null) { // Si cargó...
            g2.drawImage(foto, x, y, w, h, this); // Dibuja la foto.
        } else { // Sin foto...
            g2.setColor(new Color(230, 230, 230)); // Gris claro.
            g2.fillRect(x, y, w, h); // Recuadro vacío.
            g2.setColor(Color.GRAY); // Texto gris.
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Fuente del aviso.
            centrar(g2, "Sin foto", ANVERSO_X + CARA_ANCHO / 2, y + h / 2); // Aviso al centro del recuadro.
        } // Fin de dibujo.
    } // Fin de dibujarFoto.

    // Parte el tipo en dos renglones por el espacio más cercano a la mitad.
    private String[] partirDosLineas(String texto) { // Divide el tipo.
        texto = texto.trim(); // Sin espacios extra.
        int mitad = texto.length() / 2; // Mitad del texto.
        int corte = -1; // Espacio elegido.
        int mejorDistancia = Integer.MAX_VALUE; // Distancia más corta a la mitad.
        for (int i = 0; i < texto.length(); i++) { // Busca espacios.
            if (texto.charAt(i) == ' ') { // Si es espacio...
                int distancia = Math.abs(i - mitad); // Distancia a la mitad.
                if (distancia < mejorDistancia) { mejorDistancia = distancia; corte = i; } // Guarda el más cercano.
            } // Fin de espacio.
        } // Fin de búsqueda.
        if (corte < 0) { return new String[] { texto }; } // Sin espacio, un solo renglón.
        return new String[] { texto.substring(0, corte), texto.substring(corte + 1) }; // Dos renglones.
    } // Fin de partirDosLineas.

    // Dibuja el texto centrado en x.
    private void centrar(Graphics2D g2, String texto, int centroX, int y) { // Texto centrado.
        FontMetrics fm = g2.getFontMetrics(); // Medidas de la fuente.
        int ancho = fm.stringWidth(texto); // Ancho del texto.
        g2.drawString(texto, centroX - ancho / 2, y); // Dibuja centrado.
    } // Fin de centrar.

    // Carga una imagen de recursos; null si no existe.
    private BufferedImage cargar(String ruta) { // Carga imagen de recursos.
        try (InputStream in = getClass().getResourceAsStream(ruta)) { // Abre el recurso.
            if (in == null) { return null; } // No existe.
            return ImageIO.read(in); // Lee el PNG/JPG.
        } catch (Exception ex) { return null; } // Sin imagen, no dibuja nada.
    } // Fin de cargar.
} // Fin de la clase PanelCredencial.
