package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.servicio.ServicioImportarRespaldo; // Importador de respaldos de otras PCs.
import com.seq.sisas.utilidad.RespaldoUtil; // Utilidad de pesos, copias y borrado.
import com.seq.sisas.utilidad.RutasDiseno; // Carpeta externa de diseños.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Component; // Alineación de componentes.
import java.awt.Dimension; // Medidas mínimas.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import java.io.File; // Carpetas de origen y destino.
import java.io.IOException; // Error de resguardo.
import java.time.LocalDate; // Fecha actual para el nombre del periodo.
import javax.swing.BorderFactory; // Bordes de las secciones.
import javax.swing.BoxLayout; // Apilado vertical.
import javax.swing.JButton; // Botón.
import javax.swing.JComboBox; // Selector de periodo.
import javax.swing.JDialog; // Ventana modal.
import javax.swing.JFileChooser; // Selector de carpetas.
import javax.swing.JFrame; // Ventana padre.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JTextArea; // Resultado con salto de línea.
import javax.swing.JTextField; // Campo de ruta destino.

/**
 * DialogoRespaldo (V16): respaldo general, restauración segura, peso informado
 * e importación de respaldos de otras PCs, en tres secciones numeradas con
 * botones de ancho completo que se adaptan a su texto.
 * CONEXIONES:
 * - Es abierto desde el menú Administración de com.seq.sisas.ui.VentanaPrincipal.
 * - Usa com.seq.sisas.utilidad.RespaldoUtil para medir, copiar y resguardar datos/.
 * - Usa com.seq.sisas.servicio.ServicioImportarRespaldo para sumar alumnos de otra PC.
 */
public class DialogoRespaldo extends JDialog { // Hereda de JDialog (modal).

    private JComboBox<String> comboPeriodo; // Selector Anual / Semestral.
    private JTextField txtDestino; // Ruta donde se guardará el respaldo.
    private JLabel lblPesoActual; // Etiqueta con el peso actual de datos/.
    private JTextArea lblResultado; // Resultado de la última operación (con salto de línea).

