package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.ElementoOficio; // Bloque del diseño.
import com.seq.sisas.utilidad.DisenoCredencialArchivo; // Guarda y carga el diseño.
import com.seq.sisas.utilidad.RutasDiseno; // Carpeta externa de diseños.
import com.seq.sisas.utilidad.FuentesOficio; // Fuente Montserrat.
import com.seq.sisas.utilidad.GuiaAlineacion; // Borde de hoja y guías de alineación.
import com.seq.sisas.utilidad.HistorialDiseno; // Deshacer y rehacer.
import java.awt.BasicStroke; // Trazo punteado de selección.
import java.awt.Color; // Colores.
import java.awt.Dimension; // Medida fija de la hoja.
import java.awt.Font; // Fuente de texto.
import java.awt.FontMetrics; // Medidas del texto.
import java.awt.Graphics; // Dibujo base.
import java.awt.Graphics2D; // Dibujo con giro.
import java.awt.event.ActionEvent; // Evento de atajo de teclado.
import java.awt.event.MouseAdapter; // Escucha del ratón.
import java.awt.event.MouseEvent; // Evento del ratón.
import java.awt.geom.AffineTransform; // Transformación de giro.
import java.awt.image.BufferedImage; // Imagen en memoria.
import java.io.File; // Archivo de imagen.
import java.io.InputStream; // Lectura del recurso.
import java.nio.file.Files; // Copia de archivos.
import java.nio.file.StandardCopyOption; // Reemplazo al copiar.
import java.util.ArrayList; // Lista de elementos.
import java.util.List; // Lista.
import javax.imageio.ImageIO; // Carga de PNG.
import javax.swing.AbstractAction; // Acción de atajo de teclado.
import javax.swing.JComponent; // Alcance de los atajos.
import javax.swing.KeyStroke; // Combinación de teclas.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Panel base.
import javax.swing.JScrollPane; // Desplazamiento del editor de texto.
import javax.swing.JTextArea; // Editor de texto.
/**
 * PanelDisenoCredencial: lienzo de la credencial (dos caras 730x520).
 * CONEXIONES:
 * - Dibuja los elementos de com.seq.sisas.modelo.ElementoOficio.
 * - Es mostrado por com.seq.sisas.ui.VentanaDisenoCredencial.
 * - Guarda el diseño con com.seq.sisas.utilidad.DisenoCredencialArchivo.
 * - La foto es un elemento IMAGEN con ruta "[FOTO]": en el diseñador se ve
 *   un recuadro, en la vista previa se llena con la foto del alumno.
 */
public class PanelDisenoCredencial extends JPanel { // Hereda de JPanel.

    public static final int ANCHO = 730; // Ancho de la hoja (dos caras).
    public static final int ALTO = 520; // Alto de la hoja.
    private static final int TAM_MANIJA = 12; // Tamaño de la manija de tamaño.

    private List<ElementoOficio> elementos; // Bloques del diseño.
    private ElementoOficio seleccionado; // Bloque seleccionado (null si ninguno).
    private String modo; // NADA, MOVER o TAMANIO.
    private int difX; // Distancia del clic a la izquierda del bloque.
    private int difY; // Distancia del clic arriba del bloque.
    private Runnable alCambiarSeleccion; // Aviso al cambiar la selección.
    private final HistorialDiseno historial = new HistorialDiseno(); // Deshacer y rehacer.
    private boolean arrastrando = false; // Si ya se guardó el antes de este arrastre.
    private long ultimaFlecha = 0; // Momento del último movimiento con flechas.
    private ElementoOficio bloqueFlecha; // Bloque que se está moviendo con flechas.
    private double zoom = 1.0; // Acercamiento del diseñador (1.0 = 100%).
    private boolean editable = true; // El diseñador edita; la vista previa no.
    private Integer guiaX; // Línea guía vertical al arrastrar (null si ninguna).
    private Integer guiaY; // Línea guía horizontal al arrastrar (null si ninguna).
    private static final int[] METAS_X = { 10, 185, 360, 370, 545, 720 }; // Bordes, centro y márgenes para pegarse.
    private static final int[] METAS_Y = { 10, 260, 510 }; // Bordes y centro para pegarse.
    private String rutaFoto; // Nombre del archivo de foto en datos/fotos/ (vista previa).

