package es.uclm.esi.iso2.testing.p3.service;

import java.time.LocalTime;

import es.uclm.esi.iso2.testing.p3.domain.AccionRiego;
import es.uclm.esi.iso2.testing.p3.domain.EstadoInvernadero;

/**
 * Lógica de negocio: decide la recomendación de riego a partir del estado del invernadero.
 * No depende de la interfaz de usuario.
 */
public class ServicioRiego {

    private static final LocalTime INICIO_MAXIMA_INSOLACION = LocalTime.of(12, 0);
    private static final LocalTime FIN_MAXIMA_INSOLACION = LocalTime.of(16, 0);

    /**
     * Aplica las reglas en este orden de prioridad (ver README): drenaje de emergencia,
     * franja de máxima insolación, lluvia, riego estándar y, si no se cumple ninguna,
     * {@link AccionRiego#SIN_ACCION}.
     *
     * @param estado estado del invernadero, no nulo
     * @return la acción recomendada
     * @throws IllegalArgumentException si el estado es nulo
     */
    public AccionRiego determinarAccionRiego(EstadoInvernadero estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del invernadero no puede ser nulo.");
        }

        double humedad = estado.getHumedadSuelo();
        double temperatura = estado.getTemperaturaAmbiente();
        boolean lluvia = estado.isPrevisionLluvia();
        LocalTime hora = estado.getHoraActual();

        if (humedad > 60.0 && temperatura < 5.0) {
            return AccionRiego.DRENAJE_EMERGENCIA;
        }

        if (esFranjaMaximaInsolacion(hora)) {
            if (humedad < 10.0) {
                return AccionRiego.RIEGO_CRITICO;
            }
            return AccionRiego.POSPONER_RIEGO;
        }

        if (humedad < 40.0 && lluvia) {
            return AccionRiego.NO_REGAR;
        }

        if (temperatura > 25.0 && !lluvia) {
            if (humedad < 20.0) {
                return AccionRiego.RIEGO_INTENSO;
            }
            if (humedad <= 40.0) {
                return AccionRiego.RIEGO_LIGERO;
            }
        }

        return AccionRiego.SIN_ACCION;
    }

    /** Franja de 12:00 a 16:00, ambos extremos incluidos. */
    private boolean esFranjaMaximaInsolacion(LocalTime hora) {
        return !hora.isBefore(INICIO_MAXIMA_INSOLACION) && !hora.isAfter(FIN_MAXIMA_INSOLACION);
    }
}