    // Constructor: owner = ventana principal.
    public DialogoRespaldo(JFrame owner) { // Recibe al padre.
        super(owner, true); // true = modal.
        setTitle("Respaldo y Restauración de Información"); // Título del diálogo.

        lblPesoActual = new JLabel(pesoActual()); // Muestra el peso actual de datos/ al abrir.
        lblPesoActual.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineado a la izquierda.
        comboPeriodo = new JComboBox<>(new String[]{"Anual", "Semestral (6 meses)"}); // Opciones de periodo.
        txtDestino = new JTextField(System.getProperty("user.home") + "\\Documents\\RespaldoSISAS"); // Ruta por defecto en Documentos.
        lblResultado = new JTextArea("Sin operaciones en esta sesión."); // Estado inicial.
        lblResultado.setEditable(false); // Solo lectura.
        lblResultado.setFocusable(false); // Sin cursor.
        lblResultado.setLineWrap(true); // Salto de línea automático.
        lblResultado.setWrapStyleWord(true); // Corta por palabras.
        lblResultado.setRows(2); // Dos renglones visibles.
        lblResultado.setBackground(getBackground()); // Mismo fondo del diálogo.
        lblResultado.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0)); // Margen superior.
        lblResultado.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineado a la izquierda.

        JButton btnElegir = new JButton("Elegir carpeta"); // Botón para elegir destino del respaldo.
        JButton btnRealizar = new JButton("Realizar Respaldo"); // Botón que ejecuta la copia de seguridad.
        JButton btnRestaurar = new JButton("Restaurar Respaldo"); // Botón que importa un respaldo al sistema.
        JButton btnImportar = new JButton("Importar Respaldo de otra PC"); // Botón que suma alumnos de otra PC sin borrar.

        // --- Sección 1: respaldar ---
        JPanel seccionRespaldo = new JPanel(); // Sección de respaldo.
        seccionRespaldo.setLayout(new BoxLayout(seccionRespaldo, BoxLayout.Y_AXIS)); // Apila sus filas.
        seccionRespaldo.setBorder(BorderFactory.createTitledBorder("1. Respaldar información")); // Título de la sección.
        seccionRespaldo.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineada a la izquierda.
        JLabel expRespaldo = new JLabel("Guarda una copia de todos los alumnos, asistencias y diseños."); // Explicación.
        expRespaldo.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineada a la izquierda.
        seccionRespaldo.add(expRespaldo); // Agrega la explicación.
        JPanel filaPeriodo = new JPanel(new BorderLayout(6, 0)); // Fila de periodo.
        filaPeriodo.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineada a la izquierda.
        filaPeriodo.add(new JLabel("Periodo:"), BorderLayout.WEST); // Etiqueta de periodo.
        filaPeriodo.add(comboPeriodo, BorderLayout.CENTER); // Selector de periodo.
        seccionRespaldo.add(filaPeriodo); // Agrega la fila.
        JPanel filaDestino = new JPanel(new BorderLayout(6, 0)); // Fila de destino.
        filaDestino.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineada a la izquierda.
        filaDestino.add(new JLabel("Destino:"), BorderLayout.WEST); // Etiqueta de destino.
        filaDestino.add(txtDestino, BorderLayout.CENTER); // Campo de ruta destino.
        filaDestino.add(btnElegir, BorderLayout.EAST); // Botón elegir carpeta.
        seccionRespaldo.add(filaDestino); // Agrega la fila.
        seccionRespaldo.add(botonAncho(btnRealizar)); // Botón de respaldo a lo ancho.

        // --- Sección 2: restaurar ---
        JPanel seccionRestaurar = new JPanel(); // Sección de restauración.
        seccionRestaurar.setLayout(new BoxLayout(seccionRestaurar, BoxLayout.Y_AXIS)); // Apila sus filas.
        seccionRestaurar.setBorder(BorderFactory.createTitledBorder("2. Restaurar respaldo")); // Título de la sección.
        seccionRestaurar.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineada a la izquierda.
        JLabel expRestaurar = new JLabel("<html>Reemplaza toda la información actual por la de un respaldo.<br>Lo actual queda resguardado antes.</html>"); // Explicación.
        expRestaurar.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineada a la izquierda.
        seccionRestaurar.add(expRestaurar); // Agrega la explicación.
        seccionRestaurar.add(botonAncho(btnRestaurar)); // Botón de restauración a lo ancho.

        // --- Sección 3: importar ---
        JPanel seccionImportar = new JPanel(); // Sección de importación.
        seccionImportar.setLayout(new BoxLayout(seccionImportar, BoxLayout.Y_AXIS)); // Apila sus filas.
        seccionImportar.setBorder(BorderFactory.createTitledBorder("3. Importar respaldo de otra PC")); // Título de la sección.
        seccionImportar.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineada a la izquierda.
        JLabel expImportar = new JLabel("Suma los alumnos de otra PC sin borrar lo que ya está aquí."); // Explicación.
        expImportar.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineada a la izquierda.
        seccionImportar.add(expImportar); // Agrega la explicación.
        seccionImportar.add(botonAncho(btnImportar)); // Botón de importación a lo ancho.

        JPanel panel = new JPanel(); // Contenedor principal.
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); // Apila las secciones.
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Margen externo.
        panel.add(lblPesoActual); // Muestra el peso actual arriba.
        panel.add(seccionRespaldo); // Sección de respaldo.
        panel.add(seccionRestaurar); // Sección de restauración.
        panel.add(seccionImportar); // Sección de importación.
        panel.add(lblResultado); // Resultado abajo.

        add(panel, BorderLayout.CENTER); // Contenedor al centro.
        pack(); // Ajusta el tamaño al contenido (sin medidas fijas).
        setMinimumSize(new Dimension(560, getHeight())); // Ancho mínimo legible.
        setLocationRelativeTo(owner); // Centra sobre el padre.

        btnElegir.addActionListener(new ActionListener() { // Escucha clic en elegir carpeta.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                JFileChooser selector = new JFileChooser(); // Selector del sistema.
                selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY); // Solo carpetas.
                if (selector.showOpenDialog(DialogoRespaldo.this) == JFileChooser.APPROVE_OPTION) { // Si eligió carpeta...
                    txtDestino.setText(selector.getSelectedFile().getAbsolutePath()); // Escribe la ruta elegida.
                } // Fin de validación.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnRealizar.addActionListener(new ActionListener() { // Escucha clic en realizar respaldo.
            @Override
            public void actionPerformed(ActionEvent e) { realizarRespaldo(); } // Ejecuta el respaldo.
        }); // Fin del listener.

        btnRestaurar.addActionListener(new ActionListener() { // Escucha clic en restaurar.
            @Override
            public void actionPerformed(ActionEvent e) { restaurarRespaldo(); } // Ejecuta la restauración.
        }); // Fin del listener.

        btnImportar.addActionListener(new ActionListener() { // Escucha clic en importar.
            @Override
            public void actionPerformed(ActionEvent e) { importarRespaldo(); } // Ejecuta la importación.
        }); // Fin del listener.
    } // Fin del constructor.

    // Devuelve el botón con ancho completo de su sección (alto según su texto).
    private JButton botonAncho(JButton boton) { // Botón responsivo.
        boton.setAlignmentX(Component.LEFT_ALIGNMENT); // Alineado a la izquierda.
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, boton.getPreferredSize().height)); // Ancho libre, alto natural.
        return boton; // Devuelve el botón.
    } // Fin de botonAncho.

    // Devuelve el texto con el peso actual de la carpeta datos/.
    private String pesoActual() { // Mide la información viva.
        return "Peso actual de la información: " + RespaldoUtil.formatearPeso(RespaldoUtil.calcularTamano(new File("datos"))); // Formato legible.
    } // Fin de pesoActual.

    // Genera el nombre de la carpeta del respaldo según el periodo elegido.
    private String nombrePeriodo() { // Nombre oficial del respaldo.
        LocalDate hoy = LocalDate.now(); // Fecha de hoy.
        int anio = hoy.getYear(); // Año en curso.
        if (comboPeriodo.getSelectedIndex() == 0) { return "SISAS_Respaldo_" + anio; } // Anual: solo el año.
        int semestre = hoy.getMonthValue() <= 6 ? 1 : 2; // Semestre según el mes en curso.
        return "SISAS_Respaldo_" + anio + "_S" + semestre; // Semestral: año y semestre.
    } // Fin de nombrePeriodo.

    // Copia toda la carpeta datos/ al destino y reporta ruta y peso del respaldo.
    private void realizarRespaldo() { // Ejecuta el respaldo completo.
        File origen = new File("datos"); // Carpeta viva del sistema.
        if (!origen.exists()) { // Si no hay información que respaldar...
            JOptionPane.showMessageDialog(this, "No existe la carpeta datos/ para respaldar.", "Aviso", JOptionPane.WARNING_MESSAGE); // ...avisa.
            return; // Corta ejecución.
        } // Fin de validación.
        String rutaDestino = txtDestino.getText().trim(); // Lee la ruta destino.
        if (rutaDestino.isEmpty()) { // Si falta destino...
            JOptionPane.showMessageDialog(this, "Elija o escriba una carpeta de destino.", "Aviso", JOptionPane.WARNING_MESSAGE); // ...avisa.
            return; // Corta ejecución.
        } // Fin de validación.
        try { // Intenta copiar todo.
            File destino = new File(rutaDestino, nombrePeriodo()); // Carpeta del respaldo con nombre de periodo.
            RespaldoUtil.copiarCarpeta(origen, destino); // Copia recursiva completa.
            File disenos = RutasDiseno.carpeta(); // Diseños externos (oficios y credencial).
            if (disenos.list() != null && disenos.list().length > 0) { // Solo si hay diseños guardados...
                RespaldoUtil.copiarCarpeta(disenos, new File(destino, RutasDiseno.CARPETA_NOMBRE)); // ...los incluye en el respaldo.
            } // Fin de diseños.
            String peso = RespaldoUtil.formatearPeso(RespaldoUtil.calcularTamano(destino)); // Pesa el respaldo generado.
            lblResultado.setText("Respaldo completado: " + destino.getAbsolutePath() + " | Peso: " + peso); // Reporta en pantalla.
            JOptionPane.showMessageDialog(this, "Respaldo completado.\nRuta: " + destino.getAbsolutePath() + "\nPeso del respaldo: " + peso, "Éxito", JOptionPane.INFORMATION_MESSAGE); // Confirma con detalle.
        } catch (Exception ex) { // Captura error de copia o disco.
            JOptionPane.showMessageDialog(this, "Error al respaldar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Muestra error.
        } // Fin del catch.
    } // Fin de realizarRespaldo.

    // Importa un respaldo válido al sistema, resguardando antes la información actual.
    private void restaurarRespaldo() { // Ejecuta la restauración segura.
        JFileChooser selector = new JFileChooser(); // Selector del sistema.
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY); // Solo carpetas.
        if (selector.showOpenDialog(DialogoRespaldo.this) != JFileChooser.APPROVE_OPTION) { return; } // Corta si canceló.
        File origen = selector.getSelectedFile(); // Carpeta de respaldo elegida.
        if (!new File(origen, "sisas.db").exists()) { // Validación de respaldo válido.
            JOptionPane.showMessageDialog(this, "La carpeta seleccionada no contiene sisas.db.\nNo parece un respaldo válido de SISAS.", "Validacion", JOptionPane.WARNING_MESSAGE); // Rechaza carpetas ajenas.
            return; // Corta ejecución.
        } // Fin de validación.
        int confirmacion = JOptionPane.showConfirmDialog(this, // Advertencia clara antes de pisar datos.
            "Se REEMPLAZARA toda la información actual por la del respaldo elegido." + // Consecuencia principal.
            "\nAntes, lo actual se resguardara en 'datos_respaldo_previo'." + // Red de seguridad.
            "\n¿Desea continuar?", // Pregunta final.
            "Restaurar respaldo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE); // Título y tipo.
        if (confirmacion != JOptionPane.YES_OPTION) { return; } // Corta si no confirmó.
        try { // Intenta la restauración segura.
            File datos = new File("datos"); // Carpeta viva del sistema.
            File previo = new File("datos_respaldo_previo"); // Carpeta de resguardo previo.
            if (previo.exists()) { RespaldoUtil.borrarCarpeta(previo); } // Limpia resguardos anteriores.
            if (datos.exists() && !datos.renameTo(previo)) { throw new IOException("No se pudo resguardar la carpeta actual."); } // Mueve lo actual a resguardo.
            RespaldoUtil.copiarCarpeta(origen, datos); // Copia el respaldo como carpeta viva.
            File disenosEnDatos = new File(datos, RutasDiseno.CARPETA_NOMBRE); // Diseños que venían dentro del respaldo.
            if (disenosEnDatos.exists() && disenosEnDatos.list() != null && disenosEnDatos.list().length > 0) { // Solo si el respaldo trae diseños...
                File disenosActual = RutasDiseno.carpeta(); // Carpeta externa actual.
                File disenosPrevio = new File(disenosActual.getParentFile(), "disenos_respaldo_previo"); // Resguardo previo de diseños.
                if (disenosPrevio.exists()) { RespaldoUtil.borrarCarpeta(disenosPrevio); } // Limpia resguardos anteriores.
                if (disenosActual.exists() && !disenosActual.renameTo(disenosPrevio)) { throw new IOException("No se pudo resguardar los diseños actuales."); } // Mueve los actuales a resguardo.
                RespaldoUtil.copiarCarpeta(disenosEnDatos, disenosActual); // Copia los diseños del respaldo a la carpeta externa.
                RespaldoUtil.borrarCarpeta(disenosEnDatos); // Limpia la copia que quedó dentro de datos/.
            } else if (disenosEnDatos.exists()) { RespaldoUtil.borrarCarpeta(disenosEnDatos); } // Respaldo sin diseños: no deja la carpeta vacía en datos/.
            lblResultado.setText("Restauración completada desde: " + origen.getAbsolutePath()); // Reporta en pantalla.
            lblPesoActual.setText(pesoActual()); // Recalcula el peso mostrado.
            JOptionPane.showMessageDialog(this, "Restauración completada.\nREINICIE el programa para aplicar la información restaurada.", "Éxito", JOptionPane.INFORMATION_MESSAGE); // Pide reinicio para aplicar todo.
        } catch (Exception ex) { // Captura error de copia o disco.
            JOptionPane.showMessageDialog(this, "Error al restaurar: " + ex.getMessage() + "\nSu información previa quedó en 'datos_respaldo_previo'.", "Error", JOptionPane.ERROR_MESSAGE); // Informa y señala el resguardo.
        } // Fin del catch.
    } // Fin de restaurarRespaldo.

    // Suma a la base principal los alumnos de un respaldo de otra PC, sin borrar nada.
    private void importarRespaldo() { // Ejecuta la importación segura.
        JFileChooser selector = new JFileChooser(); // Selector del sistema.
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY); // Solo carpetas.
        if (selector.showOpenDialog(DialogoRespaldo.this) != JFileChooser.APPROVE_OPTION) { return; } // Corta si canceló.
        File origen = selector.getSelectedFile(); // Carpeta de respaldo elegida.
        if (!new File(origen, "sisas.db").exists()) { // Validación de respaldo válido.
            JOptionPane.showMessageDialog(this, "La carpeta seleccionada no contiene sisas.db.\nNo parece un respaldo válido de SISAS.", "Validacion", JOptionPane.WARNING_MESSAGE); // Rechaza carpetas ajenas.
            return; // Corta ejecución.
        } // Fin de validación.
        int confirmacion = JOptionPane.showConfirmDialog(this, // Explica la diferencia con Restaurar.
            "Se SUMARÁN a esta base los alumnos del respaldo que NO estén aquí.\n"
            + "Lo que ya está registrado NO se borra ni se reemplaza.\n"
            + "Se recomienda hacer primero un Respaldo de esta base.\n¿Desea continuar?",
            "Importar respaldo de otra PC", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE); // Título y tipo.
        if (confirmacion != JOptionPane.YES_OPTION) { return; } // Corta si no confirmó.
        try { // Intenta la importación.
            ServicioImportarRespaldo.Resultado res = new ServicioImportarRespaldo().importar(origen, null); // Importa (sin admin: la ventana no lo recibe).
            lblResultado.setText("Importación completada: " + res.estudiantesImportados + " alumnos nuevos, "
                    + res.estudiantesOmitidos + " omitidos."); // Reporta en pantalla.
            lblPesoActual.setText(pesoActual()); // Recalcula el peso mostrado.
            JOptionPane.showMessageDialog(this, resumenConScroll(res),
                    "Importación completada", JOptionPane.INFORMATION_MESSAGE); // Muestra el resumen con scroll.
        } catch (Exception ex) { // Captura error de importación.
            JOptionPane.showMessageDialog(this, "Error al importar: " + ex.getMessage()
                    + "\nNo se cambió nada en su información.", "Error", JOptionPane.ERROR_MESSAGE); // Informa que no se tocó nada.
        } // Fin del catch.
    } // Fin de importarRespaldo.

    // Arma el resumen del importado en un cuadro con scroll (la lista puede ser
    // larga y el diálogo normal se salía de la pantalla sin verse el botón).
    private javax.swing.JScrollPane resumenConScroll(ServicioImportarRespaldo.Resultado res) { // Cuadro con scroll.
        javax.swing.JTextArea txt = new javax.swing.JTextArea(res.resumen()
                + "\n\nCierre y vuelva a abrir Gestión para ver los alumnos nuevos."); // Texto del resumen.
        txt.setEditable(false); // Solo lectura.
        txt.setColumns(62); // Ancho fijo.
        txt.setRows(18); // Alto fijo (el resto se ve con scroll).
        return new javax.swing.JScrollPane(txt); // Devuelve el cuadro con scroll.
    } // Fin de resumenConScroll.
} // Fin de la clase DialogoRespaldo.
