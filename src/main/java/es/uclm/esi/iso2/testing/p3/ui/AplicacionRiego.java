package es.uclm.esi.iso2.testing.p3.ui;

import java.time.LocalTime;

import es.uclm.esi.iso2.testing.p3.domain.AccionRiego;
import es.uclm.esi.iso2.testing.p3.domain.EstadoInvernadero;
import es.uclm.esi.iso2.testing.p3.service.ServicioRiego;

/**
 * Controlador de la interfaz de consola: pide los datos, construye el estado y muestra la
 * recomendación. El dominio no conoce esta clase; ella solo usa el dominio.
 */
public class AplicacionRiego {

    private final Consola consola;
    private final ServicioRiego servicio;

    public AplicacionRiego(Consola consola, ServicioRiego servicio) {
        if (consola == null || servicio == null) {
            throw new IllegalArgumentException("La consola y el servicio no pueden ser nulos.");
        }
        this.consola = consola;
        this.servicio = servicio;
    }

    /**
     * Pide los datos hasta que formen un estado válido y muestra la acción recomendada.
     *
     * @return la acción recomendada
     */
    public AccionRiego ejecutar() {
        consola.escribir("=== Recomendación de riego para invernaderos ===");
        EstadoInvernadero estado = leerEstado();
        AccionRiego accion = servicio.determinarAccionRiego(estado);
        consola.escribir("Recomendación: " + accion.getDescripcion());
        return accion;
    }

    private EstadoInvernadero leerEstado() {
        while (true) {
            double humedad = consola.leerDecimal("Humedad del suelo (%)");
            double temperatura = consola.leerDecimal("Temperatura ambiente (ºC)");
            boolean lluvia = consola.leerSiNo("¿Hay previsión de lluvia en las próximas 24 horas?");
            LocalTime hora = consola.leerHora("Hora actual");
            try {
                return new EstadoInvernadero(humedad, temperatura, lluvia, hora);
            } catch (IllegalArgumentException e) {
                consola.escribir("Datos no válidos: " + e.getMessage() + " Vuelva a introducirlos.");
            }
        }
    }
}
