package es.uclm.esi.iso2.testing.p3.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Componente de entrada/salida por línea de comandos. Recibe los flujos por constructor
 * para poder sustituirlos (por ejemplo, en pruebas) sin tocar System.in / System.out.
 * Si el usuario escribe un valor con formato incorrecto, se le vuelve a pedir.
 */
public class Consola {

    private final Scanner entrada;
    private final PrintStream salida;

    public Consola(InputStream entrada, PrintStream salida) {
        if (entrada == null || salida == null) {
            throw new IllegalArgumentException("Los flujos de entrada y salida no pueden ser nulos.");
        }
        this.entrada = new Scanner(entrada);
        this.salida = salida;
    }

    public void escribir(String mensaje) {
        salida.println(mensaje);
    }

    /** Lee un número decimal; admite coma o punto como separador. */
    public double leerDecimal(String pregunta) {
        while (true) {
            String texto = leerLinea(pregunta).replace(',', '.');
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                escribir("Valor no válido: escriba un número (por ejemplo 35,5).");
            }
        }
    }

    /** Lee una respuesta sí/no (s, si, sí, n, no). */
    public boolean leerSiNo(String pregunta) {
        while (true) {
            String texto = leerLinea(pregunta + " (s/n)").toLowerCase();
            if (texto.equals("s") || texto.equals("si") || texto.equals("sí")) {
                return true;
            }
            if (texto.equals("n") || texto.equals("no")) {
                return false;
            }
            escribir("Valor no válido: responda 's' o 'n'.");
        }
    }

    /** Lee una hora en formato HH:mm. */
    public LocalTime leerHora(String pregunta) {
        while (true) {
            String texto = leerLinea(pregunta + " (HH:mm)");
            try {
                return LocalTime.parse(texto);
            } catch (DateTimeParseException e) {
                escribir("Valor no válido: use el formato HH:mm (por ejemplo 09:30).");
            }
        }
    }

    private String leerLinea(String pregunta) {
        salida.print(pregunta + ": ");
        try {
            return entrada.nextLine().trim();
        } catch (NoSuchElementException e) {
            throw new IllegalStateException("No hay más datos de entrada.", e);
        }
    }
}
