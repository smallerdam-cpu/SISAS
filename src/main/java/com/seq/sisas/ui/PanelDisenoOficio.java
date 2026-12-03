package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.ElementoOficio; // Bloque del diseño.
import com.seq.sisas.utilidad.FuentesOficio; // Fuente Montserrat.
import java.awt.Color; // Colores.
import java.awt.Dimension; // Medida fija de la hoja.
import java.awt.Font; // Fuente de texto.
import java.awt.FontMetrics; // Medidas del texto.
import java.awt.Graphics; // Dibujo base.
import java.awt.Graphics2D; // Dibujo con giro.
import java.awt.geom.AffineTransform; // Transformación de giro.
import java.awt.image.BufferedImage; // Imagen en memoria.
import java.io.File; // Archivo de imagen.
import java.io.IOException; // Error de lectura.
import java.io.InputStream; // Lectura del recurso.
import java.util.ArrayList; // Lista de elementos.
import java.util.List; // Lista.
import javax.imageio.ImageIO; // Carga de PNG.
import javax.swing.JPanel; // Panel base.

/**
 * PanelDisenoOficio: lienzo del oficio de aceptación (hoja carta 700x960).
 * CONEXIONES:
 * - Dibuja los elementos de com.seq.sisas.modelo.ElementoOficio.
 * - Es mostrado por com.seq.sisas.ui.VentanaDisenoOficio.
 */
public class PanelDisenoOficio extends JPanel { // Hereda de JPanel.

    private static final int ANCHO = 700; // Ancho de la hoja.
    private static final int ALTO = 960; // Alto de la hoja.

    private List<ElementoOficio> elementos; // Bloques del diseño.
    private BufferedImage membrete; // Imagen de fondo (membrete).

    public PanelDisenoOficio() { // Constructor.
        setPreferredSize(new Dimension(ANCHO, ALTO)); // Tamaño de la hoja.
        setBackground(Color.WHITE); // Fondo blanco.
        this.elementos = crearDisenoBase(); // Diseño inicial de la plantilla.
        this.membrete = cargarMembrete(); // Carga el PNG del membrete.
    } // Fin del constructor.

    // Devuelve los elementos (el editor los mueve en el PASO 48).
    public List<ElementoOficio> getElementos() { // Lectura.
        return elementos; // Lista actual.
    } // Fin de getElementos.

    // Carga el membrete desde los recursos; si falta, devuelve null.
    private BufferedImage cargarMembrete() { // Lectura del PNG.
        try { // Intenta cargar.
            return ImageIO.read(getClass().getResourceAsStream("/imagenes/oficio_membrete_pag2.png")); // PNG del membrete original.
        } catch (IOException | IllegalArgumentException ex) { // No existe o está roto...
            return null; // ...sin fondo, la hoja queda blanca.
        } // Fin del catch.
    } // Fin de cargarMembrete.

    // Dibuja la hoja: membrete y cada elemento.
    @Override
    protected void paintComponent(Graphics g) { // Dibujo.
        super.paintComponent(g); // Limpia el panel.
        Graphics2D g2 = (Graphics2D) g; // Dibujo con giro.
        if (membrete != null) { g2.drawImage(membrete, 0, 0, ANCHO, ALTO, this); } // Membrete a toda la hoja.
        for (ElementoOficio el : elementos) { // Recorre los bloques.
            if ("IMAGEN".equals(el.getTipo())) { dibujarImagen(g2, el); } // Imagen.
            else { dibujarTexto(g2, el); } // Texto.
        } // Fin del recorrido.
    } // Fin de paintComponent.

    // Dibuja una imagen con su giro (0 = sin giro).
    private void dibujarImagen(Graphics2D g2, ElementoOficio el) { // Dibujo de imagen.
        BufferedImage img = cargarImagen(el.getRutaImagen()); // Carga el PNG.
        if (img == null) { return; } // Sin imagen, no dibuja nada.
        AffineTransform antes = g2.getTransform(); // Guarda la posición actual.
        if (el.getRotacion() != 0) { // Si tiene giro...
            g2.rotate(Math.toRadians(el.getRotacion()), el.getX() + el.getAncho() / 2.0, el.getY() + el.getAlto() / 2.0); // Gira sobre su centro.
        } // Fin del giro.
        g2.drawImage(img, el.getX(), el.getY(), el.getAncho(), el.getAlto(), this); // Dibuja la imagen.
        g2.setTransform(antes); // Restaura la posición.
    } // Fin de dibujarImagen.

