package es.uclm.esi.iso2.testing.p3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import es.uclm.esi.iso2.testing.p3.domain.AccionRiego;
import es.uclm.esi.iso2.testing.p3.domain.EstadoInvernadero;
import es.uclm.esi.iso2.testing.p3.service.ServicioRiego;

/**
 * Casos de prueba Each Use (apartado 6 del diseño): EU-01 a EU-21.
 */
class EachUseTest {

    private static final String MSG_HUMEDAD = "La humedad del suelo debe estar entre 0% y 100%.";
    private static final String MSG_TEMPERATURA = "La temperatura ambiente debe estar entre -50 ºC y 70 ºC.";
    private static final String MSG_HORA = "La hora actual no puede ser nula.";

    private final ServicioRiego servicio = new ServicioRiego();

    static Stream<Arguments> casosInvalidos() {
        return Stream.of(
                Arguments.of("EU-01", -5.0, -50.0, true, LocalTime.of(0, 0), MSG_HUMEDAD),
                Arguments.of("EU-02", -0.1, 15.0, false, LocalTime.of(8, 0), MSG_HUMEDAD),
                Arguments.of("EU-03", 100.1, 35.0, true, LocalTime.of(11, 59), MSG_HUMEDAD),
                Arguments.of("EU-04", 150.0, 25.0, false, LocalTime.of(14, 0), MSG_HUMEDAD),
                Arguments.of("EU-05", Double.NaN, 5.0, true, LocalTime.of(20, 0), MSG_HUMEDAD),
                Arguments.of("EU-06", 0.0, -60.0, false, LocalTime.of(12, 0), MSG_TEMPERATURA),
                Arguments.of("EU-07", 9.9, -50.1, true, LocalTime.of(16, 0), MSG_TEMPERATURA),
                Arguments.of("EU-08", 39.9, 70.1, false, LocalTime.of(16, 1), MSG_TEMPERATURA),
                Arguments.of("EU-09", 40.1, 80.0, true, LocalTime.of(23, 59), MSG_TEMPERATURA),
                Arguments.of("EU-10", 60.0, Double.NaN, false, LocalTime.of(8, 0), MSG_TEMPERATURA),
                Arguments.of("EU-11", 100.0, 15.0, true, null, MSG_HORA)
        );
    }

    static Stream<Arguments> casosValidos() {
        return Stream.of(
                Arguments.of("EU-12", 80.0, -10.0, false, LocalTime.of(8, 0), AccionRiego.DRENAJE_EMERGENCIA),
                Arguments.of("EU-13", 60.1, 4.9, true, LocalTime.of(14, 0), AccionRiego.DRENAJE_EMERGENCIA),
                Arguments.of("EU-14", 5.0, 35.0, true, LocalTime.of(12, 0), AccionRiego.RIEGO_CRITICO),
                Arguments.of("EU-15", 10.0, 25.1, false, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                Arguments.of("EU-16", 30.0, 15.0, true, LocalTime.of(11, 59), AccionRiego.NO_REGAR),
                Arguments.of("EU-17", 15.0, 70.0, false, LocalTime.of(16, 1), AccionRiego.RIEGO_INTENSO),
                Arguments.of("EU-18", 19.9, 25.1, false, LocalTime.of(0, 0), AccionRiego.RIEGO_INTENSO),
                Arguments.of("EU-19", 20.0, 35.0, false, LocalTime.of(23, 59), AccionRiego.RIEGO_LIGERO),
                Arguments.of("EU-20", 40.0, 25.0, false, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                Arguments.of("EU-21", 50.0, 5.0, true, LocalTime.of(16, 0, 1), AccionRiego.SIN_ACCION)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosInvalidos")
    void eachUseInvalidosLanzanExcepcion(String id, double humedad, double temperatura, boolean lluvia, LocalTime hora,
            String mensajeEsperado) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new EstadoInvernadero(humedad, temperatura, lluvia, hora));
        assertEquals(mensajeEsperado, ex.getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosValidos")
    void eachUseValidosDevuelvenAccionEsperada(String id, double humedad, double temperatura, boolean lluvia,
            LocalTime hora, AccionRiego accionEsperada) {
        EstadoInvernadero estado = new EstadoInvernadero(humedad, temperatura, lluvia, hora);
        assertEquals(accionEsperada, servicio.determinarAccionRiego(estado));
    }
}
