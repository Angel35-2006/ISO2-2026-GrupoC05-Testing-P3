package es.uclm.esi.iso2.testing.p3.domain;

/**
 * Recomendaciones que puede emitir el sistema de riego del invernadero.
 */
public enum AccionRiego {
    RIEGO_INTENSO("Riego Intenso"),
    RIEGO_LIGERO("Riego Ligero"),
    NO_REGAR("No Regar"),
    DRENAJE_EMERGENCIA("Drenaje de Emergencia"),
    POSPONER_RIEGO("Posponer Riego"),
    RIEGO_CRITICO("Riego Crítico"),
    /** Ninguna regla del enunciado es aplicable: no se realiza ninguna acción. */
    SIN_ACCION("Sin acción");

    private final String descripcion;

    AccionRiego(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
