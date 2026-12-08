package com.seq.sisas.utilidad; // Utilidades del sistema.

import javax.swing.JTextField; // Campo de texto.
import javax.swing.text.AbstractDocument; // Documento editable.
import javax.swing.text.AttributeSet; // Atributos del texto.
import javax.swing.text.BadLocationException; // Error de posición.
import javax.swing.text.DocumentFilter; // Filtro de escritura.

/** Auto-formato de fecha aaaa-mm-dd con guion automático (PASO 86). */
public class FormatoFecha { // Utilidad de fechas.

    /** Instala el auto-formato aaaa-mm-dd en el campo dado. */
    public static void aplicar(JTextField campo) { // Aplica filtro.
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new FiltroFecha()); // Filtro.
    } // Fin de aplicar.

    /** Filtro que deja solo dígitos y pone el guion en aaaa-mm-dd. */
    private static class FiltroFecha extends DocumentFilter { // Filtro interno.

        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                throws BadLocationException { // Al escribir.
            replace(fb, offset, 0, text, attr); // Trata igual que reemplazar.
        } // Fin de insertString.

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException { // Al escribir o pegar.
            String actual = fb.getDocument().getText(0, fb.getDocument().getLength()); // Texto actual.
            StringBuilder sb = new StringBuilder(actual); // Copia editable.
            sb.replace(offset, offset + length, text == null ? "" : text); // Aplica el cambio.
            String digitos = sb.toString().replaceAll("[^0-9]", ""); // Solo dígitos.
            if (digitos.length() > 8) { // Máximo 8 dígitos...
                digitos = digitos.substring(0, 8); // ...recorta el resto.
            } // Fin de límite.
            StringBuilder out = new StringBuilder(); // Texto formateado.
            for (int i = 0; i < digitos.length(); i++) { // Recorre dígitos.
                if (i == 4 || i == 6) { // Después del año y del mes...
                    out.append('-'); // ...pone el guion.
                } // Fin de guion.
                out.append(digitos.charAt(i)); // Agrega dígito.
            } // Fin del recorrido.
            fb.replace(0, fb.getDocument().getLength(), out.toString(), attrs); // Escribe formateado.
        } // Fin de replace.

        @Override
        public void remove(FilterBypass fb, int offset, int length) throws BadLocationException { // Al borrar.
            replace(fb, offset, length, "", null); // Re-formatea sin lo borrado.
        } // Fin de remove.
    } // Fin de FiltroFecha.
} // Fin de FormatoFecha.