    public PanelDisenoCredencial() { // Constructor.
        setPreferredSize(new Dimension(ANCHO, ALTO)); // Tamaño de la hoja.
        setBackground(Color.WHITE); // Fondo blanco.
        setFocusable(true); // Recibe las flechas del teclado al hacer clic.
        List<ElementoOficio> guardado = DisenoCredencialArchivo.cargar(); // Diseño guardado.
        this.elementos = (guardado == null || guardado.isEmpty()) ? crearDisenoBase() : guardado; // Guardado o base.
        this.seleccionado = null; // Nada seleccionado.
        this.modo = "NADA"; // Sin acción.

        addMouseListener(new MouseAdapter() { // Escucha clics.
            @Override
            public void mousePressed(MouseEvent e) { // Al presionar...
                if (!editable) {
                    return;
                } // Vista previa: no edita.
                requestFocusInWindow(); // El teclado (flechas) va al lienzo.
                seleccionado = buscarEn(coordX(e), coordY(e)); // Bloque bajo el clic.
                if (seleccionado == null) {
                    modo = "NADA";
                } // Clic en vacío.
                else if (enManija(seleccionado, coordX(e), coordY(e))) {
                    modo = "TAMANIO";
                } // Clic en la manija.
                else {
                    modo = "MOVER";
                    difX = coordX(e) - seleccionado.getX();
                    difY = coordY(e) - seleccionado.getY();
                } // Clic en el bloque.
                repaint(); // Redibuja la selección.
                avisarSeleccion(); // Avisa a la ventana.
            } // Fin de mousePressed.

            @Override
            public void mouseClicked(MouseEvent e) { // Al hacer doble clic...
                if (!editable) {
                    return;
                } // Vista previa: no edita.
                if (e.getClickCount() == 2) { // Doble clic.
                    ElementoOficio el = buscarEn(coordX(e), coordY(e)); // Bloque bajo el clic.
                    if (el != null && "TEXTO".equals(el.getTipo())) {
                        editarTexto(el);
                    } // Edita el texto.
                } // Fin de doble clic.
            } // Fin de mouseClicked.
            @Override
            public void mouseReleased(MouseEvent e) { // Al soltar...
                guiaX = null; // Sin guía vertical.
                guiaY = null; // Sin guía horizontal.
                arrastrando = false; // El próximo arrastre guarda su antes.
                repaint(); // Borra las guías.
                avisarSeleccion(); // Sincroniza botones de la ventana.
            } // Fin de mouseReleased.
        }); // Fin del listener de clics.

        addMouseMotionListener(new MouseAdapter() { // Escucha arrastres.
            @Override
            public void mouseDragged(MouseEvent e) { // Al arrastrar...
                if (!editable) {
                    return;
                } // Vista previa: no edita.
                if (seleccionado == null) {
                    return;
                } // Nada seleccionado.
                if (!arrastrando) { registrarHistorial(); arrastrando = true; } // Guarda el antes una sola vez.
                if ("MOVER".equals(modo)) { // Mover...
                    seleccionado.setX(coordX(e) - difX); // Nueva izquierda.
                    seleccionado.setY(coordY(e) - difY); // Nueva arriba.
                    GuiaAlineacion.Resultado ajuste = GuiaAlineacion.ajustar(seleccionado, elementos,
                            METAS_X, METAS_Y); // Se pega a bordes y centros cercanos.
                    seleccionado.setX(ajuste.x); // Izquierda ajustada.
                    seleccionado.setY(ajuste.y); // Arriba ajustada.
                    guiaX = ajuste.guiaX; // Guía vertical activa.
                    guiaY = ajuste.guiaY; // Guía horizontal activa.
                } else if ("TAMANIO".equals(modo)) { // Cambiar tamaño...
                    seleccionado.setAncho(Math.max(20, coordX(e) - seleccionado.getX())); // Nuevo ancho.
                    seleccionado.setAlto(Math.max(20, coordY(e) - seleccionado.getY())); // Nuevo alto.
                } // Fin del modo.
                repaint(); // Redibuja mientras se arrastra.
            } // Fin de mouseDragged.
        }); // Fin del listener de arrastres.
        instalarAtajos(); // Ctrl+Z / Ctrl+Y en toda la ventana.
    } // Fin del constructor.

    // Devuelve los elementos (el editor los mueve).
    public List<ElementoOficio> getElementos() { // Lectura.
        return elementos; // Lista actual.
    } // Fin de getElementos.

    // Devuelve el bloque seleccionado (null si ninguno).
    public ElementoOficio getSeleccionado() { // Lectura.
        return seleccionado; // Bloque actual.
    } // Fin de getSeleccionado.

    // Registra el aviso que se llama al cambiar la selección (la ventana actualiza
    // sus controles).
    public void setAlCambiarSeleccion(Runnable aviso) { // Aviso.
        this.alCambiarSeleccion = aviso; // Guarda el aviso.
    } // Fin de setAlCambiarSeleccion.

    // Llama al aviso de selección, si hay uno registrado.
    private void avisarSeleccion() { // Aviso.
        if (alCambiarSeleccion != null) {
            alCambiarSeleccion.run();
        } // Llama al aviso.
    } // Fin de avisarSeleccion.

    // Activa o desactiva la edición (la vista previa no edita).
    public void setEditable(boolean editable) { // Edición.
        if (this.editable == editable) {
            return;
        } // Vista previa: no edita.
        this.editable = editable; // Guarda el modo.
    } // Fin de setEditable.

    // Foto del alumno para la vista previa (nombre del archivo en datos/fotos/).
    public void setRutaFoto(String rutaFoto) { // Foto.
        this.rutaFoto = rutaFoto; // Guarda el nombre.
        repaint(); // Redibuja con la foto.
    } // Fin de setRutaFoto.

    // Cambia la alineación del texto seleccionado (solo TEXTO).
    public void setAlineacionSeleccionada(String alineacion) { // Alineación nueva.
        if (seleccionado == null || !"TEXTO".equals(seleccionado.getTipo())) {
            return;
        } // No es texto.
        if (alineacion.equals(seleccionado.getAlineacion())) { return; } // Sin cambio.
        registrarHistorial(); // Guarda el antes.
        seleccionado.setAlineacion(alineacion); // Aplica.
        repaint(); // Redibuja.
    } // Fin de setAlineacionSeleccionada.

    // Cambia el tamaño de letra del texto seleccionado (solo TEXTO).
    public void setTamanoSeleccionado(int tamano) { // Tamaño nuevo.
        if (seleccionado == null || !"TEXTO".equals(seleccionado.getTipo())) {
            return;
        } // No es texto.
        if (tamano == seleccionado.getTamano()) { return; } // Sin cambio.
        registrarHistorial(); // Guarda el antes.
        seleccionado.setTamano(tamano); // Aplica.
        repaint(); // Redibuja.
    } // Fin de setTamanoSeleccionado.

