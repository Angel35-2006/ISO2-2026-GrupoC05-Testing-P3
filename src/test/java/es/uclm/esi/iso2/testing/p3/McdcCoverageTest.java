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
 * Casos de prueba para cobertura MC/DC (apartado 9 del diseño): secciones 9.1 a 9.7.
 */
class McdcCoverageTest {

    private static final String MSG_HUMEDAD = "La humedad del suelo debe estar entre 0% y 100%.";
    private static final String MSG_TEMPERATURA = "La temperatura ambiente debe estar entre -50 ºC y 70 ºC.";
    private static final String MSG_HORA = "La hora actual no puede ser nula.";
    private static final String MSG_ESTADO = "El estado del invernadero no puede ser nulo.";

    private final ServicioRiego servicio = new ServicioRiego();

    // --- 9.1 V1 (constructor) y 9.2 V2 (constructor) ---

    static Stream<Arguments> casosInvalidosV1yV2() {
        return Stream.of(
                // 9.1 V1: esNaN(h) || h < 0 || h > 100
                Arguments.of("9.1-V1-001 (h > 100)", 150.0, 15.0, false, LocalTime.of(8, 0), MSG_HUMEDAD),
                Arguments.of("9.1-V1-010 (h < 0)", -5.0, 15.0, false, LocalTime.of(8, 0), MSG_HUMEDAD),
                Arguments.of("9.1-V1-100 (esNaN(h))", Double.NaN, 15.0, false, LocalTime.of(8, 0), MSG_HUMEDAD),
                // 9.2 V2: esNaN(t) || t < -50 || t > 70
                Arguments.of("9.2-V2-001 (t > 70)", 50.0, 80.0, false, LocalTime.of(8, 0), MSG_TEMPERATURA),
                Arguments.of("9.2-V2-010 (t < -50)", 50.0, -60.0, false, LocalTime.of(8, 0), MSG_TEMPERATURA),
                Arguments.of("9.2-V2-100 (esNaN(t))", 50.0, Double.NaN, false, LocalTime.of(8, 0), MSG_TEMPERATURA)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosInvalidosV1yV2")
    void mcdcValidacionesConstructor(String id, double humedad, double temperatura, boolean lluvia, LocalTime hora,
            String mensajeEsperado) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new EstadoInvernadero(humedad, temperatura, lluvia, hora));
        assertEquals(mensajeEsperado, ex.getMessage());
    }

    // --- 9.1(000), 9.2(000), 9.3 D1, 9.4 D2, 9.5 D4, 9.6 D5 y 9.7 (D3, D6, D7) ---

    static Stream<Arguments> casosValidosMcdc() {
        return Stream.of(
                // 9.1 V1-000 y 9.2 V2-000
                Arguments.of("9.1/9.2-000 (datos válidos base)", 50.0, 15.0, false, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                // 9.3 D1: h > 60 && t < 5 (filas 01, 10, 11; fila 00 coincide con base)
                Arguments.of("9.3-D1-01 (h<=60, t<5)", 50.0, -10.0, false, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.3-D1-10 (h>60, t>=5)", 80.0, 15.0, false, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.3-D1-11 (h>60, t<5)", 80.0, -10.0, false, LocalTime.of(8, 0),
                        AccionRiego.DRENAJE_EMERGENCIA),
                // 9.4 D2: !(hora < 12:00) && !(hora > 16:00) (filas 01, 10, 11)
                Arguments.of("9.4-D2-01 (hora < 12:00)", 50.0, 15.0, false, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.4-D2-10 (hora > 16:00)", 50.0, 15.0, false, LocalTime.of(20, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.4-D2-11 (12:00 <= hora <= 16:00)", 50.0, 15.0, false, LocalTime.of(14, 0),
                        AccionRiego.POSPONER_RIEGO),
                // 9.5 D4: h < 40 && lluvia (filas 00, 01, 10, 11)
                Arguments.of("9.5-D4-00 (h>=40, !lluvia)", 50.0, 15.0, false, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.5-D4-01 (h>=40, lluvia)", 50.0, 15.0, true, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.5-D4-10 (h<40, !lluvia)", 30.0, 15.0, false, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.5-D4-11 (h<40, lluvia)", 30.0, 15.0, true, LocalTime.of(8, 0),
                        AccionRiego.NO_REGAR),
                // 9.6 D5: t > 25 && !lluvia con h = 40 (filas 00, 01, 10, 11)
                Arguments.of("9.6-D5-00 (t<=25, lluvia)", 40.0, 15.0, true, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.6-D5-01 (t<=25, !lluvia)", 40.0, 15.0, false, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.6-D5-10 (t>25, lluvia)", 40.0, 35.0, true, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION),
                Arguments.of("9.6-D5-11 (t>25, !lluvia)", 40.0, 35.0, false, LocalTime.of(8, 0),
                        AccionRiego.RIEGO_LIGERO),
                // 9.7 Decisiones de una sola condición: D3, D6, D7 (además de V3 y V4 abajo)
                Arguments.of("9.7-D3-V (DC-06: h<10 en franja)", 5.0, 15.0, false, LocalTime.of(14, 0),
                        AccionRiego.RIEGO_CRITICO),
                Arguments.of("9.7-D3-F (DC-07: h>=10 en franja)", 50.0, 15.0, false, LocalTime.of(14, 0),
                        AccionRiego.POSPONER_RIEGO),
                Arguments.of("9.7-D6-V (DC-09: h<20)", 15.0, 35.0, false, LocalTime.of(8, 0),
                        AccionRiego.RIEGO_INTENSO),
                Arguments.of("9.7-D6-F/D7-V (DC-10: 20<=h<=40)", 30.0, 35.0, false, LocalTime.of(8, 0),
                        AccionRiego.RIEGO_LIGERO),
                Arguments.of("9.7-D7-F (DC-11: h>40)", 50.0, 35.0, false, LocalTime.of(8, 0),
                        AccionRiego.SIN_ACCION)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosValidosMcdc")
    void mcdcDecisionesServicio(String id, double humedad, double temperatura, boolean lluvia, LocalTime hora,
            AccionRiego accionEsperada) {
        EstadoInvernadero estado = new EstadoInvernadero(humedad, temperatura, lluvia, hora);
        assertEquals(accionEsperada, servicio.determinarAccionRiego(estado));
    }

    @Test
    void mcdcDecisionV3HoraNula() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new EstadoInvernadero(50.0, 15.0, false, null));
        assertEquals(MSG_HORA, ex.getMessage());
    }

    @Test
    void mcdcDecisionV4EstadoNulo() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> servicio.determinarAccionRiego(null));
        assertEquals(MSG_ESTADO, ex.getMessage());
    }
}
