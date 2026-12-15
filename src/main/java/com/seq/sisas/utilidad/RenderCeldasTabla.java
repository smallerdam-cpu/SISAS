package com.seq.sisas.utilidad; // Paquete de utilidades del sistema.

import java.awt.Color; // Colores de las filas.
import java.awt.Component; // Celda que se pinta.
import javax.swing.JTable; // Tabla que se está pintando.
import javax.swing.table.DefaultTableCellRenderer; // Pintor base de celdas.

/**
 * RenderCeldasTabla: filas alternadas blanco / azul claro, estilo Excel,
 * para que la vista siga el renglón sin marearse con todo blanco.
 * CONEXIONES:
 * - Lo usan todas las ventanas con tabla: Gestión de Estudiantes, Reportes,
 *   Auditoría, Estudiantes activos, Instituciones, Administradores y
 *   Eliminar asistencia.
 * - La fila seleccionada conserva el azul marino del tema. PASO 129.
 */
public class RenderCeldasTabla extends DefaultTableCellRenderer { // Pintor de celdas.

    private static final Color FILA_BLANCA = Color.WHITE; // Fila par.
    private static final Color FILA_AZUL = new Color(217, 226, 243); // Fila impar, azul claro Excel.

    // Pinta cada celda según su fila (par blanca, impar azul claro).
    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
            boolean conFoco, int fila, int columna) { // Celda a pintar.
        Component celda = super.getTableCellRendererComponent(tabla, valor, seleccionada, conFoco,
                fila, columna); // Pintado base (texto y letra).
        if (seleccionada) { // Fila elegida...
            celda.setBackground(tabla.getSelectionBackground()); // ...azul marino del tema.
            celda.setForeground(tabla.getSelectionForeground()); // ...letra blanca.
        } else { // Fila normal...
            celda.setBackground(fila % 2 == 0 ? FILA_BLANCA : FILA_AZUL); // ...alternada.
            celda.setForeground(tabla.getForeground()); // ...letra del tema.
        } // Fin de colores.
        setBorder(noFocusBorder); // Sin marco de foco, se ve limpio.
        return celda; // Devuelve la celda pintada.
    } // Fin de getTableCellRendererComponent.
} // Fin de la clase RenderCeldasTabla.