    // Carga un PNG desde los recursos o desde un archivo; null si falla.
    private BufferedImage cargarImagen(String ruta) { // Ruta del PNG.
        try { // Intenta cargar.
            InputStream in = getClass().getResourceAsStream(ruta); // Busca en los recursos.
            if (in != null) { return ImageIO.read(in); } // Lo encontró en el jar.
            return ImageIO.read(new File(ruta)); // Lo busca como archivo.
        } catch (Exception ex) { // No existe o está roto...
            return null; // ...sin imagen.
        } // Fin del catch.
    } // Fin de cargarImagen.

    // Dibuja un texto con salto de línea, justificado y su interlineado.
    private void dibujarTexto(Graphics2D g2, ElementoOficio el) { // Dibujo de texto.
        Font fuente = el.isNegrita() ? FuentesOficio.bold(el.getTamano()) : FuentesOficio.regular(el.getTamano()); // Montserrat normal o negrita.
        g2.setFont(fuente); // Aplica la fuente.
        g2.setColor(Color.BLACK); // Texto negro.
        FontMetrics fm = g2.getFontMetrics(); // Medidas de la fuente.
        int altoLinea = (int) (fm.getHeight() * el.getInterlineado()); // Alto de cada renglón.
        int y = el.getY() + fm.getAscent(); // Primera línea (base del texto).
        for (String parrafo : el.getTexto().split("\n")) { // Un párrafo por renglón \n.
            List<String> lineas = envolver(parrafo, fm, el.getAncho()); // Corta el párrafo al ancho.
            for (int i = 0; i < lineas.size(); i++) { // Recorre las líneas.
                String linea = lineas.get(i); // Línea actual.
                boolean ultima = i == lineas.size() - 1; // Última del párrafo.
                dibujarLinea(g2, linea, fm, el, y, ultima); // Dibuja la línea.
                y += altoLinea; // Baja al siguiente renglón.
            } // Fin de líneas.
        } // Fin de párrafos.
    } // Fin de dibujarTexto.

    // Dibuja una línea según su alineación (justificado reparte las palabras).
    private void dibujarLinea(Graphics2D g2, String linea, FontMetrics fm, ElementoOficio el, int y, boolean ultima) { // Una línea.
        int anchoTexto = fm.stringWidth(linea); // Ancho del texto.
        if ("CENTRO".equals(el.getAlineacion())) { // Centrado...
            g2.drawString(linea, el.getX() + (el.getAncho() - anchoTexto) / 2, y); // ...al centro del bloque.
        } else if ("DERECHA".equals(el.getAlineacion())) { // Derecha...
            g2.drawString(linea, el.getX() + el.getAncho() - anchoTexto, y); // ...pegado a la derecha.
        } else if ("JUSTIFICADO".equals(el.getAlineacion()) && !ultima && linea.contains(" ")) { // Justificado (no la última)...
            String[] palabras = linea.split(" "); // Palabras de la línea.
            int espacios = palabras.length - 1; // Huecos entre palabras.
            int extra = (el.getAncho() - anchoTexto) / espacios; // Píxeles extra por hueco.
            int x = el.getX(); // Empieza a la izquierda.
            for (String palabra : palabras) { // Recorre las palabras.
                g2.drawString(palabra, x, y); // Dibuja la palabra.
                x += fm.stringWidth(palabra) + fm.stringWidth(" ") + extra; // Avanza con el extra.
            } // Fin de palabras.
        } else { // Izquierda o última línea justificada...
            g2.drawString(linea, el.getX(), y); // ...pegada a la izquierda.
        } // Fin de alineación.
    } // Fin de dibujarLinea.

    // Corta un párrafo en líneas que quepan en el ancho.
    private List<String> envolver(String parrafo, FontMetrics fm, int ancho) { // Envoltura de texto.
        List<String> lineas = new ArrayList<>(); // Líneas resultantes.
        String[] palabras = parrafo.split(" "); // Palabras del párrafo.
        String actual = ""; // Línea en construcción.
        for (String palabra : palabras) { // Recorre las palabras.
            String prueba = actual.isEmpty() ? palabra : actual + " " + palabra; // Prueba agregarla.
            if (fm.stringWidth(prueba) <= ancho) { actual = prueba; } // Cabe: la agrega.
            else { // No cabe...
                if (!actual.isEmpty()) { lineas.add(actual); } // ...guarda la línea llena.
                actual = palabra; // ...empieza una nueva con esta palabra.
            } // Fin de evaluación.
        } // Fin de palabras.
        if (!actual.isEmpty()) { lineas.add(actual); } // Guarda la última línea.
        if (lineas.isEmpty()) { lineas.add(""); } // Párrafo vacío: una línea en blanco.
        return lineas; // Devuelve las líneas.
    } // Fin de envolver.

