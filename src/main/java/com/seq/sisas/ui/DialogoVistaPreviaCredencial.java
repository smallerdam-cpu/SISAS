package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.Estudiante; // Entidad de alumno.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Color; // Color de fondo del visor.
import java.awt.Dimension; // Medidas fijas.
import java.awt.Graphics; // Lápiz de impresión.
import java.awt.Graphics2D; // Lápiz avanzado de impresión.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import java.awt.print.PageFormat; // Formato de página de la impresora.
import java.awt.print.Printable; // Interfaz de documento imprimible.
import java.awt.print.PrinterException; // Error de impresión.
import java.awt.print.PrinterJob; // Trabajo de impresión del sistema.
import java.time.LocalDate; // Fechas de ingreso, fin y hoy.
import java.util.HashMap; // Datos de la credencial.
import java.util.Map; // Mapa de datos.
import javax.swing.JButton; // Botón.
import javax.swing.JFrame; // Ventana padre.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JScrollPane; // Scroll para la hoja.

/**
 * DialogoVistaPreviaCredencial: muestra la credencial del alumno y la imprime
 * tal cual se ve (WYSIWYG). Arma los datos desde el registro: foto, nombre en
 * dos renglones, tipo de servicio, mes/año de expedición y vencimiento.
 * PASO 94: la vista previa ya no usa el diseño fijo (PanelCredencial), usa el
 * diseño guardado del mini-paint (PanelDisenoCredencial): lo que se ve en
 * "Diseñar Credencial" es lo que sale al imprimir. Si no hay diseño guardado,
 * el panel usa el diseño base.
 * PASO 96: la impresión sale a medida real (cada cara 7 cm x 10 cm), ya no
 * ajustada a toda la hoja.
 * CONEXIONES:
 * - Es abierto por com.seq.sisas.ui.VentanaGestionEstudiantes (menú ⋮, "Credencial").
 * - Contiene y dibuja com.seq.sisas.ui.PanelDisenoCredencial.
 */
public class DialogoVistaPreviaCredencial extends JFrame { // Hereda de JFrame (con minimizar).

    private static final String[] MESES = { "enero", "febrero", "marzo", "abril", "mayo", "junio", "julio",
            "agosto", "septiembre", "octubre", "noviembre", "diciembre" }; // Meses en minúscula.
    private static final String[] MESES_MAYUS = { "ENERO", "FEBRERO", "MARZO", "ABRIL", "MAYO", "JUNIO", "JULIO",
            "AGOSTO", "SEPTIEMBRE", "OCTUBRE", "NOVIEMBRE", "DICIEMBRE" }; // Meses en mayúscula.

    private PanelDisenoCredencial panel; // Hoja de la credencial (diseño guardado).

    // Constructor: recibe el alumno y arma su credencial.
    public DialogoVistaPreviaCredencial(JFrame owner, Estudiante estudiante) { // Recibe datos.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo este visor.
        setTitle("Vista Previa - Credencial"); // Título del visor.
        setSize(820, 640); // Tamaño del visor.
        setLocationRelativeTo(owner); // Centra sobre el padre.

        Map<String, String> datos = armarDatos(estudiante); // Datos del alumno.
        panel = new PanelDisenoCredencial(); // Hoja nueva con el diseño guardado (o base).
        panel.setEditable(false); // La vista previa no edita.
        panel.setRutaFoto(datos.getOrDefault("FOTO", "")); // Foto del alumno.
        panel.aplicarDatos(datos); // Llena los [DATOS] con los valores reales.

        JPanel panelHoja = new JPanel(); // Contenedor de la hoja.
        panelHoja.setBackground(new Color(120, 120, 120)); // Fondo gris tipo visor de impresión.
        panelHoja.add(panel); // Agrega la hoja.
        JScrollPane scroll = new JScrollPane(panelHoja); // Scroll por si la hoja es más alta que el visor.
        scroll.getViewport().setBackground(new Color(120, 120, 120)); // Fondo gris tipo visor de impresión.
        scroll.setViewportView(panelHoja); // La hoja como contenido.

        JButton btnImprimir = new JButton("Imprimir"); // Botón de impresión real.
        btnImprimir.setPreferredSize(new Dimension(130, 30)); // Medida fija.
        JButton btnCerrar = new JButton("Cerrar"); // Botón de cierre.
        btnCerrar.setPreferredSize(new Dimension(130, 30)); // Medida fija.
        JPanel panelBotones = new JPanel(); // Fila inferior centrada.
        panelBotones.add(btnImprimir); // Agrega imprimir.
        panelBotones.add(btnCerrar); // Agrega cerrar.

        add(scroll, BorderLayout.CENTER); // Hoja al centro.
        add(panelBotones, BorderLayout.SOUTH); // Botones abajo.

        btnImprimir.addActionListener(new ActionListener() { // Escucha clic en imprimir.
            @Override
            public void actionPerformed(ActionEvent e) { imprimir(); } // Lanza la impresión.
        }); // Fin del listener.

        btnCerrar.addActionListener(new ActionListener() { // Escucha clic en cerrar.
            @Override
            public void actionPerformed(ActionEvent e) { dispose(); } // Cierra el visor.
        }); // Fin del listener.
    } // Fin del constructor.

