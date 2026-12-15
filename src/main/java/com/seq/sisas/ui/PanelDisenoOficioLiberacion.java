package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.ElementoOficio; // Bloque del diseño.
import com.seq.sisas.utilidad.DisenoOficioLiberacionArchivo; // Guarda y carga el diseño.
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
import java.io.IOException; // Error de lectura.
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
 * PanelDisenoOficioLiberacion: lienzo del oficio de liberación (hoja carta 700x960).
 * CONEXIONES:
 * - Dibuja los elementos de com.seq.sisas.modelo.ElementoOficio.
 * - Es mostrado por com.seq.sisas.ui.VentanaDisenoOficioLiberacion.
 * - Guarda el diseño con com.seq.sisas.utilidad.DisenoOficioLiberacionArchivo.
 */
public class PanelDisenoOficioLiberacion extends JPanel { // Hereda de JPanel.

    public static final int ANCHO = 700; // Ancho de la hoja.
    public static final int ALTO = 960; // Alto de la hoja.
    private static final int TAM_MANIJA = 12; // Tamaño de la manija de tamaño.

    private List<ElementoOficio> elementos; // Bloques del diseño.
    private BufferedImage membrete; // Imagen de fondo (membrete).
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
    private static final int[] METAS_X = { 0, 100, 350, 620, 700 }; // Bordes, centro y márgenes para pegarse.
    private static final int[] METAS_Y = { 0, 480, 960 }; // Bordes y centro para pegarse.
    

    public PanelDisenoOficioLiberacion() { // Constructor.
        setPreferredSize(new Dimension(ANCHO, ALTO)); // Tamaño de la hoja.
        setBackground(Color.WHITE); // Fondo blanco.
        setFocusable(true); // Recibe las flechas del teclado al hacer clic.
        List<ElementoOficio> guardado = DisenoOficioLiberacionArchivo.cargar(); // Diseño guardado.
        this.elementos = (guardado == null || guardado.isEmpty()) ? crearDisenoBase() : guardado; // Guardado o base.
        migrarDisenoV2(this.elementos); // Actualiza diseños viejos al texto nuevo (en memoria).
        this.membrete = cargarMembrete(); // Carga el PNG del membrete.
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

    // Reemplaza los [DATOS] del diseño por los valores reales del oficio.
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
        DisenoOficioLiberacionArchivo.guardar(elementos); // Escribe el archivo.
    } // Fin de guardarDiseno.

    // Agrega una imagen al diseño (la copia a la carpeta externa de diseños).
    public void agregarImagen(File origen) throws Exception { // Lanza Exception si falla I/O.
        File carpeta = RutasDiseno.carpetaImagenes("oficio"); // Carpeta externa de imágenes del oficio.
        String nombre = System.currentTimeMillis() + "_" + origen.getName(); // Nombre único.
        File destino = new File(carpeta, nombre); // Archivo destino.
        Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING); // Copia el PNG.
        ElementoOficio el = new ElementoOficio(); // Bloque vacío.
        el.setTipo("IMAGEN"); // Es imagen.
        el.setRutaImagen(RutasDiseno.rutaTexto(destino)); // Ruta guardada.
        el.setX(250); // Posición inicial.
        el.setY(400); // Posición inicial.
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

    // Cambia el membrete de fondo (lo copia a la carpeta externa de diseños).
    public void cambiarMembrete(File origen) throws Exception { // Lanza Exception si falla I/O.
        Files.copy(origen.toPath(), RutasDiseno.membrete().toPath(),
                StandardCopyOption.REPLACE_EXISTING); // Copia el PNG.
        this.membrete = cargarMembrete(); // Recarga el fondo.
        repaint(); // Redibuja.
    } // Fin de cambiarMembrete.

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

    // Carga el membrete: primero el personalizado externo, si no el viejo en datos/, si no el del programa.
    private BufferedImage cargarMembrete() { // Lectura del PNG.
        try { // Intenta cargar.
            File personalizado = RutasDiseno.membrete(); // Membrete externo.
            if (!personalizado.exists()) { personalizado = RutasDiseno.membreteViejo(); } // Compatibilidad con el viejo.
            if (personalizado.exists()) {
                return ImageIO.read(personalizado);
            } // Usa el personalizado.
            return ImageIO.read(getClass().getResourceAsStream("/imagenes/oficio_membrete_pag2.png")); // PNG del
                                                                                                       // membrete
                                                                                                       // original.
        } catch (IOException | IllegalArgumentException ex) { // No existe o está roto...
            return null; // ...sin fondo, la hoja queda blanca.
        } // Fin del catch.
    } // Fin de cargarMembrete.

