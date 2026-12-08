package es.uclm.esi.iso2.testing.p3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import es.uclm.esi.iso2.testing.p3.domain.AccionRiego;
import es.uclm.esi.iso2.testing.p3.domain.EstadoInvernadero;
import es.uclm.esi.iso2.testing.p3.service.ServicioRiego;

/**
 * Casos de prueba para cobertura de decisiones (apartado 8 del diseño): DC-01 a DC-12.
 */
class DecisionCoverageTest {

    private final ServicioRiego servicio = new ServicioRiego();

    @Test
    void dc01EstadoNuloLanzaExcepcion() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> servicio.determinarAccionRiego(null));
        assertEquals("El estado del invernadero no puede ser nulo.", ex.getMessage());
    }

    static Stream<Arguments> casosConstructorInvalido() {
        return Stream.of(
                Arguments.of("DC-02", -5.0, 15.0, false, LocalTime.of(8, 0),
                        "La humedad del suelo debe estar entre 0% y 100%."),
                Arguments.of("DC-03", 50.0, 80.0, false, LocalTime.of(8, 0),
                        "La temperatura ambiente debe estar entre -50 ºC y 70 ºC."),
                Arguments.of("DC-04", 50.0, 15.0, false, null,
                        "La hora actual no puede ser nula.")
        );
    }

    static Stream<Arguments> casosReglasValidas() {
        return Stream.of(
                Arguments.of("DC-05", 80.0, -10.0, false, LocalTime.of(8, 0), AccionRiego.DRENAJE_EMERGENCIA),
                Arguments.of("DC-06", 5.0, 15.0, false, LocalTime.of(14, 0), AccionRiego.RIEGO_CRITICO),
                Arguments.of("DC-07", 50.0, 15.0, false, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                Arguments.of("DC-08", 30.0, 15.0, true, LocalTime.of(8, 0), AccionRiego.NO_REGAR),
                Arguments.of("DC-09", 15.0, 35.0, false, LocalTime.of(8, 0), AccionRiego.RIEGO_INTENSO),
                Arguments.of("DC-10", 30.0, 35.0, false, LocalTime.of(8, 0), AccionRiego.RIEGO_LIGERO),
                Arguments.of("DC-11", 50.0, 35.0, false, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                Arguments.of("DC-12", 50.0, 15.0, false, LocalTime.of(8, 0), AccionRiego.SIN_ACCION)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosConstructorInvalido")
    void decisionesValidacionConstructor(String id, double humedad, double temperatura, boolean lluvia, LocalTime hora,
            String mensajeEsperado) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new EstadoInvernadero(humedad, temperatura, lluvia, hora));
        assertEquals(mensajeEsperado, ex.getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosReglasValidas")
    void decisionesReglasServicio(String id, double humedad, double temperatura, boolean lluvia, LocalTime hora,
            AccionRiego accionEsperada) {
        EstadoInvernadero estado = new EstadoInvernadero(humedad, temperatura, lluvia, hora);
        assertEquals(accionEsperada, servicio.determinarAccionRiego(estado));
    }
}
