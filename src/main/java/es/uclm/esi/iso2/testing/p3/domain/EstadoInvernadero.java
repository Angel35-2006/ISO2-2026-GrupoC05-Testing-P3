package es.uclm.esi.iso2.testing.p3.domain;

import java.time.LocalTime;

/**
 * Lecturas del invernadero en un instante dado. Es inmutable y valida sus datos en el
 * constructor, de modo que nunca puede existir un estado inválido.
 */
public class EstadoInvernadero {

    public static final double HUMEDAD_MINIMA = 0.0;
    public static final double HUMEDAD_MAXIMA = 100.0;
    public static final double TEMPERATURA_MINIMA = -50.0;
    public static final double TEMPERATURA_MAXIMA = 70.0;

    private final double humedadSuelo;
    private final double temperaturaAmbiente;
    private final boolean previsionLluvia;
    private final LocalTime horaActual;

    /**
     * @param humedadSuelo        humedad del suelo en %, dentro de [0, 100]
     * @param temperaturaAmbiente temperatura en ºC, dentro de [-50, 70]
     * @param previsionLluvia     true si hay previsión de lluvia en las próximas 24 horas
     * @param horaActual          hora del día, no nula
     * @throws IllegalArgumentException si algún dato es nulo, NaN o está fuera de rango
     */
    public EstadoInvernadero(double humedadSuelo, double temperaturaAmbiente, boolean previsionLluvia, LocalTime horaActual) {
        if (Double.isNaN(humedadSuelo) || humedadSuelo < HUMEDAD_MINIMA || humedadSuelo > HUMEDAD_MAXIMA) {
            throw new IllegalArgumentException("La humedad del suelo debe estar entre 0% y 100%.");
        }
        if (Double.isNaN(temperaturaAmbiente) || temperaturaAmbiente < TEMPERATURA_MINIMA || temperaturaAmbiente > TEMPERATURA_MAXIMA) {
            throw new IllegalArgumentException("La temperatura ambiente debe estar entre -50 ºC y 70 ºC.");
        }
        if (horaActual == null) {
            throw new IllegalArgumentException("La hora actual no puede ser nula.");
        }
        this.humedadSuelo = humedadSuelo;
        this.temperaturaAmbiente = temperaturaAmbiente;
        this.previsionLluvia = previsionLluvia;
        this.horaActual = horaActual;
    }

    public double getHumedadSuelo() {
        return humedadSuelo;
    }

    public double getTemperaturaAmbiente() {
        return temperaturaAmbiente;
    }

    public boolean isPrevisionLluvia() {
        return previsionLluvia;
    }

    public LocalTime getHoraActual() {
        return horaActual;
    }
}
