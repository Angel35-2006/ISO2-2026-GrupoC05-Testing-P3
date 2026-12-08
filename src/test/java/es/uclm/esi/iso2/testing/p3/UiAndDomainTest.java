package es.uclm.esi.iso2.testing.p3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import es.uclm.esi.iso2.testing.p3.domain.AccionRiego;
import es.uclm.esi.iso2.testing.p3.service.ServicioRiego;
import es.uclm.esi.iso2.testing.p3.ui.AplicacionRiego;
import es.uclm.esi.iso2.testing.p3.ui.Consola;

/**
 * Pruebas complementarias para AccionRiego, Consola y AplicacionRiego con flujos simulados.
 */
class UiAndDomainTest {

    private Consola crearConsola(String entradaTexto, ByteArrayOutputStream salidaBytes) {
        ByteArrayInputStream entrada = new ByteArrayInputStream(entradaTexto.getBytes(StandardCharsets.UTF_8));
        PrintStream salida = new PrintStream(salidaBytes, true, StandardCharsets.UTF_8);
        return new Consola(entrada, salida);
    }

    @Test
    void accionRiegoTieneDescripcionesNoVacias() {
        for (AccionRiego accion : AccionRiego.values()) {
            assertFalse(accion.getDescripcion().isBlank());
        }
        assertEquals("Riego Intenso", AccionRiego.RIEGO_INTENSO.getDescripcion());
        assertEquals("Sin acción", AccionRiego.SIN_ACCION.getDescripcion());
    }

    @Test
    void consolaRechazaFlujosNulos() {
        ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
        PrintStream out = new PrintStream(new ByteArrayOutputStream());
        assertThrows(IllegalArgumentException.class, () -> new Consola(null, out));
        assertThrows(IllegalArgumentException.class, () -> new Consola(in, null));
    }

    @Test
    void consolaLeeDecimalConComaOPuntoYReintentaSiEsInvalido() {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Consola consola = crearConsola("abc\n35,5\n12.5\n", salida);

        assertEquals(35.5, consola.leerDecimal("Humedad"));
        assertEquals(12.5, consola.leerDecimal("Temperatura"));
        assertTrue(salida.toString(StandardCharsets.UTF_8).contains("Valor no válido"));
    }

    @Test
    void consolaLeeSiNoVariantesYReintentaSiEsInvalido() {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Consola consola = crearConsola("tal vez\nsí\nNO\n", salida);

        assertTrue(consola.leerSiNo("¿Llueve?"));
        assertFalse(consola.leerSiNo("¿Llueve?"));
        assertTrue(salida.toString(StandardCharsets.UTF_8).contains("responda 's' o 'n'"));
    }

    @Test
    void consolaLeeHoraYReintentaSiEsInvalida() {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Consola consola = crearConsola("25:99\n09:30\n", salida);

        assertEquals(LocalTime.of(9, 30), consola.leerHora("Hora"));
        assertTrue(salida.toString(StandardCharsets.UTF_8).contains("use el formato HH:mm"));
    }

    @Test
    void consolaLanzaIllegalStateSiNoHayMasDatos() {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Consola consola = crearConsola("", salida);

        assertThrows(IllegalStateException.class, () -> consola.leerDecimal("Humedad"));
    }

    @Test
    void aplicacionRiegoRechazaDependenciasNulas() {
        Consola consola = crearConsola("", new ByteArrayOutputStream());
        ServicioRiego servicio = new ServicioRiego();

        assertThrows(IllegalArgumentException.class, () -> new AplicacionRiego(null, servicio));
        assertThrows(IllegalArgumentException.class, () -> new AplicacionRiego(consola, null));
    }

    @Test
    void aplicacionRiegoEjecutaFlujoCompletoYReintentaDatosFueraDeRango() {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        String entrada = String.join("\n",
                "150", "20", "n", "08:00",
                "15", "30", "n", "08:00") + "\n";
        Consola consola = crearConsola(entrada, salida);
        AplicacionRiego app = new AplicacionRiego(consola, new ServicioRiego());

        AccionRiego resultado = app.ejecutar();

        assertEquals(AccionRiego.RIEGO_INTENSO, resultado);
        String textoSalida = salida.toString(StandardCharsets.UTF_8);
        assertTrue(textoSalida.contains("Datos no válidos:"));
        assertTrue(textoSalida.contains("Recomendación: Riego Intenso"));
    }
}
