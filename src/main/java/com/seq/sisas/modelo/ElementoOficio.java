package com.seq.sisas.modelo; // Paquete de entidades.

/**
 * ElementoOficio: un bloque del diseño del oficio (texto o imagen).
 * CONEXIONES:
 * - Es dibujado por com.seq.sisas.ui.PanelDisenoOficio.
 * - El diseño completo se guarda en datos/oficio_diseno.properties (PASO 48).
 */
public class ElementoOficio { // Entidad del diseño.

    private String tipo; // "TEXTO" o "IMAGEN".
    private String texto; // Contenido (solo TEXTO).
    private String rutaImagen; // Ruta del recurso o archivo (solo IMAGEN).
    private int x; // Posición izquierda en la hoja.
    private int y; // Posición superior en la hoja.
    private int ancho; // Ancho en píxeles.
    private int alto; // Alto en píxeles.
    private int tamano; // Tamaño de fuente en puntos (solo TEXTO).
    private boolean negrita; // Negrita (solo TEXTO).
    private String alineacion; // IZQUIERDA, CENTRO, DERECHA o JUSTIFICADO.
    private double interlineado; // 1.0 o 1.5 (solo TEXTO).
    private int rotacion; // Grados de giro (solo IMAGEN).
    private boolean fondo; // true = membrete de fondo, no se mueve ni se borra.
    private String color; // Color del texto: NEGRO, ROJO o DORADO (solo TEXTO).

    // Constructor vacío.
    public ElementoOficio() { // Crea el elemento con valores por defecto.
        this.tipo = "TEXTO"; // Por defecto es texto.
        this.texto = ""; // Sin contenido.
        this.rutaImagen = ""; // Sin imagen.
        this.alineacion = "IZQUIERDA"; // Alineación por defecto.
        this.interlineado = 1.0; // Interlineado por defecto.
        this.rotacion = 0; // Sin giro.
        this.fondo = false; // No es fondo.
        this.color = "NEGRO"; // Color por defecto.
    } // Fin del constructor.

    public String getTipo() { return tipo; } // Lee el tipo.
    public void setTipo(String tipo) { this.tipo = tipo; } // Asigna el tipo.
    public String getTexto() { return texto; } // Lee el texto.
    public void setTexto(String texto) { this.texto = texto; } // Asigna el texto.
    public String getRutaImagen() { return rutaImagen; } // Lee la ruta de imagen.
    public void setRutaImagen(String rutaImagen) { this.rutaImagen = rutaImagen; } // Asigna la ruta de imagen.
    public int getX() { return x; } // Lee la posición izquierda.
    public void setX(int x) { this.x = x; } // Asigna la posición izquierda.
    public int getY() { return y; } // Lee la posición superior.
    public void setY(int y) { this.y = y; } // Asigna la posición superior.
    public int getAncho() { return ancho; } // Lee el ancho.
    public void setAncho(int ancho) { this.ancho = ancho; } // Asigna el ancho.
    public int getAlto() { return alto; } // Lee el alto.
    public void setAlto(int alto) { this.alto = alto; } // Asigna el alto.
    public int getTamano() { return tamano; } // Lee el tamaño de fuente.
    public void setTamano(int tamano) { this.tamano = tamano; } // Asigna el tamaño de fuente.
    public boolean isNegrita() { return negrita; } // Lee si es negrita.
    public void setNegrita(boolean negrita) { this.negrita = negrita; } // Asigna negrita.
    public String getAlineacion() { return alineacion; } // Lee la alineación.
    public void setAlineacion(String alineacion) { this.alineacion = alineacion; } // Asigna la alineación.
    public double getInterlineado() { return interlineado; } // Lee el interlineado.
    public void setInterlineado(double interlineado) { this.interlineado = interlineado; } // Asigna el interlineado.
    public int getRotacion() { return rotacion; } // Lee la rotación.
    public void setRotacion(int rotacion) { this.rotacion = rotacion; } // Asigna la rotación.
    public boolean isFondo() { return fondo; } // Lee si es fondo.
    public void setFondo(boolean fondo) { this.fondo = fondo; } // Asigna si es fondo.
    public String getColor() { return color; } // Lee el color.
    public void setColor(String color) { this.color = color; } // Asigna el color.
} // Fin de la clase ElementoOficio.