package ui;

import java.util.Scanner;

public class LecturaConsola {

    private Scanner scanner;

    public LecturaConsola() {
        this.scanner = new Scanner(System.in);
    }

    public String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine();
            if (entrada != null && !entrada.trim().isEmpty()) {
                return entrada.trim();
            }
            System.out.println("  [!] Este campo no puede quedar vacío. Intente nuevamente.");
        }
    }

    public String leerTextoOpcional(String mensaje) {
        System.out.print(mensaje);
        String entrada = scanner.nextLine();
        return (entrada == null) ? "" : entrada.trim();
    }

    public int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine();
            try {
                return Integer.parseInt(entrada.trim());
            } catch (NumberFormatException e) {
                System.out.println("  [!] Entrada inválida: debe ingresar un número entero.");
            }
        }
    }

    public int leerEnteroEnRango(String mensaje, int minimo, int maximo) {
        while (true) {
            int valor = leerEntero(mensaje);
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
            System.out.println("  [!] Debe ingresar una opción entre " + minimo + " y " + maximo + ".");
        }
    }

    public double leerDecimal(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine();
            try {
                String normalizado = entrada.trim().replace(',', '.');
                return Double.parseDouble(normalizado);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Entrada inválida: debe ingresar un valor numérico (ej. 1500.50).");
            }
        }
    }

    public boolean leerConfirmacion(String mensaje) {
        while (true) {
            System.out.print(mensaje + " (S/N): ");
            String entrada = scanner.nextLine();
            if (entrada != null) {
                String limpio = entrada.trim().toUpperCase();
                if ("S".equals(limpio) || "SI".equals(limpio) || "SÍ".equals(limpio)) {
                    return true;
                }
                if ("N".equals(limpio) || "NO".equals(limpio)) {
                    return false;
                }
            }
            System.out.println("  [!] Responda con S (Sí) o N (No).");
        }
    }

    public void pausar() {
        System.out.print("\nPresione ENTER para continuar...");
        scanner.nextLine();
    }

    public void cerrar() {
        if (scanner != null) {
            scanner.close();
        }
    }
}