package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.modelo.Administrador; // Entidad del admin (incluye su hash de contraseña).
import com.seq.sisas.modelo.Estudiante; // Entidad para la ficha con foto.
import com.seq.sisas.seguridad.SeguridadUtil; // Verificación BCrypt de la contraseña del admin.
import com.seq.sisas.servicio.ServicioAsistencia; // Lógica de negocio de asistencia.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Dimension; // Medidas fijas en píxeles.
import java.awt.FlowLayout; // Diseño en fila que no estira componentes.
import java.awt.Graphics2D; // Para escalar la foto en el hilo de fondo.
import java.awt.GridBagConstraints; // Reglas de colocación de GridBagLayout.
import java.awt.GridBagLayout; // Diseño que centra sin estirar.
import java.awt.RenderingHints; // Calidad del escalado de la foto.
import java.awt.event.ActionEvent; // Evento de clic o Enter.
import java.awt.event.ActionListener; // Escuchador de eventos.
import java.awt.image.BufferedImage; // Imagen escalada lista para mostrar.
import java.io.File; // Archivo de foto en disco.
import java.io.IOException; // Error al leer la foto.
import java.sql.SQLException; // Errores de BD.
import java.time.LocalDateTime; // Fecha y hora actual.
import java.time.format.DateTimeFormatter; // Formato del reloj.
import java.util.ArrayDeque; // Cola de códigos en espera.
import java.util.List; // Lista de resultados del hilo de fondo.
import javax.imageio.ImageIO; // Lee la foto desde disco.
import javax.swing.ImageIcon; // Carga imágenes.
import javax.swing.JButton; // Botón.
import javax.swing.JFrame; // Ventana.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JPasswordField; // Campo de contraseña para el acceso admin.
import javax.swing.JTextField; // Campo de código.
import javax.swing.SwingWorker; // Trabajo en hilo de fondo sin congelar la ventana.
import javax.swing.Timer; // Temporizadores (reloj y privacidad).

/**
 * VentanaAsistencia: kiosco en pantalla completa con ficha y foto centradas.
 * CONEXIONES:
 * - Es abierta por com.seq.sisas.ui.VentanaPrincipal, que se oculta en modo kiosco.
 * - Usa com.seq.sisas.servicio.ServicioAsistencia para procesar códigos.
 * - Usa com.seq.sisas.seguridad.SeguridadUtil para validar la contraseña al salir.
 *
 * PASO 115: abre maximizada (pantalla completa con barra de título, para no
 * atrapar al personal si algo se traba) y cada escaneo se procesa en un hilo
 * de fondo con cola: la ventana ya no se congela al registrar ni al cargar la
 * foto, y si llegan varios códigos seguidos se procesan en orden sin perder
 * ninguno.
 */
public class VentanaAsistencia extends JFrame { // Hereda de JFrame.

    // ====== MEDIDAS EDITABLES (en píxeles) ======
    private static final int ANCHO_CAMPO_CODIGO = 300; // Ancho fijo del campo de código.
    private static final int ALTO_CAMPO = 40; // Alto fijo del campo de código.
    private static final int ANCHO_BOTON = 140; // Ancho fijo del botón Registrar.
    private static final int ALTO_BOTON = 40; // Alto fijo del botón Registrar.
    private static final int ANCHO_BOTON_ADMIN = 200; // Ancho fijo del botón Acceso Administrador.
    private static final int TAMANO_FOTO = 220; // Lado del recuadro cuadrado de la foto.
    private static final int FUENTE_RELOJ = 28; // Tamaño de fuente del reloj.
    private static final int FUENTE_NOMBRE = 22; // Tamaño de fuente del nombre bajo la foto.
    private static final int FUENTE_RESULTADO = 16; // Tamaño de fuente del registro inferior.
    // ============================================

    private ServicioAsistencia servicio; // Lógica de negocio.
    private Administrador admin; // Admin responsable (para validar su contraseña).
    private VentanaPrincipal ventanaPrincipal; // Referencia al panel oculto para restaurarlo.
    private JTextField txtCodigo; // Campo para código (acepta lector USB).
    private JLabel lblResultado; // Registro inferior de ENTRADA/SALIDA con hora y fecha (NO se mueve).
    private JLabel lblReloj; // Reloj con fecha y hora en vivo.
    private JLabel lblFoto; // Etiqueta con la fotografía del alumno.
    private JLabel lblNombreAlumno; // Texto bajo la foto: ENTRADA/SALIDA + nombre.
    private Timer timerPrivacidad; // Temporizador de 5 segundos que borra la ficha.
    private final ArrayDeque<String> colaCodigos = new ArrayDeque<>(); // Códigos esperando turno.
    private boolean procesando = false; // Si el hilo de fondo ya está trabajando.

