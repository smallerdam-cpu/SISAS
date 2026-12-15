package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.utilidad.RenderCeldasTabla; // Filas alternadas estilo Excel.

import com.seq.sisas.modelo.Administrador; // Admin que confirma con su contraseña.
import com.seq.sisas.modelo.Asistencia; // Movimiento a eliminar.
import com.seq.sisas.modelo.Estudiante; // Alumno al que se le borra el día.
import com.seq.sisas.seguridad.SeguridadUtil; // Verificación BCrypt de la contraseña.
import com.seq.sisas.servicio.ServicioAsistencia; // Lógica de negocio del borrado.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Dimension; // Medidas fijas.
import java.awt.FlowLayout; // Fila que no estira.
import java.awt.GridBagConstraints; // Reglas de GridBagLayout.
import java.awt.GridBagLayout; // Diseño que no estira.
import java.awt.Insets; // Márgenes.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import java.sql.SQLException; // Errores de BD.
import java.util.List; // Lista de movimientos.
import javax.swing.JButton; // Botón.
import javax.swing.JFrame; // Ventana padre.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JPasswordField; // Campo de contraseña de confirmación.
import javax.swing.JScrollPane; // Barra de desplazamiento.
import javax.swing.JTable; // Tabla visual.
import javax.swing.JTextField; // Campo de texto.
import javax.swing.table.DefaultTableModel; // Modelo de la tabla.

/**
 * DialogoEliminarAsistencia: borra UN día cargado mal (o un ajuste erróneo) de un alumno.
 * Se abre desde el menú de 3 puntos de VentanaGestionEstudiantes.
 * PASO 81: lista los movimientos del alumno, pide el motivo obligatorio y la
 * contraseña del administrador, y confirma antes de borrar. El borrado resta
 * las horas y queda en auditoría.
 * CONEXIONES:
 * - Es abierto desde el menú de 3 puntos de com.seq.sisas.ui.VentanaGestionEstudiantes.
 * - Usa com.seq.sisas.servicio.ServicioAsistencia.eliminarAsistencia y SeguridadUtil.
 */
