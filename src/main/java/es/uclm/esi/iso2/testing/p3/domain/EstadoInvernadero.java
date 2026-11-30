package es.uclm.esi.iso2.testing.p3.domain;

import java.time.LocalTime;

public class EstadoInvernadero {
    private final double humedadSuelo;
    private final double temperaturaAmbiente;
    private final boolean previsionLluvia;
    private final LocalTime horaActual;

    public EstadoInvernadero(double humedadSuelo, double temperaturaAmbiente, boolean previsionLluvia, LocalTime horaActual) {
        if (humedadSuelo < 0.0 || humedadSuelo > 100.0) {
            throw new IllegalArgumentException("La humedad del suelo debe estar entre 0% y 100%.");
        }
        if (temperaturaAmbiente < -50.0 || temperaturaAmbiente > 70.0) {
            throw new IllegalArgumentException("La temperatura ambiente está fuera de los límites operativos.");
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