    // Resultado de un escaneo, armado en el hilo de fondo y pintado en la ventana.
    private static class ResultadoEscaneo { // Datos listos para mostrar.
        String mensaje; // Texto del registro inferior.
        String textoFicha; // Texto bajo la foto.
        ImageIcon foto; // Foto escalada o null si no hay.
        boolean errorBd; // Si falló la base de datos.
    } // Fin de ResultadoEscaneo.

    // Constructor: recibe al admin y a la ventana principal que quedará oculta.
    public VentanaAsistencia(Administrador admin, VentanaPrincipal ventanaPrincipal) { // Recibe dependencias.
        this.admin = admin; // Guarda al admin.
        this.ventanaPrincipal = ventanaPrincipal; // Guarda referencia del panel principal.
        this.servicio = new ServicioAsistencia(); // Inicializa el servicio.

        setTitle("SISAS - Registro de Asistencia (Modo Kiosco)"); // Título del kiosco.
        setSize(750, 420); // Tamaño si se desmaximiza.
        setLocationRelativeTo(null); // Centra en pantalla.
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Pantalla completa al abrir.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // La X no cierra: seguridad del kiosco.

        lblReloj = new JLabel("", JLabel.CENTER); // Etiqueta del reloj.
        lblReloj.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, FUENTE_RELOJ)); // Fuente configurable.
        actualizarReloj(); // Pinta la hora al abrir.

        Timer timer = new Timer(1000, new ActionListener() { // Temporizador del reloj (1 segundo).
            @Override
            public void actionPerformed(ActionEvent e) { actualizarReloj(); } // Refresca la hora.
        }); // Fin del ActionListener.
        timer.start(); // Arranca el reloj en vivo.

        // Temporizador de privacidad: a los 5 segundos borra foto y texto de la ficha.
        timerPrivacidad = new Timer(5000, new ActionListener() { // 5000 milisegundos.
            @Override
            public void actionPerformed(ActionEvent e) { limpiarFicha(); } // Borra los datos visibles.
        }); // Fin del ActionListener.
        timerPrivacidad.setRepeats(false); // Disparo único: se reinicia con cada escaneo.

        // --- Campo de código y botón Registrar (NO se mueven) ---
        txtCodigo = new JTextField(); // Campo para el código sin columnas.
        txtCodigo.setPreferredSize(new Dimension(ANCHO_CAMPO_CODIGO, ALTO_CAMPO)); // Medida fija.
        txtCodigo.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20)); // Código legible de lejos.
        JButton btnRegistrar = new JButton("Registrar"); // Botón de registro.
        btnRegistrar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.

        JPanel panelCodigo = new JPanel(new FlowLayout()); // Fila centrada que no estira.
        panelCodigo.add(txtCodigo); // Agrega el campo.
        panelCodigo.add(btnRegistrar); // Agrega el botón.

        // --- Ficha centrada: foto arriba y texto debajo ---
        lblFoto = new JLabel(" ", JLabel.CENTER); // Recuadro de foto vacío al inicio.
        lblFoto.setOpaque(true); // Fondo sólido para el recuadro.
        lblFoto.setBackground(new java.awt.Color(230, 230, 230)); // Gris claro de fondo.
        lblFoto.setPreferredSize(new Dimension(TAMANO_FOTO, TAMANO_FOTO)); // Recuadro cuadrado fijo.
        lblNombreAlumno = new JLabel(" ", JLabel.CENTER); // Texto vacío al inicio.
        lblNombreAlumno.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, FUENTE_NOMBRE)); // Nombre grande.

        JPanel panelFicha = new JPanel(new GridBagLayout()); // Centra foto y texto sin estirar.
        GridBagConstraints gbc = new GridBagConstraints(); // Reglas de colocación.
        gbc.gridx = 0; gbc.gridy = 0; // La foto va en la fila 0, centrada.
        panelFicha.add(lblFoto, gbc); // Coloca el recuadro de foto.
        gbc.gridy = 1; // El texto va en la fila 1, centrado.
        panelFicha.add(lblNombreAlumno, gbc); // Coloca el texto bajo la foto.

        // --- Zona central: campo de código arriba y ficha debajo ---
        JPanel panelCentro = new JPanel(new BorderLayout()); // Apila las dos zonas centradas.
        panelCentro.add(panelCodigo, BorderLayout.NORTH); // El campo de código queda arriba (sin moverse).
        panelCentro.add(panelFicha, BorderLayout.CENTER); // La ficha queda centrada debajo del campo.
        add(panelCentro, BorderLayout.CENTER); // Zona central de la ventana.

        // --- Zona inferior SIN cambios: registro de entrada/salida y acceso admin ---
        JButton btnAdmin = new JButton("Acceso Administrador"); // Única salida del kiosco.
        btnAdmin.setPreferredSize(new Dimension(ANCHO_BOTON_ADMIN, ALTO_BOTON)); // Medida fija.
        lblResultado = new JLabel("Escanee o escriba el codigo del estudiante.", JLabel.CENTER); // Registro inferior inicial.
        lblResultado.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, FUENTE_RESULTADO)); // Registro legible.

        JPanel panelSur = new JPanel(new BorderLayout()); // Panel inferior compuesto.
        panelSur.add(lblResultado, BorderLayout.CENTER); // Registro de ENTRADA/SALIDA con hora y fecha.
        panelSur.add(btnAdmin, BorderLayout.EAST); // Botón admin a la derecha.
        add(panelSur, BorderLayout.SOUTH); // Zona inferior de la ventana.

        add(lblReloj, BorderLayout.NORTH); // Reloj arriba.

        btnRegistrar.addActionListener(new ActionListener() { // Escucha clic.
            @Override
            public void actionPerformed(ActionEvent e) { procesar(); } // Procesa el código.
        }); // Fin del listener.

        txtCodigo.addActionListener(new ActionListener() { // Escucha Enter (lector USB).
            @Override
            public void actionPerformed(ActionEvent e) { procesar(); } // Procesa el código.
        }); // Fin del listener.

        btnAdmin.addActionListener(new ActionListener() { // Escucha clic en acceso admin.
            @Override
            public void actionPerformed(ActionEvent e) { solicitarAccesoAdmin(); } // Pide contraseña.
        }); // Fin del listener.
    } // Fin del constructor.

    // Pide la contraseña del administrador para salir del modo kiosco.
    private void solicitarAccesoAdmin() { // Validación de salida.
        JPasswordField pf = new JPasswordField(12); // Campo oculto para la contraseña.
        int opcion = JOptionPane.showConfirmDialog(this, pf, "Escriba la contrasena del administrador para salir del kiosco:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE); // Diálogo con campo.
        if (opcion == JOptionPane.OK_OPTION) { // Si presionó Aceptar...
            String pass = new String(pf.getPassword()); // Lee la contraseña escrita.
            if (SeguridadUtil.verificar(pass, admin.getPasswordHash())) { // Compara contra el hash BCrypt del admin.
                timerPrivacidad.stop(); // Detiene el temporizador de privacidad.
                dispose(); // Cierra el kiosco.
                ventanaPrincipal.setVisible(true); // Restaura el panel principal oculto.
            } else { // Si la contraseña es incorrecta...
                JOptionPane.showMessageDialog(this, "Contrasena incorrecta. Acceso denegado.", "Seguridad", JOptionPane.WARNING_MESSAGE); // ...deniega y permanece en kiosco.
            } // Fin de evaluación de contraseña.
        } // Fin de validación de opción.
    } // Fin de solicitarAccesoAdmin.

    // Borra foto y texto de la ficha para proteger los datos del alumno.
    private void limpiarFicha() { // Limpieza por privacidad.
        lblFoto.setIcon(null); // Quita la imagen.
        lblFoto.setText(" "); // Deja el recuadro vacío.
        lblNombreAlumno.setText(" "); // Borra el texto de ENTRADA/SALIDA y nombre.
    } // Fin de limpiarFicha.

    // Encola el código y arranca el hilo de fondo si no está trabajando.
    // La ventana nunca espera a la BD ni a la foto: no se congela al escanear.
    private void procesar() { // Procesa el escaneo.
        String codigo = txtCodigo.getText().trim(); // Lee y limpia el código.
        txtCodigo.setText(""); // Limpia el campo de inmediato para el siguiente.
        txtCodigo.requestFocus(); // El foco se queda en el campo.
        if (codigo.isEmpty()) { return; } // Sin código no hay nada que registrar.
        synchronized (colaCodigos) { // Protege la cola entre hilos.
            colaCodigos.add(codigo); // El código espera su turno.
            if (procesando) { return; } // El hilo de fondo ya lo tomará de la cola.
            procesando = true; // Marca que el hilo arranca.
        } // Fin del bloque protegido.
        new SwingWorker<Void, ResultadoEscaneo>() { // Hilo de fondo del kiosco.
            @Override
            protected Void doInBackground() { // Fuera del hilo gráfico.
                while (true) { // Vacía la cola en orden.
                    String cod; // Código en turno.
                    synchronized (colaCodigos) { // Protege la cola.
                        cod = colaCodigos.poll(); // Toma el siguiente código.
                        if (cod == null) { procesando = false; return null; } // Cola vacía: termina.
                    } // Fin del bloque protegido.
                    publish(escanear(cod)); // Registra y manda el resultado a la ventana.
                } // Fin del vaciado.
            } // Fin de doInBackground.

            @Override
            protected void process(List<ResultadoEscaneo> resultados) { // Ya en el hilo gráfico.
                for (ResultadoEscaneo r : resultados) { mostrarResultado(r); } // Pinta cada resultado.
            } // Fin de process.
        }.execute(); // Arranca el hilo de fondo.
    } // Fin de procesar.

    // Registra el movimiento y arma la ficha (corre en el hilo de fondo).
    private ResultadoEscaneo escanear(String codigo) { // Trabajo pesado fuera de la ventana.
        ResultadoEscaneo r = new ResultadoEscaneo(); // Resultado vacío.
        try { // Intenta registrar el movimiento.
            r.mensaje = servicio.registrarMovimiento(codigo, admin.getId()); // Llama al servicio.
        } catch (SQLException ex) { // Captura error de BD.
            r.mensaje = "Error de base de datos."; // Mensaje genérico abajo.
            r.errorBd = true; // Marca el error.
            return r; // Sin registro no hay ficha.
        } // Fin del catch.
        boolean esEntrada = r.mensaje.startsWith("ENTRADA"); // Detecta si el mensaje es de entrada.
        try { // Intenta leer la ficha del alumno.
            Estudiante est = servicio.obtenerEstudiantePorCodigo(codigo); // Obtiene la ficha completa.
            if (est == null) { // Si el código no existe...
                r.textoFicha = "SIN REGISTRO"; // Aviso bajo el recuadro.
                return r; // Sin foto.
            } // Fin de validación.
            if (esEntrada) { // Si es ENTRADA...
                r.textoFicha = "ENTRADA - Bienvenido, " + est.getNombreCompleto(); // Texto de bienvenida con nombre.
            } else { // Si es SALIDA...
                r.textoFicha = "SALIDA - " + est.getNombreCompleto(); // Texto de salida con nombre.
            } // Fin de evaluación de tipo.
            r.foto = cargarFoto(est); // Foto escalada o null.
        } catch (SQLException ex) { // Captura error de BD al leer la ficha.
            r.foto = null; // Sin foto ante error.
        } // Fin del catch.
        return r; // Devuelve el resultado listo.
    } // Fin de escanear.

    // Carga y escala la foto del alumno (corre en el hilo de fondo).
    private ImageIcon cargarFoto(Estudiante est) { // Foto lista para el recuadro.
        if (est.getFoto() == null) { return null; } // Sin foto registrada.
        File f = new File("datos/fotos/" + est.getFoto()); // Ruta del archivo de foto.
        if (!f.exists()) { return null; } // El archivo no está en disco.
        try { // Intenta leer la imagen.
            BufferedImage original = ImageIO.read(f); // Lee la foto completa.
            if (original == null) { return null; } // Archivo no es imagen válida.
            BufferedImage escalada = new BufferedImage(TAMANO_FOTO, TAMANO_FOTO, BufferedImage.TYPE_INT_ARGB); // Lienzo del recuadro.
            Graphics2D g = escalada.createGraphics(); // Pincel del lienzo.
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); // Escalado suave y rápido.
            g.drawImage(original, 0, 0, TAMANO_FOTO, TAMANO_FOTO, null); // Dibuja la foto al tamaño del recuadro.
            g.dispose(); // Libera el pincel.
            return new ImageIcon(escalada); // Foto lista.
        } catch (IOException ex) { // Error al leer el archivo.
            return null; // Sin foto ante error.
        } // Fin del catch.
    } // Fin de cargarFoto.

    // Pinta el resultado del escaneo en la ventana (hilo gráfico).
    private void mostrarResultado(ResultadoEscaneo r) { // Muestra registro y ficha.
        lblResultado.setText(r.mensaje); // Registro inferior con hora y fecha.
        if (!r.errorBd) { // Si el registro salió bien...
            if (r.textoFicha != null) { lblNombreAlumno.setText(r.textoFicha); } // Texto bajo la foto.
            if (r.foto != null) { // Si hay foto...
                lblFoto.setIcon(r.foto); // Pone la imagen escalada.
                lblFoto.setText(""); // Quita el texto del recuadro.
            } else { // Sin foto...
                lblFoto.setIcon(null); // Limpia imagen.
                lblFoto.setText("SIN FOTO"); // Texto por defecto en el recuadro.
            } // Fin de foto.
            timerPrivacidad.restart(); // Reinicia los 5 segundos de privacidad.
        } // Fin de registro correcto.
        txtCodigo.requestFocus(); // Devuelve el foco al campo.
    } // Fin de mostrarResultado.

    // Pinta la fecha y hora actual en el reloj.
    private void actualizarReloj() { // Refresca el reloj.
        lblReloj.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss"))); // Formato con fecha y hora.
    } // Fin de actualizarReloj.
} // Fin de la clase VentanaAsistencia.