public class DialogoEliminarAsistencia extends JFrame { // Hereda de JFrame (con minimizar).

// ====== MEDIDAS EDITABLES (en píxeles) ======
private static final int ANCHO_BOTON = 130; // Ancho fijo de botones.
private static final int ALTO_BOTON = 30; // Alto fijo de botones.
private static final int ESPACIO = 6; // Margen entre componentes.
// ============================================

private JTable tabla; // Tabla de movimientos.
private DefaultTableModel modelo; // Modelo de datos de la tabla.
private List<Asistencia> listaActual; // Movimientos en memoria sincronizados con la tabla.
private JTextField txtMotivo; // Motivo obligatorio del borrado.
private JPasswordField txtPassword; // Contraseña del administrador para confirmar.
private JLabel lblResultado; // Mensaje del último borrado.
private ServicioAsistencia servicio; // Lógica de negocio.
private Estudiante estudiante; // Alumno al que se le borra el día.
private Administrador admin; // Admin que firma y confirma.

// Constructor: recibe alumno seleccionado y admin logueado.
public DialogoEliminarAsistencia(JFrame owner, Estudiante estudiante, Administrador admin) { // Recibe dependencias.
setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo este diálogo.
this.estudiante = estudiante; // Guarda al alumno.
this.admin = admin; // Guarda al admin.
this.servicio = new ServicioAsistencia(); // Crea el servicio.

setTitle("Eliminar asistencia"); // Título del diálogo.

JLabel lblInfo = new JLabel("<html>Alumno: " + estudiante.getNombreCompleto() + // Muestra al alumno afectado.
"<br>Elige el día cargado mal y escribe el motivo. El borrado resta las horas y queda en auditoría.</html>"); // Explica el uso.

modelo = new DefaultTableModel() { // Subclase anónima del modelo.
@Override
public boolean isCellEditable(int row, int column) { // Sobrescribe edición.
return false; // Solo lectura visual.
} // Fin de isCellEditable.
}; // Fin del modelo anónimo.

modelo.setColumnIdentifiers(new String[] { "Fecha", "Entrada", "Salida", "Minutos", "Estado" }); // Encabezados.

tabla = new JTable(modelo); // Crea la tabla con el modelo.
tabla.setDefaultRenderer(Object.class, new RenderCeldasTabla()); // Filas blanco/azul estilo Excel.

tabla.setRowHeight(28); // Alto de fila fijo para lectura cómoda.

JScrollPane scroll = new JScrollPane(tabla); // Barra de desplazamiento.

scroll.setPreferredSize(new Dimension(560, 300)); // Ventana de la tabla.

txtMotivo = new JTextField(20); // Campo de motivo.

txtPassword = new JPasswordField(20); // Campo de contraseña de confirmación.

lblResultado = new JLabel(" "); // Mensaje vacío al inicio.

JPanel panel = new JPanel(new GridBagLayout()); // Cuadrícula que no estira.
GridBagConstraints gbc = new GridBagConstraints(); // Reglas de colocación.
gbc.insets = new Insets(ESPACIO, ESPACIO, ESPACIO, ESPACIO); // Margen uniforme.

gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST; // Información en 2 columnas.
panel.add(lblInfo, gbc); // Muestra alumno y explicación.
gbc.gridwidth = 1; // Vuelve a una columna.

gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.BOTH; // Tabla en 2 columnas.
panel.add(scroll, gbc); // Muestra la tabla de movimientos.
gbc.gridwidth = 1; // Vuelve a una columna.

gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST; // Etiqueta a la derecha.
panel.add(new JLabel("Motivo (*) :"), gbc); // Etiqueta de motivo obligatorio.
gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST; // Campo flexible: se estira, no se aplasta.
panel.add(txtMotivo, gbc); // Campo de motivo.

gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST; // Etiqueta a la derecha.
panel.add(new JLabel("Contraseña admin (*):"), gbc); // Etiqueta de confirmación.
gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST; // Campo flexible: se estira, no se aplasta.
panel.add(txtPassword, gbc); // Campo de contraseña.

gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST; // Resultado en 2 columnas.
panel.add(lblResultado, gbc); // Mensaje del último borrado.
gbc.gridwidth = 1; // Vuelve a una columna.

JButton btnEliminar = new JButton("Eliminar día"); // Botón eliminar día.
btnEliminar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.
JButton btnCerrar = new JButton("Cerrar"); // Botón cerrar.
btnCerrar.setPreferredSize(new Dimension(ANCHO_BOTON, ALTO_BOTON)); // Medida fija.
JPanel panelBotones = new JPanel(new FlowLayout()); // Fila centrada.
panelBotones.add(btnEliminar); // Agrega eliminar día.
panelBotones.add(btnCerrar); // Agrega cerrar.

add(panel, BorderLayout.CENTER); // Cuadrícula al centro.
add(panelBotones, BorderLayout.SOUTH); // Botones abajo.

pack(); // Tamaño automático según el contenido (letra 15 incluida).
setLocationRelativeTo(owner); // Centra sobre el padre (después de pack).

cargarMovimientos(); // Llena la tabla al abrir.

btnEliminar.addActionListener(new ActionListener() { // Escucha clic en eliminar.
@Override
public void actionPerformed(ActionEvent e) { eliminar(); } // Borra el día elegido.
}); // Fin del listener.

btnCerrar.addActionListener(new ActionListener() { // Escucha clic en cerrar.
@Override
public void actionPerformed(ActionEvent e) { dispose(); } // Cierra el diálogo.
}); // Fin del listener.
} // Fin del constructor.

// Corta "2026-09-14 08:00:00" a "08:00" para leer la tabla.
private String horaCorta(String hora) { // Recibe la hora guardada.
if (hora == null) { return ""; } // Sin hora.
if (hora.equals("AJUSTE")) { return "AJUSTE"; } // Ajuste de horas.
if (hora.length() >= 16) { return hora.substring(11, 16); } // Solo HH:mm.
return hora; // Devuelve como está.
} // Fin de horaCorta.

// Consulta los movimientos del alumno y rellena la tabla.
private void cargarMovimientos() { // Refresca la tabla.
try { // Intenta leer la BD.
listaActual = servicio.obtenerMovimientos(estudiante.getId()); // Días y ajustes.
modelo.setRowCount(0); // Limpia filas actuales.
for (Asistencia a : listaActual) { // Recorre cada movimiento.
modelo.addRow(new Object[] { a.getFecha(), horaCorta(a.getHoraEntrada()), horaCorta(a.getHoraSalida()), a.getMinutos() + " min", a.getEstado() }); // Renglón.
} // Fin del recorrido.
} catch (SQLException ex) { // Captura error de BD.
JOptionPane.showMessageDialog(this, "Error al cargar movimientos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Muestra error.
} // Fin del catch.
} // Fin de cargarMovimientos.

// Borra el movimiento elegido con motivo, contraseña y confirmación.
private void eliminar() { // Procesa el borrado.
int fila = tabla.getSelectedRow(); // Índice de la fila elegida.
if (fila == -1) { // Si no hay selección...
JOptionPane.showMessageDialog(this, "Seleccione un día de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE); // ...avisa.
return; // Corta ejecución.
} // Fin de validación.
String motivo = txtMotivo.getText().trim(); // Lee el motivo.
if (motivo.isEmpty()) { // Motivo obligatorio.
JOptionPane.showMessageDialog(this, "El motivo es obligatorio.", "Validacion", JOptionPane.WARNING_MESSAGE); // Avisa.
return; // Corta ejecución.
} // Fin de validación de motivo.
String password = new String(txtPassword.getPassword()); // Lee la contraseña de confirmación.
if (!SeguridadUtil.verificar(password, admin.getPasswordHash())) { // Compara contra el hash del admin.
JOptionPane.showMessageDialog(this, "Contrasena incorrecta. El borrado no se aplico.", "Seguridad", JOptionPane.WARNING_MESSAGE); // Rechaza sin contraseña válida.
return; // Corta ejecución.
} // Fin de validación de contraseña.
Asistencia sel = listaActual.get(fila); // Movimiento elegido.
int confirmacion = JOptionPane.showConfirmDialog(this, // Pregunta al administrador.
"Se eliminará el movimiento del " + sel.getFecha() + " (" + sel.getMinutos() + " min)." + // Identifica el día.
"\nLas horas se restarán del acumulado." + // Aclara el efecto.
"\nEl borrado quedará firmado en auditoría con el motivo." + // Aclara la responsabilidad.
"\n¿Desea continuar?", // Pregunta final.
"Eliminar asistencia", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE); // Título y tipo de diálogo.
if (confirmacion == JOptionPane.YES_OPTION) { // Solo si confirmó explícitamente...
try { // Intenta el borrado.
String msg = servicio.eliminarAsistencia(estudiante.getId(), sel.getId(), motivo, admin.getId()); // Borra el día.
lblResultado.setText(msg); // Muestra el resultado.
if (msg.startsWith("Movimiento ")) { // Solo si se borró...
txtMotivo.setText(""); // Limpia el motivo.
txtPassword.setText(""); // Limpia la contraseña.
cargarMovimientos(); // Refresca la tabla para borrar otro día.
} // Fin de limpieza.
} catch (SQLException ex) { // Error de base de datos.
JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Muestra el motivo exacto.
} // Fin del catch.
} // Fin de validación de confirmación.
} // Fin de eliminar.
} // Fin de la clase DialogoEliminarAsistencia.
