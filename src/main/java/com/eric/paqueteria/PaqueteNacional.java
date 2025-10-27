package com.eric.paqueteria;
/*
 * autor: Eric Campoverde y Cristian Arias
 * Fecha y versión: 27/10/2025  Versión: 1.0
 * Descripción: Subclase para envíos dentro del país. Aplica tarifa base por peso,
 * recargos por zona y recargo volumétrico si corresponde.
 */

public class PaqueteNacional extends Paquete {

    // Zonas válidas según enunciado
    private String zona; // "COSTA", "SIERRA", "ORIENTE", "GALAPAGOS"

    public PaqueteNacional(double pesoKg, double largoCm, double anchoCm, double altoCm,
                           String contenido, String zona) {
        super(pesoKg, largoCm, anchoCm, altoCm, contenido);
        setZona(zona);
    }

    // Setter con validación y normalización
    public void setZona(String zona) {
        if (zona == null) throw new IllegalArgumentException("zona no puede ser nula");
        String z = zona.trim().toUpperCase();
        if (!(z.equals("COSTA") || z.equals("SIERRA") || z.equals("ORIENTE") || z.equals("GALAPAGOS")))
            throw new IllegalArgumentException("zona inválida (COSTA, SIERRA, ORIENTE, GALAPAGOS)");
        this.zona = z;
    }

    public String getZona() { return zona; }

    /*
     * calcularCosto (Nacional):
     * - Tarifa base: 3.00 + (1.20 * pesoKg)
     * - Recargo por zona:
     *   ORIENTE: +2.00 | GALAPAGOS: +6.00 | COSTA/SIERRA: +0
     * - Sumar recargoVolumetrico() si aplica
     */
    @Override
    public double calcularCosto() {
        double base = 3.00 + (1.20 * getPesoKg());
        double recargoZona = switch (zona) {
            case "ORIENTE" -> 2.00;
            case "GALAPAGOS" -> 6.00;
            default -> 0.00; // COSTA, SIERRA
        };
        double total = base + recargoZona + recargoVolumetrico();
        return Math.round(total * 100.0) / 100.0;
    }
}
