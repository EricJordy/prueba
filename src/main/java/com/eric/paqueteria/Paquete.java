package com.eric.paqueteria;
/*
 * autor: Eric Campoverde y Cristian Arias
 * Fecha y versión: 27/10/2025  Versión: 1.0
 * Descripción: Clase base ABSTRACTA que modela un envío de paquetería.
 * Aporta los atributos comunes (peso y dimensiones), valida rangos,
 * ofrece utilidades de volumen y recargo volumétrico,
 * y define el contrato de cálculo de costo (método abstracto).
 */

public abstract class Paquete {

    // ====== ATRIBUTOS PRIVADOS (ENCAPSULADOS) ======
    private double pesoKg;      // Rango general: 0.01 - 50.0 (Internacional restringe a 30.0)
    private double largoCm;     // Rango: 1 - 200
    private double anchoCm;     // Rango: 1 - 200
    private double altoCm;      // Rango: 1 - 200
    private String contenido;   // No vacío, no nulo

    /*
     * Constructor:
     * Inicializa y valida todos los atributos. Lanza IllegalArgumentException si algo no es válido.
     */
    public Paquete(double pesoKg, double largoCm, double anchoCm, double altoCm, String contenido) {
        setPesoKg(pesoKg);               // usa validación centralizada
        setLargoCm(largoCm);
        setAnchoCm(anchoCm);
        setAltoCm(altoCm);
        setContenido(contenido);
    }

    // - GETTERS PÚBLICOS -
    public double getPesoKg()   { return pesoKg; }
    public double getLargoCm()  { return largoCm; }
    public double getAnchoCm()  { return anchoCm; }
    public double getAltoCm()   { return altoCm; }
    public String getContenido(){ return contenido; }

    // ====== SETTERS PÚBLICOS (con validación) ======
    public void setPesoKg(double pesoKg) {
        validarRango(pesoKg, 0.01, 50.0, "pesoKg");
        this.pesoKg = redondear2(pesoKg);
    }

    public void setLargoCm(double largoCm) {
        validarRango(largoCm, 1.0, 200.0, "largoCm");
        this.largoCm = redondear2(largoCm);
    }

    public void setAnchoCm(double anchoCm) {
        validarRango(anchoCm, 1.0, 200.0, "anchoCm");
        this.anchoCm = redondear2(anchoCm);
    }

    public void setAltoCm(double altoCm) {
        validarRango(altoCm, 1.0, 200.0, "altoCm");
        this.altoCm = redondear2(altoCm);
    }

    public void setContenido(String contenido) {
        if (contenido == null || contenido.trim().isEmpty())
            throw new IllegalArgumentException("contenido no puede estar vacío");
        this.contenido = contenido.trim().toUpperCase(); // normalizamos a MAYÚSCULAS
    }

    // - UTILIDADES COMUNES -

    /*
     * volumenLitros:
     * Cálculo: (largo * ancho * alto) / 1000.0
     * Se marca como 'final' para fijar el cálculo en todas las subclases.
     */
    public final double volumenLitros() {
        double litros = (largoCm * anchoCm * altoCm) / 1000.0;
        return redondear2(litros);
    }

    /*
     * recargoVolumetrico:
     * Si el volumen supera 100 L, se cobra USD 5.00, caso contrario USD 0.00.
     */
    protected double recargoVolumetrico() {
        return volumenLitros() > 100.0 ? 5.00 : 0.00;
    }

    /*
     * calcularCosto:
     * Delega en las subclases la fórmula específica.
     */
    public abstract double calcularCosto();

    /*
     * resumen:
     * Devuelve una línea informativa con nombre de clase, peso, volumen y costo final.
     */
    public String resumen() {
        double costo = calcularCosto();
        return String.format("[%s] Peso: %.2f kg | Volumen: %.2f L | Costo: USD %.2f",
                this.getClass().getSimpleName(), getPesoKg(), volumenLitros(), costo);
    }

    // - VALIDACIONES Y FORMATEO -
    protected void validarRango(double valor, double min, double max, String nombre) {
        if (Double.isNaN(valor) || valor < min || valor > max)
            throw new IllegalArgumentException(nombre + " fuera de rango (" + min + " - " + max + ")");
    }

    protected double redondear2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