    // Crea el diseño base copiado de la plantilla Word (datos de ejemplo entre [ ]).
    private List<ElementoOficio> crearDisenoBase() { // Diseño inicial.
        List<ElementoOficio> lista = new ArrayList<>(); // Lista vacía.
        lista.add(texto("Oficio No. SEQ/DDGSEQ/CGAEZN/DIFDZN/[NÚMERO]/[AÑO]", 350, 130, 253, 20, 12, true, "DERECHA", 1.0)); // Número de oficio.
        lista.add(texto("Asunto: Carta de Aceptación de [TIPO].", 350, 152, 253, 20, 12, false, "DERECHA", 1.0)); // Asunto.
        lista.add(texto("Cancún, Quintana Roo, [DÍA] de [MES] de [AÑO].", 350, 174, 253, 20, 12, false, "DERECHA", 1.0)); // Fecha del oficio.
        lista.add(texto("[LEMA ANUAL]", 100, 196, 520, 45, 12, true, "CENTRO", 1.0)); // Lema del año.
        lista.add(texto("[TÍTULO] [NOMBRE DE LA DIRECTORA]\n[CARGO DE LA DIRECTORA]\n[ESCUELA]", 100, 265, 520, 65, 14, true, "IZQUIERDA", 1.0)); // Destinatario.
        lista.add(texto("P R E S E N T E", 100, 345, 520, 20, 14, true, "IZQUIERDA", 1.0)); // Presente.
        lista.add(texto("Estimada Maestra en respuesta a su oficio con fecha [FECHA OFICIO ESCUELA] del presente año, me permito informar a usted que aceptamos en la Dirección de Instituciones Formadoras de Docentes en Zona Norte a la C. [NOMBRE DEL ALUMNO], con número de matrícula [MATRÍCULA] cursando el [SEMESTRE] de la [ESPECIALIDAD] con la finalidad de que realice su [TIPO] como parte de su preparación profesional, en un período comprendido del [FECHA INGRESO] al [FECHA FIN], en el Departamento de [DEPARTAMENTO], cubriendo un total de [HORAS] horas, en un plazo mínimo de [PLAZO MÍNIMO] y máximo de [PLAZO MÁXIMO], en un horario de [HORARIO] horas.", 100, 380, 520, 260, 14, false, "JUSTIFICADO", 1.5)); // Cuerpo del oficio.
        lista.add(texto("Sin otro particular me es grato enviarle un cordial saludo.", 100, 660, 520, 20, 14, false, "JUSTIFICADO", 1.5)); // Cierre.
        lista.add(texto("A T E N T A M E N T E", 100, 725, 520, 20, 14, true, "CENTRO", 1.0)); // Atentamente.
        lista.add(texto("[NOMBRE DE LA FIRMA]", 100, 800, 520, 20, 14, true, "CENTRO", 1.0)); // Nombre de quien firma.
        lista.add(texto("[CARGO DE LA FIRMA]", 100, 822, 520, 45, 14, true, "CENTRO", 1.0)); // Cargo de quien firma.
        lista.add(texto("MCC/asbd", 100, 865, 200, 20, 10, false, "IZQUIERDA", 1.0)); // Iniciales.
        return lista; // Devuelve el diseño.
    } // Fin de crearDisenoBase.

    // Crea un elemento de texto con sus medidas (atajo para el diseño base).
    private ElementoOficio texto(String contenido, int x, int y, int ancho, int alto, int tamano, boolean negrita, String alineacion, double interlineado) { // Atajo.
        ElementoOficio el = new ElementoOficio(); // Elemento vacío.
        el.setTipo("TEXTO"); // Es texto.
        el.setTexto(contenido); // Contenido.
        el.setX(x); // Posición izquierda.
        el.setY(y); // Posición superior.
        el.setAncho(ancho); // Ancho.
        el.setAlto(alto); // Alto.
        el.setTamano(tamano); // Tamaño de fuente.
        el.setNegrita(negrita); // Negrita.
        el.setAlineacion(alineacion); // Alineación.
        el.setInterlineado(interlineado); // Interlineado.
        return el; // Devuelve el elemento.
    } // Fin de texto.
} // Fin de la clase PanelDisenoOficio.