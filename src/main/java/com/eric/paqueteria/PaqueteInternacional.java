package com.eric.paqueteria;
/*
 * autor: Eric Campoverde y Cristian Arias
 * Fecha y versión: 27/10/2025  Versión: 1.0
 * Descripción: Subclase para envíos fuera del país. Restringe peso <= 30 kg,
 * aplica tarifa base, arancel según contenido y recargo por región,
 * además del recargo volumétrico si corresponde.
 */

public class PaqueteInternacional extends Paquete {

    // Regiones válidas
    private String region; // LATAM, NORTH_AMERICA, EUROPE, ASIA, AFRICA, OCEANIA

    public PaqueteInternacional(double pesoKg, double largoCm, double anchoCm, double altoCm,
                                String contenido, String region) {
        super(pesoKg, largoCm, anchoCm, altoCm, contenido);
        // Regla: peso máximo 30 kg. Si excede, excepción.
        if (getPesoKg() > 30.0) throw new IllegalArgumentException("pesoKg máximo para internacional es 30.0");
        setRegion(region);
    }

    // Sobrescribimos setter de peso para mantener la restricción en modificaciones
    public void setPesoKgInternacional(double pesoKg) {
        if (pesoKg > 30.0) throw new IllegalArgumentException("pesoKg máximo para internacional es 30.0");
        super.setPesoKg(pesoKg);
    }

    public void setRegion(String region) {
        if (region == null) throw new IllegalArgumentException("region no puede ser nula");
        String r = region.trim().toUpperCase();
        if (!(r.equals("LATAM") || r.equals("NORTH_AMERICA") || r.equals("EUROPE") ||
                r.equals("ASIA") || r.equals("AFRICA") || r.equals("OCEANIA")))
            throw new IllegalArgumentException("region inválida (LATAM, NORTH_AMERICA, EUROPE, ASIA, AFRICA, OCEANIA)");
        this.region = r;
    }

    public String getRegion() { return region; }

    /*
     * calcularCosto (Internacional):
     * - Tarifa base: 10.00 + (2.50 * pesoKg)
     * - Arancel por contenido:
     *   DOCUMENTOS: +0 | ELECTRONICA: +8 | TEXTILES: +4 | Otro: +6
     * - Recargo por región:
     *   LATAM: +5 | EUROPE/NORTH_AMERICA: +8 | ASIA/AFRICA/OCEANIA: +12
     * - Sumar recargoVolumetrico()
     */
    @Override
    public double calcularCosto() {
        double base = 10.00 + (2.50 * getPesoKg());

        // Arancel por contenido
        String c = getContenido(); // ya viene en MAYÚSCULAS
        double arancel = switch (c) {
            case "DOCUMENTOS" -> 0.0;
            case "ELECTRONICA" -> 8.0;
            case "TEXTILES" -> 4.0;
            default -> 6.0;
        };

        // Recargo por región
        double recargoRegion = switch (region) {
            case "LATAM" -> 5.0;
            case "EUROPE", "NORTH_AMERICA" -> 8.0;
            default -> 12.0; // ASIA, AFRICA, OCEANIA
        };

        double total = base + arancel + recargoRegion + recargoVolumetrico();
        return Math.round(total * 100.0) / 100.0;
    }
}