    // Dibuja la hoja: membrete, cada elemento y la selección.
    @Override
    protected void paintComponent(Graphics g) { // Dibujo.
        super.paintComponent(g); // Limpia el panel.
        Graphics2D g2 = (Graphics2D) g; // Dibujo con giro.
        if (editable && zoom != 1.0) { g2.scale(zoom, zoom); } // Acercamiento del diseñador.
        if (membrete != null) {
            g2.drawImage(membrete, 0, 0, ANCHO, ALTO, this);
        } // Membrete a toda la hoja.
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
            GuiaAlineacion.dibujarBordeHoja(g2, 0, 0, ANCHO, ALTO); // Borde de la hoja.
            GuiaAlineacion.dibujarMargenes(g2, new int[] { 100, 620 }, ALTO); // Márgenes de texto.
            GuiaAlineacion.dibujarGuias(g2, guiaX, guiaY, ANCHO, ALTO); // Guías al arrastrar.
        } // Fin de ayudas visuales.
    } // Fin de paintComponent.

    // Dibuja una imagen con su giro (0 = sin giro).
    private void dibujarImagen(Graphics2D g2, ElementoOficio el) { // Dibujo de imagen.
        BufferedImage img = cargarImagen(el.getRutaImagen()); // Carga el PNG.
        if (img == null) {
            return;
        } // Sin imagen, no dibuja nada.
        AffineTransform antes = g2.getTransform(); // Guarda la posición actual.
        if (el.getRotacion() != 0) { // Si tiene giro...
            g2.rotate(Math.toRadians(el.getRotacion()), el.getX() + el.getAncho() / 2.0,
                    el.getY() + el.getAlto() / 2.0); // Gira sobre su centro.
        } // Fin del giro.
        g2.drawImage(img, el.getX(), el.getY(), el.getAncho(), el.getAlto(), this); // Dibuja la imagen.
        g2.setTransform(antes); // Restaura la posición.
    } // Fin de dibujarImagen.

    // Color del texto: negro, rojo (nombre de la credencial) o dorado (tipo).
    private Color colorDe(ElementoOficio el) { // Color.
        if ("ROJO".equals(el.getColor())) { return new Color(193, 39, 79); } // Rojo del nombre.
        if ("DORADO".equals(el.getColor())) { return new Color(176, 141, 87); } // Dorado del tipo.
        return Color.BLACK; // Negro por defecto.
    } // Fin de colorDe.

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
    private void dibujarTexto(Graphics2D g2, ElementoOficio el) { // Dibujo de texto.
        Font fuenteNormal = FuentesOficio.regular(el.getTamano()); // Montserrat normal.
        Font fuenteNegrita = FuentesOficio.bold(el.getTamano()); // Montserrat negrita.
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

    // Migra diseños guardados con textos viejos al texto actual (PASO 112 y 114).
    // Solo toca el texto si encuentra el texto viejo; si el diseño ya es el
    // actual, no cambia nada (así no pelea con los movimientos del diseñador).
    // Corre en memoria; se guarda al cerrar el diseñador o pulsar Guardar.
    private void migrarDisenoV2(List<ElementoOficio> lista) { // Migración.
        boolean cambioV2 = false; // Cambio de texto y posiciones (PASO 112).
        boolean cambioV3 = false; // Cambio solo de texto (PASO 114).
        boolean tieneParrafo = false; // Si ya existe el párrafo del proyecto.
        for (ElementoOficio el : lista) { // Recorre los bloques.
            if (!"TEXTO".equals(el.getTipo())) { continue; } // Solo textos.
            String t = el.getTexto(); // Texto actual.
            if (t == null) { continue; } // Sin texto.
            if (t.contains("[PARRAFO PROYECTO]")) { tieneParrafo = true; } // Ya tiene el párrafo.
            // PASO 131: la frase completa con etiquetas, igual en todas las PCs.
            // Cubre el diseño de la oficina (sin etiqueta, coma suelta), el de
            // casa (etiquetas viejas sin negrita) y el texto base anterior.
            // Las comas van DENTRO de los asteriscos: fuera, el dibujo las
            // trata como palabra separada y salen lejos ("TUC5817 , ha").
            String fraseFinal = "de la [ETIQUETA ESPECIALIDAD] de *[ESPECIALIDAD],* con número de [ETIQUETA MATRÍCULA] *[MATRÍCULA],*"; // Frase correcta.
            String[] frasesViejas = { // Variantes guardadas en las PCs.
                "de la [ETIQUETA ESPECIALIDAD] de *[ESPECIALIDAD]*, con número de [ETIQUETA MATRÍCULA] *[MATRÍCULA]*,",
                "de la *[ESPECIALIDAD]* con número de *[matrícula o número de control]*,",
                "de la *[CARRERA O ESPECIALIDAD]* con número de *[matrícula o número de control]*,",
                "de la [ETIQUETA ESPECIALIDAD] de [ESPECIALIDAD], con número de [ETIQUETA MATRÍCULA] [MATRÍCULA],",
                "de la [ETIQUETA ESPECIALIDAD] de [ESPECIALIDAD] con número de [ETIQUETA MATRÍCULA] [MATRÍCULA]" }; // Variantes.
            for (String frase : frasesViejas) { // Busca cada variante.
                if (t.contains(frase)) { // Variante encontrada...
                    t = t.replace(frase, fraseFinal); // ...queda la frase con etiquetas.
                    cambioV3 = true; // Hubo cambio.
                } // Fin de la variante.
            } // Fin de las frases viejas.
            if (t.contains("C. [NOMBRE DEL ALUMNO],") && !t.contains("*C. [NOMBRE DEL ALUMNO]")) { // Nombre viejo...
                t = t.replace("C. [NOMBRE DEL ALUMNO],", "*C. [NOMBRE DEL ALUMNO],*"); // ...nombre en negrita.
                cambioV2 = true; // Hubo cambio.
            } // Fin del nombre.
            if (t.contains("[ETIQUETA ESPECIALIDAD] de [ESPECIALIDAD]")) { // Etiquetas viejas...
                t = t.replace("de la [ETIQUETA ESPECIALIDAD] de [ESPECIALIDAD] con número de [ETIQUETA MATRÍCULA] [MATRÍCULA]",
                        "de la *[CARRERA O ESPECIALIDAD]* con número de *[matrícula o número de control]*"); // ...etiquetas nuevas.
                cambioV2 = true; // Hubo cambio.
            } // Fin de etiquetas.
            if (t.contains("su [TIPO ABREV] como parte")) { // Tipo viejo...
                t = t.replace("su [TIPO ABREV] como parte de su preparación profesional,",
                        "su *[TIPO ABREV]* *como parte de su preparación profesional,*"); // ...tipo en negrita.
                cambioV2 = true; // Hubo cambio.
            } // Fin del tipo.
            if (t.contains("[NIVEL]") && !t.contains("*[NIVEL]*")) { // Nivel sin negrita...
                t = t.replace("[NIVEL]", "*[NIVEL]*"); // ...nivel en negrita.
                cambioV2 = true; // Hubo cambio.
            } // Fin del nivel.
            if (t.contains("Asunto: Carta de Liberación de [ASUNTO].")) { // Asunto viejo...
                t = t.replace("Asunto: Carta de Liberación de [ASUNTO].", "*Asunto:* Carta de Liberación de [ASUNTO]"); // ...etiqueta en negrita.
                cambioV2 = true; // Hubo cambio.
            } // Fin del asunto.
            if ("MCC/asbd".equals(t) && !el.isNegrita()) { // Iniciales viejas...
                el.setNegrita(true); // ...iniciales en negrita.
                cambioV2 = true; // Hubo cambio.
            } // Fin de iniciales.
            // PASO 114: fuera "de la [NIVEL]," y queda "alumno(a) de la [ESPECIALIDAD]" en negrita.
            // Se cubren las variantes del texto guardado (con o sin negrita, "carrera de",
            // "especialidad de") porque el diseño guardado puede traer el texto editado.
            String[] conNivel = { // Frases viejas con nivel.
                "de la *[NIVEL]*, de la carrera de [CARRERA O ESPECIALIDAD]",
                "de la *[NIVEL]*, de la especialidad de [CARRERA O ESPECIALIDAD]",
                "de la *[NIVEL]*, de la *[CARRERA O ESPECIALIDAD]*",
                "de la [NIVEL], de la carrera de [CARRERA O ESPECIALIDAD]",
                "de la [NIVEL], de la especialidad de [CARRERA O ESPECIALIDAD]",
                "de la [NIVEL], de la *[CARRERA O ESPECIALIDAD]*" }; // Variantes.
            for (String frase : conNivel) { // Busca cada variante.
                if (t.contains(frase)) { // Variante encontrada...
                    t = t.replace(frase, "de la *[ESPECIALIDAD]*"); // ...queda solo la especialidad en negrita.
                    cambioV3 = true; // Hubo cambio.
                } // Fin de la variante.
            } // Fin de las variantes con nivel.
            if (t.contains("de la *[NIVEL]*, ")) { // Nivel suelto que quede...
                t = t.replace("de la *[NIVEL]*, ", ""); // ...se quita.
                cambioV3 = true; // Hubo cambio.
            } // Fin del nivel suelto.
            if (t.contains("de la [NIVEL], ")) { // Nivel suelto sin negrita...
                t = t.replace("de la [NIVEL], ", ""); // ...se quita.
                cambioV3 = true; // Hubo cambio.
            } // Fin del nivel suelto sin negrita.
            String[] sinNivel = { // Frases sin nivel pero con etiqueta o sin negrita.
                "de la carrera de [CARRERA O ESPECIALIDAD]",
                "de la especialidad de [CARRERA O ESPECIALIDAD]",
                "de la [CARRERA O ESPECIALIDAD]" }; // Variantes.
            for (String frase : sinNivel) { // Busca cada variante.
                if (t.contains(frase)) { // Variante encontrada...
                    t = t.replace(frase, "de la *[ESPECIALIDAD]*"); // ...especialidad en negrita.
                    cambioV3 = true; // Hubo cambio.
                } // Fin de la variante.
            } // Fin de las variantes sin nivel.
            String[] matriculas = { // Matrícula con etiqueta en el texto guardado.
                "con número de matrícula [MATRÍCULA]",
                "con número de control [MATRÍCULA]" }; // Variantes.
            for (String frase : matriculas) { // Busca cada variante.
                if (t.contains(frase)) { // Variante encontrada...
                    t = t.replace(frase, "con número de *[matrícula o número de control]*"); // ...solo el número en negrita.
                    cambioV3 = true; // Hubo cambio.
                } // Fin de la variante.
            } // Fin de las matrículas.
            if (t.contains("*como parte de su preparación profesional,*")) { // Frase en negrita (PASO 114)...
                t = t.replace("*como parte de su preparación profesional,*", "como parte de su preparación profesional,"); // ...frase sin negrita.
                cambioV3 = true; // Hubo cambio.
            } // Fin de la frase.
            el.setTexto(t); // Guarda el texto migrado.
        } // Fin del recorrido.
        if (!cambioV2 && !cambioV3) { return; } // Diseño actual: no toca nada.
        if (cambioV2) { // Solo el texto viejo mueve posiciones (el párrafo ocupa lugar).
            for (ElementoOficio el : lista) { // Reacomoda los bloques de abajo.
                if (!"TEXTO".equals(el.getTipo()) || el.getTexto() == null) { continue; } // Solo textos.
                String t = el.getTexto(); // Texto.
                if (t.startsWith("Sin otro particular")) { el.setY(720); } // Cierre.
                else if (t.startsWith("A T E N T A M E N T E")) { el.setY(775); } // Atentamente.
                else if (t.contains("[NOMBRE DE LA FIRMA]")) { el.setY(845); } // Firma nombre.
                else if (t.contains("[CARGO DE LA FIRMA]")) { el.setY(867); } // Firma cargo.
                else if ("MCC/asbd".equals(t)) { el.setY(900); } // Iniciales.
            } // Fin del reacomodo.
            if (!tieneParrafo) { // Falta el párrafo del proyecto...
                lista.add(texto("[PARRAFO PROYECTO]", 100, 640, 520, 80, 14, false, "JUSTIFICADO", 1.5)); // ...lo agrega sin negrita.
            } // Fin del párrafo.
        } // Fin del reacomodo.
        for (ElementoOficio el : lista) { // El párrafo del proyecto va sin negrita (PASO 114).
            if ("TEXTO".equals(el.getTipo()) && el.getTexto() != null && el.getTexto().contains("[PARRAFO PROYECTO]")) { // Bloque del párrafo...
                el.setNegrita(false); // ...sin negrita.
            } // Fin del bloque.
        } // Fin del párrafo sin negrita.
    } // Fin de migrarDisenoV2.

    // Crea el diseño base copiado del docx de liberación (datos de ejemplo entre [ ]).
    private List<ElementoOficio> crearDisenoBase() { // Diseño inicial.
        List<ElementoOficio> lista = new ArrayList<>(); // Lista vacía.
        lista.add(texto("Oficio No. SEQ/DDGSEQ/CGAEZN/DIFDZN/[NÚMERO]/[AÑO]", 350, 130, 253, 20, 12, true, "DERECHA",
                1.0)); // Número de oficio.
        lista.add(texto("*Asunto:* Carta de Liberación de [ASUNTO]", 350, 152, 253, 20, 12, false, "DERECHA", 1.0)); // Asunto.
        lista.add(texto("Cancún, Quintana Roo, [FECHA OFICIO].", 350, 174, 253, 20, 12, false, "DERECHA", 1.0)); // Fecha
                                                                                                                 // del
                                                                                                                 // oficio.
        lista.add(texto("[LEMA ANUAL]", 100, 196, 520, 45, 12, true, "CENTRO", 1.0)); // Lema del año.
        lista.add(texto("[NOMBRE DESTINATARIO]\n[CARGO DESTINATARIO]\n[ESCUELA]", 100, 265, 520, 65, 14,
                true, "IZQUIERDA", 1.0)); // Destinatario.
        lista.add(texto("P R E S E N T E", 100, 345, 520, 20, 14, true, "IZQUIERDA", 1.0)); // Presente.
        lista.add(texto(
                "Me permito informarle, que [EL_LA] *C. [NOMBRE DEL ALUMNO],* [ALUMNO_A] de la [ETIQUETA ESPECIALIDAD] de *[ESPECIALIDAD],* con número de [ETIQUETA MATRÍCULA] *[MATRÍCULA],* ha concluido satisfactoriamente su *[TIPO ABREV]* como parte de su preparación profesional, en el área de [DEPARTAMENTO], cubriendo un total de [HORAS] horas, en un horario de [HORARIO] horas durante el periodo comprendido del [PERIODO].",
                100, 380, 520, 260, 14, false, "JUSTIFICADO", 1.5)); // Cuerpo del oficio.
        lista.add(texto("[PARRAFO PROYECTO]", 100, 640, 520, 80, 14, false, "JUSTIFICADO", 1.5)); // Párrafo del proyecto (sin negrita).
        lista.add(texto("Sin otro particular me es grato enviarle un cordial saludo.", 100, 720, 520, 20, 14, false,
                "JUSTIFICADO", 1.5)); // Cierre.
        lista.add(texto("A T E N T A M E N T E", 100, 775, 520, 20, 14, true, "CENTRO", 1.0)); // Atentamente.
        lista.add(texto("[NOMBRE DE LA FIRMA]", 100, 845, 520, 20, 14, true, "CENTRO", 1.0)); // Nombre de quien firma.
        lista.add(texto("[CARGO DE LA FIRMA]", 100, 867, 520, 45, 14, true, "CENTRO", 1.0)); // Cargo de quien firma.
        lista.add(texto("MCC/asbd", 100, 900, 200, 20, 10, true, "IZQUIERDA", 1.0)); // Iniciales.
        return lista; // Devuelve el diseño.
    } // Fin de crearDisenoBase.

    // Crea un elemento de texto con sus medidas (atajo para el diseño base).
    private ElementoOficio texto(String contenido, int x, int y, int ancho, int alto, int tamano, boolean negrita,
            String alineacion, double interlineado) { // Atajo.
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
} // Fin de la clase PanelDisenoOficioLiberacion.