    // Arma los datos de la credencial desde el registro del alumno.
    private Map<String, String> armarDatos(Estudiante e) { // Datos desde el registro.
        Map<String, String> datos = new HashMap<>(); // Mapa de datos.
        String foto = e.getFoto() == null ? "" : e.getFoto(); // Foto del registro.
        datos.put("FOTO", foto); // Nombre del archivo en datos/fotos/.

        String[] nombre = partirNombre(e.getNombreCompleto()); // Nombres y apellidos separados.
        datos.put("NOMBRE1", nombre[0]); // Nombres.
        datos.put("NOMBRE2", nombre[1]); // Apellidos.
        datos.put("TIPO", tipoTexto(e.getTipoServicio())); // Tipo de servicio en texto.
        datos.put("NIVEL", e.getNivel() == null ? "" : e.getNivel()); // Nivel (para el diseñador).

        LocalDate ingreso = leerFecha(e.getFechaIngreso()); // Fecha de ingreso.
        LocalDate fin = leerFecha(e.getFechaFin()); // Fecha de fin.
        datos.put("EXPEDICION", mesAnio(ingreso)); // Mes/año de expedición.
        if (fin != null) { // Si hay fecha de fin...
            datos.put("VENCIMIENTO", mesAnio(fin)); // Mes/año de vencimiento.
        } else if (ingreso != null) { // Sin fin, 6 meses después del ingreso.
            datos.put("VENCIMIENTO", mesAnio(ingreso.plusMonths(6))); // Vencimiento estimado.
        } else { // Sin fechas...
            datos.put("VENCIMIENTO", ""); // Vacío.
        } // Fin de vencimiento.

        LocalDate hoy = LocalDate.now(); // Fecha de hoy.
        datos.put("FECHA_LARGA", "Quintana Roo, " + MESES[hoy.getMonthValue() - 1] + " " + hoy.getYear()); // Quintana Roo, mes año.
        return datos; // Mapa listo.
    } // Fin de armarDatos.

    // Parte el nombre completo: últimas dos palabras = apellidos, el resto = nombres.
    private String[] partirNombre(String completo) { // Divide el nombre.
        if (completo == null) { completo = ""; } // Sin nombre.
        String[] palabras = completo.trim().toUpperCase().split("\\s+"); // Palabras en mayúscula.
        if (palabras.length == 0 || palabras[0].isEmpty()) { return new String[] { "", "" }; } // Vacío.
        if (palabras.length == 1) { return new String[] { palabras[0], "" }; } // Una sola palabra.
        if (palabras.length == 2) { return new String[] { palabras[0], palabras[1] }; } // Nombre y apellido.
        String apellidos = palabras[palabras.length - 2] + " " + palabras[palabras.length - 1]; // Últimas dos palabras.
        StringBuilder nombres = new StringBuilder(); // Nombres.
        for (int i = 0; i < palabras.length - 2; i++) { // Resto de palabras.
            if (i > 0) { nombres.append(" "); } // Separa con espacio.
            nombres.append(palabras[i]); // Agrega la palabra.
        } // Fin de nombres.
        return new String[] { nombres.toString(), apellidos }; // Nombres y apellidos.
    } // Fin de partirNombre.

