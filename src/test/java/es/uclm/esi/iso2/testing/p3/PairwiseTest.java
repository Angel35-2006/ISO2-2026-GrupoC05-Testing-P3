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
 * Casos de prueba Pairwise (apartado 7 y Anexo A del diseño): PW-001 a PW-171.
 */
class PairwiseTest {

    private static final String MSG_HUMEDAD = "La humedad del suelo debe estar entre 0% y 100%.";
    private static final String MSG_TEMPERATURA = "La temperatura ambiente debe estar entre -50 ºC y 70 ºC.";
    private static final String MSG_HORA = "La hora actual no puede ser nula.";

    private final ServicioRiego servicio = new ServicioRiego();

    private static Arguments valid(String id, double h, double t, boolean lluvia, LocalTime hora, AccionRiego expected) {
        return Arguments.of(id, h, t, lluvia, hora, expected);
    }

    private static Arguments invalid(String id, double h, double t, boolean lluvia, LocalTime hora, String msg) {
        return Arguments.of(id, h, t, lluvia, hora, msg);
    }

    static Stream<Arguments> casosValidos() {
        return Stream.of(
                // H03 (0)
                valid("PW-001", 0.0, -50.0, true, LocalTime.of(0, 0), AccionRiego.NO_REGAR),
                valid("PW-002", 0.0, -10.0, false, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-003", 0.0, 4.9, true, LocalTime.of(11, 59), AccionRiego.NO_REGAR),
                valid("PW-004", 0.0, 5.0, false, LocalTime.of(12, 0), AccionRiego.RIEGO_CRITICO),
                valid("PW-005", 0.0, 15.0, true, LocalTime.of(14, 0), AccionRiego.RIEGO_CRITICO),
                valid("PW-006", 0.0, 25.0, false, LocalTime.of(16, 0), AccionRiego.RIEGO_CRITICO),
                valid("PW-007", 0.0, 25.1, true, LocalTime.of(16, 0, 1), AccionRiego.NO_REGAR),
                valid("PW-008", 0.0, 35.0, false, LocalTime.of(16, 1), AccionRiego.RIEGO_INTENSO),
                valid("PW-009", 0.0, 70.0, true, LocalTime.of(20, 0), AccionRiego.NO_REGAR),
                valid("PW-010", 0.0, -50.0, true, LocalTime.of(23, 59), AccionRiego.NO_REGAR),
                // H04 (5)
                valid("PW-011", 5.0, -10.0, false, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-012", 5.0, 4.9, true, LocalTime.of(8, 0), AccionRiego.NO_REGAR),
                valid("PW-013", 5.0, 5.0, false, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-014", 5.0, 15.0, true, LocalTime.of(12, 0), AccionRiego.RIEGO_CRITICO),
                valid("PW-015", 5.0, 25.0, false, LocalTime.of(14, 0), AccionRiego.RIEGO_CRITICO),
                valid("PW-016", 5.0, 25.1, true, LocalTime.of(16, 0), AccionRiego.RIEGO_CRITICO),
                valid("PW-017", 5.0, 35.0, false, LocalTime.of(16, 0, 1), AccionRiego.RIEGO_INTENSO),
                valid("PW-018", 5.0, 70.0, true, LocalTime.of(16, 1), AccionRiego.NO_REGAR),
                valid("PW-019", 5.0, -50.0, false, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                valid("PW-020", 5.0, -10.0, false, LocalTime.of(23, 59), AccionRiego.SIN_ACCION),
                // H05 (9.9)
                valid("PW-021", 9.9, 4.9, true, LocalTime.of(0, 0), AccionRiego.NO_REGAR),
                valid("PW-022", 9.9, 5.0, false, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-023", 9.9, 15.0, true, LocalTime.of(11, 59), AccionRiego.NO_REGAR),
                valid("PW-024", 9.9, 25.0, false, LocalTime.of(12, 0), AccionRiego.RIEGO_CRITICO),
                valid("PW-025", 9.9, 25.1, true, LocalTime.of(14, 0), AccionRiego.RIEGO_CRITICO),
                valid("PW-026", 9.9, 35.0, false, LocalTime.of(16, 0), AccionRiego.RIEGO_CRITICO),
                valid("PW-027", 9.9, 70.0, true, LocalTime.of(16, 0, 1), AccionRiego.NO_REGAR),
                valid("PW-028", 9.9, -50.0, false, LocalTime.of(16, 1), AccionRiego.SIN_ACCION),
                valid("PW-029", 9.9, -10.0, true, LocalTime.of(20, 0), AccionRiego.NO_REGAR),
                valid("PW-030", 9.9, 4.9, true, LocalTime.of(23, 59), AccionRiego.NO_REGAR),
                // H06 (10)
                valid("PW-031", 10.0, 5.0, false, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-032", 10.0, 15.0, true, LocalTime.of(8, 0), AccionRiego.NO_REGAR),
                valid("PW-033", 10.0, 25.0, false, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-034", 10.0, 25.1, true, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-035", 10.0, 35.0, false, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-036", 10.0, 70.0, true, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-037", 10.0, -50.0, false, LocalTime.of(16, 0, 1), AccionRiego.SIN_ACCION),
                valid("PW-038", 10.0, -10.0, true, LocalTime.of(16, 1), AccionRiego.NO_REGAR),
                valid("PW-039", 10.0, 4.9, false, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                valid("PW-040", 10.0, 5.0, false, LocalTime.of(23, 59), AccionRiego.SIN_ACCION),
                // H07 (15)
                valid("PW-041", 15.0, 15.0, true, LocalTime.of(0, 0), AccionRiego.NO_REGAR),
                valid("PW-042", 15.0, 25.0, false, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-043", 15.0, 25.1, true, LocalTime.of(11, 59), AccionRiego.NO_REGAR),
                valid("PW-044", 15.0, 35.0, false, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-045", 15.0, 70.0, true, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-046", 15.0, -50.0, false, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-047", 15.0, -10.0, true, LocalTime.of(16, 0, 1), AccionRiego.NO_REGAR),
                valid("PW-048", 15.0, 4.9, false, LocalTime.of(16, 1), AccionRiego.SIN_ACCION),
                valid("PW-049", 15.0, 5.0, true, LocalTime.of(20, 0), AccionRiego.NO_REGAR),
                valid("PW-050", 15.0, 15.0, true, LocalTime.of(23, 59), AccionRiego.NO_REGAR),
                // H08 (19.9)
                valid("PW-051", 19.9, 25.0, false, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-052", 19.9, 25.1, true, LocalTime.of(8, 0), AccionRiego.NO_REGAR),
                valid("PW-053", 19.9, 35.0, false, LocalTime.of(11, 59), AccionRiego.RIEGO_INTENSO),
                valid("PW-054", 19.9, 70.0, true, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-055", 19.9, -50.0, false, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-056", 19.9, -10.0, true, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-057", 19.9, 4.9, false, LocalTime.of(16, 0, 1), AccionRiego.SIN_ACCION),
                valid("PW-058", 19.9, 5.0, true, LocalTime.of(16, 1), AccionRiego.NO_REGAR),
                valid("PW-059", 19.9, 15.0, false, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                valid("PW-060", 19.9, 25.0, false, LocalTime.of(23, 59), AccionRiego.SIN_ACCION),
                // H09 (20)
                valid("PW-061", 20.0, 25.1, true, LocalTime.of(0, 0), AccionRiego.NO_REGAR),
                valid("PW-062", 20.0, 35.0, false, LocalTime.of(8, 0), AccionRiego.RIEGO_LIGERO),
                valid("PW-063", 20.0, 70.0, true, LocalTime.of(11, 59), AccionRiego.NO_REGAR),
                valid("PW-064", 20.0, -50.0, false, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-065", 20.0, -10.0, true, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-066", 20.0, 4.9, false, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-067", 20.0, 5.0, true, LocalTime.of(16, 0, 1), AccionRiego.NO_REGAR),
                valid("PW-068", 20.0, 15.0, false, LocalTime.of(16, 1), AccionRiego.SIN_ACCION),
                valid("PW-069", 20.0, 25.0, true, LocalTime.of(20, 0), AccionRiego.NO_REGAR),
                valid("PW-070", 20.0, 25.1, true, LocalTime.of(23, 59), AccionRiego.NO_REGAR),
                // H10 (30)
                valid("PW-071", 30.0, 35.0, false, LocalTime.of(0, 0), AccionRiego.RIEGO_LIGERO),
                valid("PW-072", 30.0, 70.0, true, LocalTime.of(8, 0), AccionRiego.NO_REGAR),
                valid("PW-073", 30.0, -50.0, false, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-074", 30.0, -10.0, true, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-075", 30.0, 4.9, false, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-076", 30.0, 5.0, true, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-077", 30.0, 15.0, false, LocalTime.of(16, 0, 1), AccionRiego.SIN_ACCION),
                valid("PW-078", 30.0, 25.0, true, LocalTime.of(16, 1), AccionRiego.NO_REGAR),
                valid("PW-079", 30.0, 25.1, false, LocalTime.of(20, 0), AccionRiego.RIEGO_LIGERO),
                valid("PW-080", 30.0, 35.0, false, LocalTime.of(23, 59), AccionRiego.RIEGO_LIGERO),
                // H11 (39.9)
                valid("PW-081", 39.9, 70.0, true, LocalTime.of(0, 0), AccionRiego.NO_REGAR),
                valid("PW-082", 39.9, -50.0, false, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-083", 39.9, -10.0, true, LocalTime.of(11, 59), AccionRiego.NO_REGAR),
                valid("PW-084", 39.9, 4.9, false, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-085", 39.9, 5.0, true, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-086", 39.9, 15.0, false, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-087", 39.9, 25.0, true, LocalTime.of(16, 0, 1), AccionRiego.NO_REGAR),
                valid("PW-088", 39.9, 25.1, false, LocalTime.of(16, 1), AccionRiego.RIEGO_LIGERO),
                valid("PW-089", 39.9, 35.0, true, LocalTime.of(20, 0), AccionRiego.NO_REGAR),
                valid("PW-090", 39.9, 70.0, true, LocalTime.of(23, 59), AccionRiego.NO_REGAR),
                // H12 (40)
                valid("PW-091", 40.0, -50.0, false, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-092", 40.0, -10.0, true, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-093", 40.0, 4.9, false, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-094", 40.0, 5.0, true, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-095", 40.0, 15.0, false, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-096", 40.0, 25.0, true, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-097", 40.0, 25.1, false, LocalTime.of(16, 0, 1), AccionRiego.RIEGO_LIGERO),
                valid("PW-098", 40.0, 35.0, true, LocalTime.of(16, 1), AccionRiego.SIN_ACCION),
                valid("PW-099", 40.0, 70.0, false, LocalTime.of(20, 0), AccionRiego.RIEGO_LIGERO),
                valid("PW-100", 40.0, -50.0, false, LocalTime.of(23, 59), AccionRiego.SIN_ACCION),
                // H13 (40.1)
                valid("PW-101", 40.1, -10.0, true, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-102", 40.1, 4.9, false, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-103", 40.1, 5.0, true, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-104", 40.1, 15.0, false, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-105", 40.1, 25.0, true, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-106", 40.1, 25.1, false, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-107", 40.1, 35.0, true, LocalTime.of(16, 0, 1), AccionRiego.SIN_ACCION),
                valid("PW-108", 40.1, 70.0, false, LocalTime.of(16, 1), AccionRiego.SIN_ACCION),
                valid("PW-109", 40.1, -50.0, true, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                valid("PW-110", 40.1, -10.0, true, LocalTime.of(23, 59), AccionRiego.SIN_ACCION),
                // H14 (50)
                valid("PW-111", 50.0, 4.9, false, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-112", 50.0, 5.0, true, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-113", 50.0, 15.0, false, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-114", 50.0, 25.0, true, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-115", 50.0, 25.1, false, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-116", 50.0, 35.0, true, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-117", 50.0, 70.0, false, LocalTime.of(16, 0, 1), AccionRiego.SIN_ACCION),
                valid("PW-118", 50.0, -50.0, true, LocalTime.of(16, 1), AccionRiego.SIN_ACCION),
                valid("PW-119", 50.0, -10.0, false, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                valid("PW-120", 50.0, 4.9, false, LocalTime.of(23, 59), AccionRiego.SIN_ACCION),
                // H15 (60)
                valid("PW-121", 60.0, 5.0, true, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-122", 60.0, 15.0, false, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-123", 60.0, 25.0, true, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-124", 60.0, 25.1, false, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-125", 60.0, 35.0, true, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-126", 60.0, 70.0, false, LocalTime.of(16, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-127", 60.0, -50.0, true, LocalTime.of(16, 0, 1), AccionRiego.SIN_ACCION),
                valid("PW-128", 60.0, -10.0, false, LocalTime.of(16, 1), AccionRiego.SIN_ACCION),
                valid("PW-129", 60.0, 4.9, true, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                valid("PW-130", 60.0, 5.0, true, LocalTime.of(23, 59), AccionRiego.SIN_ACCION),
                // H16 (60.1)
                valid("PW-131", 60.1, 15.0, false, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-132", 60.1, 25.0, true, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-133", 60.1, 25.1, false, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-134", 60.1, 35.0, true, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-135", 60.1, 70.0, false, LocalTime.of(14, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-136", 60.1, -50.0, true, LocalTime.of(16, 0), AccionRiego.DRENAJE_EMERGENCIA),
                valid("PW-137", 60.1, -10.0, false, LocalTime.of(16, 0, 1), AccionRiego.DRENAJE_EMERGENCIA),
                valid("PW-138", 60.1, 4.9, true, LocalTime.of(16, 1), AccionRiego.DRENAJE_EMERGENCIA),
                valid("PW-139", 60.1, 5.0, false, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                valid("PW-140", 60.1, 15.0, false, LocalTime.of(23, 59), AccionRiego.SIN_ACCION),
                // H17 (80)
                valid("PW-141", 80.0, 25.0, true, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-142", 80.0, 25.1, false, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-143", 80.0, 35.0, true, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-144", 80.0, 70.0, false, LocalTime.of(12, 0), AccionRiego.POSPONER_RIEGO),
                valid("PW-145", 80.0, -50.0, true, LocalTime.of(14, 0), AccionRiego.DRENAJE_EMERGENCIA),
                valid("PW-146", 80.0, -10.0, false, LocalTime.of(16, 0), AccionRiego.DRENAJE_EMERGENCIA),
                valid("PW-147", 80.0, 4.9, true, LocalTime.of(16, 0, 1), AccionRiego.DRENAJE_EMERGENCIA),
                valid("PW-148", 80.0, 5.0, false, LocalTime.of(16, 1), AccionRiego.SIN_ACCION),
                valid("PW-149", 80.0, 15.0, true, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                valid("PW-150", 80.0, 25.0, true, LocalTime.of(23, 59), AccionRiego.SIN_ACCION),
                // H18 (100)
                valid("PW-151", 100.0, 25.1, false, LocalTime.of(0, 0), AccionRiego.SIN_ACCION),
                valid("PW-152", 100.0, 35.0, true, LocalTime.of(8, 0), AccionRiego.SIN_ACCION),
                valid("PW-153", 100.0, 70.0, false, LocalTime.of(11, 59), AccionRiego.SIN_ACCION),
                valid("PW-154", 100.0, -50.0, true, LocalTime.of(12, 0), AccionRiego.DRENAJE_EMERGENCIA),
                valid("PW-155", 100.0, -10.0, false, LocalTime.of(14, 0), AccionRiego.DRENAJE_EMERGENCIA),
                valid("PW-156", 100.0, 4.9, true, LocalTime.of(16, 0), AccionRiego.DRENAJE_EMERGENCIA),
                valid("PW-157", 100.0, 5.0, false, LocalTime.of(16, 0, 1), AccionRiego.SIN_ACCION),
                valid("PW-158", 100.0, 15.0, true, LocalTime.of(16, 1), AccionRiego.SIN_ACCION),
                valid("PW-159", 100.0, 25.0, false, LocalTime.of(20, 0), AccionRiego.SIN_ACCION),
                valid("PW-160", 100.0, 25.1, false, LocalTime.of(23, 59), AccionRiego.SIN_ACCION)
        );
    }

    static Stream<Arguments> casosInvalidos() {
        return Stream.of(
                invalid("PW-161", -5.0, 15.0, false, LocalTime.of(8, 0), MSG_HUMEDAD),
                invalid("PW-162", -0.1, 15.0, false, LocalTime.of(8, 0), MSG_HUMEDAD),
                invalid("PW-163", 100.1, 15.0, false, LocalTime.of(8, 0), MSG_HUMEDAD),
                invalid("PW-164", 150.0, 15.0, false, LocalTime.of(8, 0), MSG_HUMEDAD),
                invalid("PW-165", Double.NaN, 15.0, false, LocalTime.of(8, 0), MSG_HUMEDAD),
                invalid("PW-166", 50.0, -60.0, false, LocalTime.of(8, 0), MSG_TEMPERATURA),
                invalid("PW-167", 50.0, -50.1, false, LocalTime.of(8, 0), MSG_TEMPERATURA),
                invalid("PW-168", 50.0, 70.1, false, LocalTime.of(8, 0), MSG_TEMPERATURA),
                invalid("PW-169", 50.0, 80.0, false, LocalTime.of(8, 0), MSG_TEMPERATURA),
                invalid("PW-170", 50.0, Double.NaN, false, LocalTime.of(8, 0), MSG_TEMPERATURA),
                invalid("PW-171", 50.0, 15.0, false, null, MSG_HORA)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosValidos")
    void pairwiseValidosDevuelvenAccionEsperada(String id, double humedad, double temperatura, boolean lluvia,
            LocalTime hora, AccionRiego accionEsperada) {
        EstadoInvernadero estado = new EstadoInvernadero(humedad, temperatura, lluvia, hora);
        assertEquals(accionEsperada, servicio.determinarAccionRiego(estado));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosInvalidos")
    void pairwiseInvalidosLanzanExcepcion(String id, double humedad, double temperatura, boolean lluvia,
            LocalTime hora, String mensajeEsperado) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new EstadoInvernadero(humedad, temperatura, lluvia, hora));
        assertEquals(mensajeEsperado, ex.getMessage());
    }
}