    // Cambia la negrita del texto seleccionado (solo TEXTO).
    public void setNegritaSeleccionada(boolean negrita) { // Negrita nueva.
        if (seleccionado == null || !"TEXTO".equals(seleccionado.getTipo())) {
            return;
        } // No es texto.
        if (negrita == seleccionado.isNegrita()) { return; } // Sin cambio.
        registrarHistorial(); // Guarda el antes.
        seleccionado.setNegrita(negrita); // Aplica.
        repaint(); // Redibuja.
    } // Fin de setNegritaSeleccionada.

    // Cambia el color del texto seleccionado (solo TEXTO).
    public void setColorSeleccionado(String color) { // Color nuevo.
        if (seleccionado == null || !"TEXTO".equals(seleccionado.getTipo())) {
            return;
        } // No es texto.
        if (color.equals(seleccionado.getColor())) { return; } // Sin cambio.
        registrarHistorial(); // Guarda el antes.
        seleccionado.setColor(color); // Aplica.
        repaint(); // Redibuja.
    } // Fin de setColorSeleccionado.

    // Reemplaza los [DATOS] del diseño por los valores reales del alumno.
    public void aplicarDatos(java.util.Map<String, String> datos) { // Valores.
        for (ElementoOficio el : elementos) { // Recorre los bloques.
            if (!"TEXTO".equals(el.getTipo())) {
                continue;
            } // Solo textos.
            String texto = el.getTexto(); // Texto actual.
            for (java.util.Map.Entry<String, String> e : datos.entrySet()) { // Recorre los datos.
                texto = texto.replace("[" + e.getKey() + "]", e.getValue() == null ? "" : e.getValue()); // Reemplaza.
            } // Fin de datos.
            el.setTexto(texto); // Guarda el texto lleno.
        } // Fin del recorrido.
        repaint(); // Redibuja.
    } // Fin de aplicarDatos.

    // Guarda el diseño actual en disco.
    public void guardarDiseno() throws Exception { // Lanza Exception si falla I/O.
        DisenoCredencialArchivo.guardar(elementos); // Escribe el archivo.
    } // Fin de guardarDiseno.