    // Tipo de servicio en texto legible.
    private String tipoTexto(String tipo) { // Texto del tipo.
        if ("SERVICIO_SOCIAL".equals(tipo)) { return "SERVICIO SOCIAL"; } // Servicio social.
        if ("PRACTICAS_PROFESIONALES".equals(tipo)) { return "PRÁCTICAS PROFESIONALES"; } // Prácticas.
        if ("ESTADIA_PROFESIONAL".equals(tipo)) { return "ESTADÍA PROFESIONAL"; } // Estadía.
        if ("ESTANCIA_PROFESIONAL".equals(tipo)) { return "ESTANCIA PROFESIONAL"; } // Estancia.
        if (tipo == null) { return ""; } // Sin tipo.
        return tipo.replace("_", " "); // Cualquier otro, con espacios.
    } // Fin de tipoTexto.

    // Lee una fecha "aaaa-mm-dd"; null si está vacía o mal escrita.
    private LocalDate leerFecha(String texto) { // Fecha desde texto.
        if (texto == null || texto.trim().isEmpty()) { return null; } // Vacía.
        try { return LocalDate.parse(texto.trim()); } catch (Exception ex) { return null; } // Mal escrita.
    } // Fin de leerFecha.

    // Mes y año en mayúscula: "AGOSTO 2026".
    private String mesAnio(LocalDate fecha) { // Mes/año.
        if (fecha == null) { return ""; } // Sin fecha.
        return MESES_MAYUS[fecha.getMonthValue() - 1] + " " + fecha.getYear(); // Mes y año.
    } // Fin de mesAnio.

    // Envía la credencial a la impresora en su medida real: cada cara 7 cm de
    // ancho x 10 cm de alto (antes se ajustaba a toda la hoja y salía grande).
    private void imprimir() { // Impresión a medida real.
        PrinterJob job = PrinterJob.getPrinterJob(); // Crea el trabajo de impresión.
        job.setPrintable(new Printable() { // Define el documento imprimible.
            @Override
            public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) { // Pinta la página.
                if (pageIndex > 0) { return Printable.NO_SUCH_PAGE; } // Una sola página.
                Graphics2D g2 = (Graphics2D) graphics; // Lápiz avanzado de la impresora.
                double puntosPorCm = 72.0 / 2.54; // Puntos por centímetro.
                // La cara mide 350 unidades en el panel y debe salir a 7 cm
                // (el alto sale solo a 10 cm porque la cara es 350x500).
                double escala = (7.0 * puntosPorCm) / 350.0; // Escala a medida real.
                double anchoImpreso = PanelDisenoCredencial.ANCHO * escala; // Ancho de la hoja en puntos.
                double x = pageFormat.getImageableX() + (pageFormat.getImageableWidth() - anchoImpreso) / 2; // Centrada.
                g2.translate(x, pageFormat.getImageableY()); // Arriba de la hoja, centrada.
                g2.scale(escala, escala); // Escala sin deformar.
                panel.printAll(g2); // Dibuja la credencial en el papel.
                return Printable.PAGE_EXISTS; // Confirma que hay página.
            } // Fin de print.
        }); // Fin del Printable.
        if (job.printDialog()) { // Abre el diálogo de impresora del sistema.
            try { // Intenta imprimir.
                job.print(); // Envía a la impresora seleccionada.
            } catch (PrinterException ex) { // Captura error de impresión.
                JOptionPane.showMessageDialog(this, "Error al imprimir: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Muestra error.
            } // Fin del catch.
        } // Fin de validación de diálogo.
    } // Fin de imprimir.
} // Fin de la clase DialogoVistaPreviaCredencial.
