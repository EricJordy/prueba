package com.eric.paqueteria;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
/*
 * autor: Eric Campoverde y Cristian Arias
 * Fecha y versión: 27/10/2025  Versión: 1.0
 * Descripción: Programa principal en consola que nos p ermite crear paquetes nacionales e internacionales,
 */

public class Main {

    // Almacenamos en memoria los paquetes creados durante la sesión
    private static final List<Paquete> lista = new ArrayList<>();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int op;
        do {
            System.out.println("\n --- PAQUETERÍA --- MENÚ ---");
            System.out.println("1) Crear un paquete Nacional");
            System.out.println("2) Crear un paquete Nacional de GALÁPAGOS");
            System.out.println("3) Crear Paquete Internacional");
            System.out.println("4) Mostrar resumen");
            System.out.println("5) Probar excepción: Internacional de 35 kg");
            System.out.println("6) Probar setter inválido (encapsulamiento)");
            System.out.println("0) Salir");
            System.out.print("Opción: ");
            op = leerEnteroEnRango(0, 6);

            try {
                switch (op) {
                    case 1 -> lista.add(crearPaqueteNacional(false));
                    case 2 -> lista.add(crearPaqueteNacional(true));
                    case 3 -> lista.add(crearPaqueteInternacional());
                    case 4 -> mostrarResumenes();
                    case 5 -> probarExcepcionInternacional35Kg();
                    case 6 -> probarSetterInvalido();
                    case 0 -> System.out.println("Fin del programa. ¡Gracias!");
                }
            } catch (IllegalArgumentException ex) {
                // Capturamos validaciones fallidas de constructores/setters
                System.out.println("⚠ Error: " + ex.getMessage());
            }
        } while (op != 0);
    }

    // CASOS DEL MENÚ

    private static Paquete crearPaqueteNacional(boolean galapagos) {
        System.out.println("\n-- Crear Paquete Nacional --");
        double peso = leerDouble("Peso (kg) [0.01 - 50.0]: ", 0.01, 50.0);
        double largo = leerDouble("Largo (cm) [1 - 200]: ", 1, 200);
        double ancho = leerDouble("Ancho (cm) [1 - 200]: ", 1, 200);
        double alto  = leerDouble("Alto (cm) [1 - 200]: ", 1, 200);
        String contenido = leerTextoNoVacio("Contenido (DOCUMENTOS/ELECTRONICA/TEXTILES/U OTRO): ");

        String zona = galapagos ? "GALAPAGOS" :
                leerZona("Zona (COSTA, SIERRA, ORIENTE, GALAPAGOS): ");

        PaqueteNacional pn = new PaqueteNacional(peso, largo, ancho, alto, contenido, zona);
        System.out.println("→ Creado: " + pn.resumen());
        return pn;
    }

    private static Paquete crearPaqueteInternacional() {
        System.out.println("\n-- Crear Paquete Internacional --");
        double peso = leerDouble("Peso (kg) [0.01 - 30.0]: ", 0.01, 30.0); // ya forzamos el rango visible
        double largo = leerDouble("Largo (cm) [1 - 200]: ", 1, 200);
        double ancho = leerDouble("Ancho (cm) [1 - 200]: ", 1, 200);
        double alto  = leerDouble("Alto (cm) [1 - 200]: ", 1, 200);
        String contenido = leerTextoNoVacio("Contenido (DOCUMENTOS/ELECTRONICA/TEXTILES/U OTRO): ");
        String region = leerRegion("Región (LATAM, NORTH_AMERICA, EUROPE, ASIA, AFRICA, OCEANIA): ");

        PaqueteInternacional pi = new PaqueteInternacional(peso, largo, ancho, alto, contenido, region);
        System.out.println("→ Creado: " + pi.resumen());
        return pi;
    }

    private static void mostrarResumenes() {
        if (lista.isEmpty()) {
            System.out.println("No hay paquetes registrados.");
            return;
        }
        System.out.println("\n-- RESÚMENES --");
        for (Paquete p : lista) {
            // POLIMORFISMO: cada objeto invoca su calcularCosto propio
            System.out.println(p.resumen());
        }
    }

    private static void probarExcepcionInternacional35Kg() {
        System.out.println("\n-- Prueba: Internacional de 35 kg (debe fallar) --");
        try {
            Paquete p = new PaqueteInternacional(35.0, 50, 40, 30, "DOCUMENTOS", "EUROPE");
            lista.add(p); // no debería llegar aquí
        } catch (IllegalArgumentException ex) {
            System.out.println("Excepción capturada correctamente: " + ex.getMessage());
        }
    }

    private static void probarSetterInvalido() {
        System.out.println("\n-- Prueba: Setter inválido --");
        if (lista.isEmpty()) {
            System.out.println("Cree primero un paquete para modificar.");
            return;
        }
        Paquete primero = lista.get(0);
        System.out.println("Objeto seleccionado: " + primero.resumen());

        // Intento 1: contenido vacío
        try {
            primero.setContenido("   ");
            System.out.println("Setter contenido aplicado (no debería verse).");
        } catch (IllegalArgumentException ex) {
            System.out.println("Encapsulamiento OK (contenido): " + ex.getMessage());
        }

        // Intento 2: si es internacional, intentar peso > 30 con su setter específico
        if (primero instanceof PaqueteInternacional pi) {
            try {
                pi.setPesoKgInternacional(31.0);
                System.out.println("Setter peso internacional aplicado (no debería verse).");
            } catch (IllegalArgumentException ex) {
                System.out.println("Encapsulamiento OK (peso internacional): " + ex.getMessage());
            }
        } else {
            // Si es nacional, probamos un rango inválido genérico
            try {
                primero.setLargoCm(0.5); // fuera de rango
                System.out.println("Setter largo aplicado (no debería verse).");
            } catch (IllegalArgumentException ex) {
                System.out.println("Encapsulamiento OK (largo): " + ex.getMessage());
            }
        }
    }

    // ====== UTILIDADES DE LECTURA CON REPREGUNTA ======

    private static int leerEnteroEnRango(int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v < min || v > max) {
                    System.out.print("Ingrese un número entre " + min + " y " + max + ": ");
                    continue;
                }
                return v;
            } catch (Exception e) {
                System.out.print("Número inválido. Intente de nuevo: ");
            }
        }
    }

    private static double leerDouble(String etiqueta, double min, double max) {
        System.out.print(etiqueta);
        while (true) {
            try {
                double v = Double.parseDouble(sc.nextLine().trim());
                if (v < min || v > max) {
                    System.out.print("Valor fuera de rango. Intente (" + min + " - " + max + "): ");
                    continue;
                }
                return Math.round(v * 100.0) / 100.0;
            } catch (Exception e) {
                System.out.print("Valor inválido. Intente: ");
            }
        }
    }

    private static String leerTextoNoVacio(String etiqueta) {
        System.out.print(etiqueta);
        while (true) {
            String s = sc.nextLine();
            if (s != null && !s.trim().isEmpty())
                return s.trim().toUpperCase();
            System.out.print("No puede estar vacío. Intente: ");
        }
    }

    private static String leerZona(String etiqueta) {
        System.out.print(etiqueta);
        while (true) {
            String z = sc.nextLine().trim().toUpperCase();
            if (z.equals("COSTA") || z.equals("SIERRA") || z.equals("ORIENTE") || z.equals("GALAPAGOS"))
                return z;
            System.out.print("Zona inválida. Intente (COSTA, SIERRA, ORIENTE, GALAPAGOS): ");
        }
    }

    private static String leerRegion(String etiqueta) {
        System.out.print(etiqueta);
        while (true) {
            String r = sc.nextLine().trim().toUpperCase();
            if (r.equals("LATAM") || r.equals("NORTH_AMERICA") || r.equals("EUROPE")
                    || r.equals("ASIA") || r.equals("AFRICA") || r.equals("OCEANIA"))
                return r;
            System.out.print("Región inválida. Intente (LATAM, NORTH_AMERICA, EUROPE, ASIA, AFRICA, OCEANIA): ");
        }
    }
}
