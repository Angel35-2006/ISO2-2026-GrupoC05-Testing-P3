package es.uclm.esi.iso2.testing.p3;

import es.uclm.esi.iso2.testing.p3.service.ServicioRiego;
import es.uclm.esi.iso2.testing.p3.ui.AplicacionRiego;
import es.uclm.esi.iso2.testing.p3.ui.Consola;

/** Punto de entrada: solo conecta las piezas. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Consola consola = new Consola(System.in, System.out);
        try {
            new AplicacionRiego(consola, new ServicioRiego()).ejecutar();
        } catch (IllegalStateException e) {
            consola.escribir("Ejecución interrumpida: " + e.getMessage());
        }
    }
}