    // Agrega una imagen al diseño (la copia a la carpeta externa de diseños).
    public void agregarImagen(File origen) throws Exception { // Lanza Exception si falla I/O.
        File carpeta = RutasDiseno.carpetaImagenes("credencial"); // Carpeta externa de imágenes de la credencial.
        String nombre = System.currentTimeMillis() + "_" + origen.getName(); // Nombre único.
        File destino = new File(carpeta, nombre); // Archivo destino.
        Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING); // Copia el PNG.
        ElementoOficio el = new ElementoOficio(); // Bloque vacío.
        el.setTipo("IMAGEN"); // Es imagen.
        el.setRutaImagen(RutasDiseno.rutaTexto(destino)); // Ruta guardada.
        el.setX(300); // Posición inicial.
        el.setY(200); // Posición inicial.
        el.setAncho(200); // Ancho inicial.
        el.setAlto(150); // Alto inicial.
        registrarHistorial(); // Guarda el antes.
        elementos.add(el); // Agrega el bloque.
        seleccionado = el; // Lo deja seleccionado.
        repaint(); // Redibuja.
        avisarSeleccion(); // Avisa a la ventana.
    } // Fin de agregarImagen.

    // Gira 90 grados el bloque seleccionado (solo imágenes).
    public void rotarSeleccionado() { // Giro.
        if (seleccionado == null || !"IMAGEN".equals(seleccionado.getTipo())) {
            return;
        } // Nada que girar.
        registrarHistorial(); // Guarda el antes.
        seleccionado.setRotacion((seleccionado.getRotacion() + 90) % 360); // Suma 90 grados.
        repaint(); // Redibuja.
    } // Fin de rotarSeleccionado.

    // Elimina el bloque seleccionado.
    public void eliminarSeleccionado() { // Borrado.
        if (seleccionado == null) {
            return;
        } // Nada que borrar.
        registrarHistorial(); // Guarda el antes.
        elementos.remove(seleccionado); // Quita el bloque.
        seleccionado = null; // Nada seleccionado.
        repaint(); // Redibuja.
        avisarSeleccion(); // Avisa a la ventana.
    } // Fin de eliminarSeleccionado.

    // Edita el texto de un bloque con un diálogo de varias líneas.
    private void editarTexto(ElementoOficio el) { // Editor.
        JTextArea area = new JTextArea(el.getTexto(), 8, 40); // Área con el texto actual.
        area.setLineWrap(true); // Salto de línea automático.
        area.setWrapStyleWord(true); // Corta por palabras.
        int ok = JOptionPane.showConfirmDialog(this, new JScrollPane(area), "Editar texto",
                JOptionPane.OK_CANCEL_OPTION); // Diálogo.
        if (ok == JOptionPane.OK_OPTION && !area.getText().equals(el.getTexto())) { // Si cambió...
            registrarHistorial(); // Guarda el antes.
            el.setTexto(area.getText()); // Texto nuevo.
            repaint(); // Redibuja.
        } // Guarda el texto nuevo.
    } // Fin de editarTexto.

    // Guarda una copia del diseño actual para poder deshacer el cambio que viene.
    private void registrarHistorial() { // Antes de cada cambio.
        if (editable) { historial.registrar(elementos); } // Solo en el diseñador.
    } // Fin de registrarHistorial.

    // Deshace el último cambio del diseño (Ctrl+Z).
    public void deshacer() { // Paso atrás.
        if (!editable) { return; } // Vista previa: no edita.
        List<ElementoOficio> anterior = historial.deshacer(elementos); // Diseño anterior.
        if (anterior == null) { return; } // Nada que deshacer.
        elementos = anterior; // Restaura el diseño.
        seleccionado = null; // Nada seleccionado.
        repaint(); // Redibuja.
        avisarSeleccion(); // Avisa a la ventana.
    } // Fin de deshacer.

    // Rehace el cambio que se había deshecho (Ctrl+Y).
    public void rehacer() { // Paso adelante.
        if (!editable) { return; } // Vista previa: no edita.
        List<ElementoOficio> siguiente = historial.rehacer(elementos); // Diseño rehecho.
        if (siguiente == null) { return; } // Nada que rehacer.
        elementos = siguiente; // Restaura el diseño.
        seleccionado = null; // Nada seleccionado.
        repaint(); // Redibuja.
        avisarSeleccion(); // Avisa a la ventana.
    } // Fin de rehacer.

    // Vuelve al diseño de fábrica (se puede deshacer con Ctrl+Z).
    public void restablecerDiseno() { // Diseño base.
        if (!editable) { return; } // Vista previa: no edita.
        registrarHistorial(); // Guarda el actual por si se arrepiente.
        elementos = crearDisenoBase(); // Diseño de fábrica.
        seleccionado = null; // Nada seleccionado.
        repaint(); // Redibuja.
        avisarSeleccion(); // Avisa a la ventana.
    } // Fin de restablecerDiseno.

    // Trae el bloque seleccionado al frente de todos (capa superior).
    public void traerAlFrente() { // Capa al frente.
        if (!editable || seleccionado == null) { return; } // Nada que mover de capa.
        registrarHistorial(); // Guarda el antes.
        elementos.remove(seleccionado); // Lo quita de su lugar.
        elementos.add(seleccionado); // Lo pone hasta arriba (se dibuja al final).
        repaint(); // Redibuja.
        avisarSeleccion(); // Avisa a la ventana.
    } // Fin de traerAlFrente.

    // Envía el bloque seleccionado atrás de todos (capa inferior).
    public void enviarAtras() { // Capa atrás.
        if (!editable || seleccionado == null) { return; } // Nada que mover de capa.
        registrarHistorial(); // Guarda el antes.
        elementos.remove(seleccionado); // Lo quita de su lugar.
        elementos.add(0, seleccionado); // Lo pone hasta abajo (se dibuja primero).
        repaint(); // Redibuja.
        avisarSeleccion(); // Avisa a la ventana.
    } // Fin de enviarAtras.

    // Duplica el bloque seleccionado, corrido un poco para que se vea (Ctrl+D).
    public void duplicarSeleccionado() { // Copia del bloque.
        if (!editable || seleccionado == null) { return; } // Nada que duplicar.
        registrarHistorial(); // Guarda el antes.
        ElementoOficio copia = HistorialDiseno.copiarElemento(seleccionado); // Copia completa.
        copia.setX(copia.getX() + 20); // Corrido a la derecha.
        copia.setY(copia.getY() + 20); // Corrido hacia abajo.
        elementos.add(copia); // Agrega la copia al frente.
        seleccionado = copia; // La copia queda seleccionada.
        repaint(); // Redibuja.
        avisarSeleccion(); // Avisa a la ventana.
    } // Fin de duplicarSeleccionado.

    // Mueve el bloque seleccionado con las flechas (1 px, o 10 con Shift).
    private void moverConFlecha(int dx, int dy) { // Ajuste fino con teclado.
        if (!editable || seleccionado == null) { return; } // Nada que mover.
        long ahora = System.currentTimeMillis(); // Momento actual.
        if (bloqueFlecha != seleccionado || ahora - ultimaFlecha > 1000) { // Ráfaga nueva...
            registrarHistorial(); // ...guarda el antes una sola vez.
            bloqueFlecha = seleccionado; // Bloque de esta ráfaga.
        } // Fin de ráfaga nueva.
        ultimaFlecha = ahora; // Marca el momento.
        seleccionado.setX(seleccionado.getX() + dx); // Mueve en X.
        seleccionado.setY(seleccionado.getY() + dy); // Mueve en Y.
        repaint(); // Redibuja.
    } // Fin de moverConFlecha.

    // Cambia el acercamiento del diseñador (0.5 a 2.0; no afecta el diseño).
    public void setZoom(double zoom) { // Zoom nuevo.
        this.zoom = Math.max(0.5, Math.min(2.0, zoom)); // Entre 50% y 200%.
        setPreferredSize(new Dimension((int) (ANCHO * this.zoom), (int) (ALTO * this.zoom))); // Tamaño en pantalla.
        revalidate(); // Avisa al desplazamiento.
        repaint(); // Redibuja.
    } // Fin de setZoom.

    // Devuelve el acercamiento actual (1.0 = 100%).
    public double getZoom() { return zoom; } // Zoom actual.

    // Coordenada X del ratón en la hoja, ya dividida entre el zoom.
    private int coordX(MouseEvent e) { return (int) (e.getX() / zoom); } // X de la hoja.

    // Coordenada Y del ratón en la hoja, ya dividida entre el zoom.
    private int coordY(MouseEvent e) { return (int) (e.getY() / zoom); } // Y de la hoja.

    // Dice si hay un cambio que deshacer (para el botón de la ventana).
    public boolean puedeDeshacer() { return historial.puedeDeshacer(); } // Hay paso atrás.

    // Dice si hay un cambio que rehacer (para el botón de la ventana).
    public boolean puedeRehacer() { return historial.puedeRehacer(); } // Hay paso adelante.

    // Atajos de teclado del diseñador: Ctrl+Z deshace, Ctrl+Y rehace.
    private void instalarAtajos() { // Teclas en toda la ventana.
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control Z"), "deshacer"); // Ctrl+Z.
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control Y"), "rehacer"); // Ctrl+Y.
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control shift Z"), "rehacer"); // Ctrl+Shift+Z.
        getActionMap().put("deshacer", new AbstractAction() { // Acción deshacer.
            @Override
            public void actionPerformed(ActionEvent e) { deshacer(); } // Deshace el último cambio.
        }); // Fin de la acción.
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control D"), "duplicar"); // Ctrl+D.
        getActionMap().put("duplicar", new AbstractAction() { // Acción duplicar.
            @Override
            public void actionPerformed(ActionEvent e) { duplicarSeleccionado(); } // Duplica el bloque.
        }); // Fin de la acción.
        // Flechas: mueven el bloque seleccionado (con Shift, de 10 en 10).
        String[] teclas = { "UP", "DOWN", "LEFT", "RIGHT" }; // Flechas del teclado.
        int[][] pasos = { { 0, -1 }, { 0, 1 }, { -1, 0 }, { 1, 0 } }; // Paso de cada flecha.
        for (int i = 0; i < teclas.length; i++) { // Cada flecha.
            final int dx = pasos[i][0]; // Paso en X.
            final int dy = pasos[i][1]; // Paso en Y.
            getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(teclas[i]), "flecha" + teclas[i]); // Flecha sola.
            getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("shift " + teclas[i]),
                    "flechaRapida" + teclas[i]); // Flecha con Shift.
            getActionMap().put("flecha" + teclas[i], new AbstractAction() { // Acción flecha.
                @Override
                public void actionPerformed(ActionEvent e) { moverConFlecha(dx, dy); } // Mueve 1 px.
            }); // Fin de la acción.
            getActionMap().put("flechaRapida" + teclas[i], new AbstractAction() { // Acción flecha rápida.
                @Override
                public void actionPerformed(ActionEvent e) { moverConFlecha(dx * 10, dy * 10); } // Mueve 10 px.
            }); // Fin de la acción.
        } // Fin de flechas.
        getActionMap().put("rehacer", new AbstractAction() { // Acción rehacer.
            @Override
            public void actionPerformed(ActionEvent e) { rehacer(); } // Rehace el cambio deshecho.
        }); // Fin de la acción.
    } // Fin de instalarAtajos.

    // Busca el bloque de más arriba bajo un punto (null si no hay ninguno).
    private ElementoOficio buscarEn(int x, int y) { // Búsqueda.
        for (int i = elementos.size() - 1; i >= 0; i--) { // Del último al primero.
            ElementoOficio el = elementos.get(i); // Bloque actual.
            if (x >= el.getX() && x <= el.getX() + el.getAncho() && y >= el.getY() && y <= el.getY() + el.getAlto()) {
                return el;
            } // Dentro.
        } // Fin del recorrido.
        return null; // Ninguno.
    } // Fin de buscarEn.

    // Dice si un punto cae en la manija de tamaño del bloque.
    private boolean enManija(ElementoOficio el, int x, int y) { // Manija.
        int mx = el.getX() + el.getAncho() - TAM_MANIJA; // Esquina izquierda de la manija.
        int my = el.getY() + el.getAlto() - TAM_MANIJA; // Esquina superior de la manija.
        return x >= mx && x <= mx + TAM_MANIJA && y >= my && y <= my + TAM_MANIJA; // Dentro de la manija.
    } // Fin de enManija.

    // Dibuja la hoja: cada elemento y la selección.
    @Override
    protected void paintComponent(Graphics g) { // Dibujo.
        super.paintComponent(g); // Limpia el panel.
        Graphics2D g2 = (Graphics2D) g; // Dibujo con giro.
        if (editable && zoom != 1.0) { g2.scale(zoom, zoom); } // Acercamiento del diseñador.
        for (ElementoOficio el : elementos) { // Recorre los bloques.
            if ("IMAGEN".equals(el.getTipo())) {
                dibujarImagen(g2, el);
            } // Imagen.
            else {
                dibujarTexto(g2, el);
            } // Texto.
        } // Fin del recorrido.
        if (seleccionado != null) { // Si hay selección...
            g2.setColor(Color.BLUE); // Borde azul.
            g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[] { 5 }, 0)); // Trazo
                                                                                                                     // punteado.
            g2.drawRect(seleccionado.getX(), seleccionado.getY(), seleccionado.getAncho(), seleccionado.getAlto()); // Borde
                                                                                                                    // del
                                                                                                                    // bloque.
            g2.fillRect(seleccionado.getX() + seleccionado.getAncho() - TAM_MANIJA,
                    seleccionado.getY() + seleccionado.getAlto() - TAM_MANIJA, TAM_MANIJA, TAM_MANIJA); // Manija.
        } // Fin de selección.
        if (editable) { // Solo en el diseñador, nunca en vista previa ni impresión.
            GuiaAlineacion.dibujarBordeHoja(g2, 10, 10, 350, 500); // Borde del reverso.
            GuiaAlineacion.dibujarBordeHoja(g2, 370, 10, 350, 500); // Borde del anverso.
            GuiaAlineacion.dibujarGuias(g2, guiaX, guiaY, ANCHO, ALTO); // Guías al arrastrar.
        } // Fin de ayudas visuales.
    } // Fin de paintComponent.

    // Dibuja una imagen con su giro (0 = sin giro). "[FOTO]" es la foto del alumno.
    private void dibujarImagen(Graphics2D g2, ElementoOficio el) { // Dibujo de imagen.
        if ("[FOTO]".equals(el.getRutaImagen())) { // Foto del alumno...
            BufferedImage foto = null; // Foto cargada.
            if (rutaFoto != null && !rutaFoto.isEmpty()) { // Si hay foto en la vista previa...
                try { foto = ImageIO.read(new File("datos/fotos/" + rutaFoto)); } catch (Exception ex) { foto = null; } // Lee la foto o queda en null.
            } // Fin de lectura.
            if (foto != null) { // Si cargó...
                dibujarConGiro(g2, el, foto); // Dibuja la foto.
            } else { // Sin foto (diseñador o alumno sin foto)...
                g2.setColor(new Color(230, 230, 230)); // Gris claro.
                g2.fillRect(el.getX(), el.getY(), el.getAncho(), el.getAlto()); // Recuadro vacío.
                g2.setColor(Color.GRAY); // Texto gris.
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Fuente del aviso.
                FontMetrics fm = g2.getFontMetrics(); // Medidas de la fuente.
                g2.drawString("FOTO", el.getX() + (el.getAncho() - fm.stringWidth("FOTO")) / 2,
                        el.getY() + el.getAlto() / 2); // Aviso al centro del recuadro.
            } // Fin de dibujo.
            return; // Foto resuelta.
        } // Fin de foto.
        BufferedImage img = cargarImagen(el.getRutaImagen()); // Carga el PNG.
        if (img == null) {
            return;
        } // Sin imagen, no dibuja nada.
        dibujarConGiro(g2, el, img); // Dibuja la imagen.
    } // Fin de dibujarImagen.

    // Dibuja una imagen aplicando su giro sobre su centro.
    private void dibujarConGiro(Graphics2D g2, ElementoOficio el, BufferedImage img) { // Dibujo con giro.
        AffineTransform antes = g2.getTransform(); // Guarda la posición actual.
        if (el.getRotacion() != 0) { // Si tiene giro...
            g2.rotate(Math.toRadians(el.getRotacion()), el.getX() + el.getAncho() / 2.0,
                    el.getY() + el.getAlto() / 2.0); // Gira sobre su centro.
        } // Fin del giro.
        g2.drawImage(img, el.getX(), el.getY(), el.getAncho(), el.getAlto(), this); // Dibuja la imagen.
        g2.setTransform(antes); // Restaura la posición.
    } // Fin de dibujarConGiro.

    // Carga un PNG desde los recursos o desde un archivo; null si falla.
    private BufferedImage cargarImagen(String ruta) { // Ruta del PNG.
        try { // Intenta cargar.
            InputStream in = getClass().getResourceAsStream(ruta); // Busca en los recursos.
            if (in != null) {
                return ImageIO.read(in);
            } // Lo encontró en el jar.
            return ImageIO.read(new File(ruta)); // Lo busca como archivo.
        } catch (Exception ex) { // No existe o está roto...
            return null; // ...sin imagen.
        } // Fin del catch.
    } // Fin de cargarImagen.

    // Color del texto: negro, rojo (nombre de la credencial) o dorado (tipo).
    private Color colorDe(ElementoOficio el) { // Color.
        if ("ROJO".equals(el.getColor())) { return new Color(193, 39, 79); } // Rojo del nombre.
        if ("DORADO".equals(el.getColor())) { return new Color(176, 141, 87); } // Dorado del tipo.
        return Color.BLACK; // Negro por defecto.
    } // Fin de colorDe.

    // Una palabra con su estilo (normal o negrita).
    private static class Palabra { // Palabra.
        String texto; // Texto sin asteriscos.
        boolean negrita; // Si va en negrita.

        Palabra(String texto, boolean negrita) {
            this.texto = texto;
            this.negrita = negrita;
        } // Constructor.
    } // Fin de Palabra.

    // Dibuja un texto con salto de línea, justificado y su interlineado.
    // Las partes entre *asteriscos* se dibujan en negrita.
    // PASO 94: la fuente se achica sola si la palabra más larga no cabe en el
    // ancho del bloque (a 38pt "PROFESIONALES" se salía de la tarjeta).
    private void dibujarTexto(Graphics2D g2, ElementoOficio el) { // Dibujo de texto.
        int tamano = ajustarTamano(g2, el); // Tamaño que cabe.
        Font fuenteNormal = FuentesOficio.regular(tamano); // Montserrat normal.
        Font fuenteNegrita = FuentesOficio.bold(tamano); // Montserrat negrita.
        Font fuenteBase = el.isNegrita() ? fuenteNegrita : fuenteNormal; // Fuente del bloque.
        g2.setFont(fuenteBase); // Aplica la fuente base.
        g2.setColor(colorDe(el)); // Color del texto.
        FontMetrics fm = g2.getFontMetrics(); // Medidas de la fuente base.
        int altoLinea = (int) (fm.getHeight() * el.getInterlineado()); // Alto de cada renglón.
        int y = el.getY() + fm.getAscent(); // Primera línea (base del texto).
        for (String parrafo : el.getTexto().split("\n")) { // Un párrafo por renglón \n.
            List<Palabra> palabras = dividirPalabras(parrafo, el.isNegrita()); // Palabras con su estilo.
            List<List<Palabra>> lineas = envolver(palabras, g2, fuenteNormal, fuenteNegrita, el.getAncho()); // Corta al
                                                                                                             // ancho.
            for (int i = 0; i < lineas.size(); i++) { // Recorre las líneas.
                boolean ultima = i == lineas.size() - 1; // Última del párrafo.
                dibujarLinea(g2, lineas.get(i), fuenteNormal, fuenteNegrita, el, y, ultima); // Dibuja la línea.
                y += altoLinea; // Baja al siguiente renglón.
            } // Fin de líneas.
        } // Fin de párrafos.
    } // Fin de dibujarTexto.

    // Baja el tamaño de letra hasta que la palabra más larga quepa en el ancho
    // del bloque (el envolver corta por palabras, así que solo una palabra muy
    // larga puede salirse; esa es la que se mide).
    private int ajustarTamano(Graphics2D g2, ElementoOficio el) { // Ajuste.
        int tamano = el.getTamano(); // Tamaño del bloque.
        while (tamano > 8) { // No baja de 8.
            Font normal = FuentesOficio.regular(tamano); // Fuente normal de ese tamaño.
            Font negrita = FuentesOficio.bold(tamano); // Fuente negrita de ese tamaño.
            int maxAncho = 0; // Palabra más ancha.
            for (String parrafo : el.getTexto().split("\n")) { // Cada párrafo...
                for (String palabra : parrafo.replace("*", "").split(" ")) { // Cada palabra...
                    if (palabra.isEmpty()) { continue; } // Vacía.
                    int ancho = Math.max(g2.getFontMetrics(normal).stringWidth(palabra),
                            g2.getFontMetrics(negrita).stringWidth(palabra)); // Ancho mayor (normal o negrita).
                    if (ancho > maxAncho) { maxAncho = ancho; } // Guarda la mayor.
                } // Fin de palabras.
            } // Fin de párrafos.
            if (maxAncho <= el.getAncho()) { break; } // Cabe.
            tamano--; // Prueba uno menos.
        } // Fin del ajuste.
        return tamano; // Tamaño que cabe.
    } // Fin de ajustarTamano.

    // Divide un párrafo en palabras; lo que va entre *asteriscos* queda en negrita.
    private List<Palabra> dividirPalabras(String parrafo, boolean baseNegrita) { // División.
        List<Palabra> palabras = new ArrayList<>(); // Palabras resultantes.
        String[] trozos = parrafo.split("\\*", -1); // Trozos entre asteriscos (conserva vacíos).
        for (int i = 0; i < trozos.length; i++) { // Recorre los trozos.
            boolean enNegrita = baseNegrita || (i % 2 == 1); // Impar = entre asteriscos.
            for (String palabra : trozos[i].split(" ")) { // Palabras del trozo.
                if (!palabra.isEmpty()) {
                    palabras.add(new Palabra(palabra, enNegrita));
                } // Agrega la palabra.
            } // Fin de palabras.
        } // Fin de trozos.
        if (palabras.isEmpty()) {
            palabras.add(new Palabra("", baseNegrita));
        } // Párrafo vacío.
        return palabras; // Devuelve las palabras.
    } // Fin de dividirPalabras.

    // Corta las palabras en líneas que quepan en el ancho (mide cada palabra con su
    // fuente).
    private List<List<Palabra>> envolver(List<Palabra> palabras, Graphics2D g2, Font fuenteNormal, Font fuenteNegrita,
            int ancho) { // Envoltura.
        List<List<Palabra>> lineas = new ArrayList<>(); // Líneas resultantes.
        List<Palabra> actual = new ArrayList<>(); // Línea en construcción.
        int anchoActual = 0; // Ancho de la línea en construcción.
        int anchoEspacio = g2.getFontMetrics(fuenteNormal).stringWidth(" "); // Ancho de un espacio.
        for (Palabra palabra : palabras) { // Recorre las palabras.
            Font fuente = palabra.negrita ? fuenteNegrita : fuenteNormal; // Fuente de la palabra.
            int anchoPalabra = g2.getFontMetrics(fuente).stringWidth(palabra.texto); // Ancho de la palabra.
            int extra = actual.isEmpty() ? 0 : anchoEspacio; // Espacio antes de la palabra.
            if (anchoActual + extra + anchoPalabra <= ancho) { // Cabe...
                actual.add(palabra); // ...la agrega.
                anchoActual += extra + anchoPalabra; // ...suma su ancho.
            } else { // No cabe...
                if (!actual.isEmpty()) {
                    lineas.add(actual);
                } // ...guarda la línea llena.
                actual = new ArrayList<>(); // ...empieza una nueva.
                actual.add(palabra); // ...con esta palabra.
                anchoActual = anchoPalabra; // ...su ancho.
            } // Fin de evaluación.
        } // Fin de palabras.
        if (!actual.isEmpty()) {
            lineas.add(actual);
        } // Guarda la última línea.
        if (lineas.isEmpty()) {
            lineas.add(new ArrayList<Palabra>());
        } // Párrafo vacío.
        return lineas; // Devuelve las líneas.
    } // Fin de envolver.

    // Dibuja una línea palabra por palabra, cada una con su fuente (justificado
    // reparte los huecos).
    private void dibujarLinea(Graphics2D g2, List<Palabra> linea, Font fuenteNormal, Font fuenteNegrita,
            ElementoOficio el, int y, boolean ultima) { // Una línea.
        int anchoEspacio = g2.getFontMetrics(fuenteNormal).stringWidth(" "); // Ancho de un espacio.
        int anchoTotal = 0; // Ancho de la línea.
        for (Palabra palabra : linea) { // Recorre las palabras.
            Font fuente = palabra.negrita ? fuenteNegrita : fuenteNormal; // Fuente de la palabra.
            anchoTotal += g2.getFontMetrics(fuente).stringWidth(palabra.texto) + anchoEspacio; // Suma palabra +
                                                                                               // espacio.
        } // Fin de palabras.
        if (!linea.isEmpty()) {
            anchoTotal -= anchoEspacio;
        } // Quita el último espacio.
        int x = el.getX(); // Empieza a la izquierda.
        int extra = 0; // Píxeles extra por hueco.
        if ("CENTRO".equals(el.getAlineacion())) { // Centrado...
            x = el.getX() + (el.getAncho() - anchoTotal) / 2; // ...al centro del bloque.
        } else if ("DERECHA".equals(el.getAlineacion())) { // Derecha...
            x = el.getX() + el.getAncho() - anchoTotal; // ...pegado a la derecha.
        } else if ("JUSTIFICADO".equals(el.getAlineacion()) && !ultima && linea.size() > 1) { // Justificado (no la
                                                                                              // última)...
            extra = (el.getAncho() - anchoTotal) / (linea.size() - 1); // ...extra por hueco.
        } // Fin de alineación.
        for (int i = 0; i < linea.size(); i++) { // Recorre las palabras.
            Palabra palabra = linea.get(i); // Palabra actual.
            g2.setFont(palabra.negrita ? fuenteNegrita : fuenteNormal); // Fuente de la palabra.
            g2.drawString(palabra.texto, x, y); // Dibuja la palabra.
            x += g2.getFontMetrics().stringWidth(palabra.texto) + anchoEspacio + extra; // Avanza.
        } // Fin de palabras.
    } // Fin de dibujarLinea.

    // Crea el diseño base copiado del ejemplo (Doc7.pdf, medidas en PASO 92).
    // Los textos entre [ ] se llenan con los datos del alumno al imprimir.
    private List<ElementoOficio> crearDisenoBase() { // Diseño inicial.
        List<ElementoOficio> lista = new ArrayList<>(); // Lista vacía.
        lista.add(imagen("/imagenes/credencial/onda_q.png", 10, 184, 171, 333)); // Onda Q del reverso.
        lista.add(imagen("/imagenes/credencial/logo_sep.png", 46, 34, 273, 65)); // Logo EDUCACIÓN.
        lista.add(imagen("/imagenes/credencial/escudo_qroo.png", 445, 36, 32, 50)); // Escudo Quintana Roo.
        lista.add(imagen("/imagenes/credencial/logo_quintanaroo.jpg", 492, 38, 138, 55)); // Logo QUINTANA ROO.
        lista.add(imagen("[FOTO]", 466, 101, 158, 183)); // Foto del alumno.
        lista.add(imagen("/imagenes/credencial/logo_seq_q.png", 211, 449, 145, 59)); // Logo Q SEQ.
        lista.add(imagen("/imagenes/credencial/barra_footer.png", 370, 467, 351, 42)); // Barra magenta del pie.
        lista.add(texto("SERVICIOS EDUCATIVOS DE QUINTANA ROO\nEDUCACIÓN MEDIA SUPERIOR Y SUPERIOR\nZONA NORTE",
                10, 129, 350, 55, 14, true, "CENTRO", 1.0, "NEGRO")); // Dependencia.
        lista.add(texto("[TIPO]", 10, 205, 350, 110, 38, true, "CENTRO", 1.3, "DORADO")); // Tipo grande del reverso.
        lista.add(texto("Fecha de Expedición", 16, 335, 165, 20, 12, false, "IZQUIERDA", 1.0, "NEGRO")); // Etiqueta expedición.
        lista.add(texto("Fecha de Vencimiento", 189, 335, 165, 20, 12, false, "IZQUIERDA", 1.0, "NEGRO")); // Etiqueta vencimiento.
        lista.add(texto("[EXPEDICION]", 16, 358, 165, 20, 13, true, "IZQUIERDA", 1.0, "NEGRO")); // Expedición.
        lista.add(texto("[VENCIMIENTO]", 189, 358, 165, 20, 13, true, "IZQUIERDA", 1.0, "NEGRO")); // Vencimiento.
        lista.add(texto("Cancún, Quintana Roo", 10, 474, 350, 20, 14, true, "CENTRO", 1.0, "NEGRO")); // Lugar.
        lista.add(texto("[NOMBRE1]", 370, 297, 350, 30, 24, true, "CENTRO", 1.0, "ROJO")); // Nombres.
        lista.add(texto("[NOMBRE2]", 370, 334, 350, 30, 22, true, "CENTRO", 1.0, "ROJO")); // Apellidos.
        lista.add(texto("[TIPO]", 370, 392, 350, 25, 19, true, "CENTRO", 1.0, "DORADO")); // Tipo del anverso.
        lista.add(texto("[FECHA_LARGA]", 370, 430, 350, 20, 13, false, "CENTRO", 1.0, "NEGRO")); // Fecha larga.
        return lista; // Devuelve el diseño.
    } // Fin de crearDisenoBase.

    // Crea un elemento de texto con sus medidas (atajo para el diseño base).
    private ElementoOficio texto(String contenido, int x, int y, int ancho, int alto, int tamano, boolean negrita,
            String alineacion, double interlineado, String color) { // Atajo.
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
        el.setColor(color); // Color.
        return el; // Devuelve el elemento.
    } // Fin de texto.

    // Crea un elemento de imagen con sus medidas (atajo para el diseño base).
    private ElementoOficio imagen(String ruta, int x, int y, int ancho, int alto) { // Atajo.
        ElementoOficio el = new ElementoOficio(); // Elemento vacío.
        el.setTipo("IMAGEN"); // Es imagen.
        el.setRutaImagen(ruta); // Ruta de la imagen.
        el.setX(x); // Posición izquierda.
        el.setY(y); // Posición superior.
        el.setAncho(ancho); // Ancho.
        el.setAlto(alto); // Alto.
        return el; // Devuelve el elemento.
    } // Fin de imagen.
} // Fin de la clase PanelDisenoCredencial.
