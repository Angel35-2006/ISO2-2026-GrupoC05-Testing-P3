# ISO2-2026-GrupoC05-Testing-P3

* **Problema:** Problema 3 - Sistema de domótica agrícola (Control de riego en invernaderos).
* **Paso 1 (Implementación del programa):** Pareja 3 - [Angel y Diego]
* **Paso 2 (Diseño de casos de prueba):** Pareja 1 - [Oscar y Carla]
* **Paso 3 (Implementación de pruebas JUnit):** Pareja 2 - [Pablo Menchen y Pablo Santillana]

Enunciado: [T2_ESP_2026-27v1.1.pdf](docs/T2_ESP_2026-27v1.1.pdf) (problema 3, apartado ET.02.04).

El código está en la rama `develop` y las versiones publicadas en `main` (versión actual: `v1.0.1`). Las pruebas del Paso 3 se hicieron en la rama `hotfix/Parte3-Implementacion_del_testing`, como pide el enunciado; los resultados están en la página [Informes de pruebas](https://github.com/Angel35-2006/ISO2-2026-GrupoC05-Testing-P3/wiki/Informes-de-pruebas) de la wiki.

## Estructura

| Paquete | Clase | Responsabilidad |
|---|---|---|
| `domain` | `EstadoInvernadero` | Datos de entrada (humedad, temperatura, lluvia, hora). Inmutable; valida en el constructor. |
| `domain` | `AccionRiego` | Enum con las recomendaciones posibles. |
| `service` | `ServicioRiego` | Lógica de negocio: `determinarAccionRiego(EstadoInvernadero)`. **Método principal a probar.** |
| `ui` | `Consola` | Lectura de teclado y escritura en pantalla (flujos inyectados por constructor). |
| `ui` | `AplicacionRiego` | Pide los datos, llama al servicio y muestra el resultado. |
| — | `Main` | Punto de entrada; solo conecta las piezas. |

El dominio y el servicio no dependen de la interfaz de usuario (las dependencias van `ui → service → domain`).

## Cómo compilar y ejecutar

```
mvn package
java -jar target/ISO2-2026-GrupoC05-Testing-P3-1.0.1.jar
```

Informes (Paso 3): `mvn test` genera el informe de Surefire en `target/surefire-reports` y el de JaCoCo en `target/site/jacoco/index.html`. `mvn verify` además comprueba que la cobertura de líneas sea de al menos el 80 % y falla si no lo es.

## Decisiones de diseño y suposiciones

1. **Validación en el constructor (`EstadoInvernadero`)** — lanza `IllegalArgumentException` si:
   - La humedad del suelo no está en `[0, 100]` % o es `NaN`.
   - La temperatura no está en `[-50, 70]` ºC (rango operativo supuesto) o es `NaN`.
   - La hora (`LocalTime`) es `null`.

   `ServicioRiego.determinarAccionRiego(null)` también lanza `IllegalArgumentException`.

2. **Orden de prioridad de las reglas en `ServicioRiego.determinarAccionRiego`** (se aplica la primera que se cumpla):
   1. **Drenaje de emergencia:** `humedad > 60` y `temperatura < 5` → `DRENAJE_EMERGENCIA`. Va primero porque protege las raíces de la congelación, y el enunciado no la considera un riego, así que la franja de insolación no la pospone.
   2. **Franja de máxima insolación** (de `12:00` a `16:00`, ambas incluidas):
      - `humedad < 10` → `RIEGO_CRITICO` (aunque haya previsión de lluvia: el enunciado lo plantea como excepción sin condiciones).
      - En otro caso → `POSPONER_RIEGO`.
   3. **Previsión de lluvia:** `humedad < 40` y hay lluvia → `NO_REGAR`.
   4. **Riego estándar** (`temperatura > 25` y sin lluvia):
      - `humedad < 20` → `RIEGO_INTENSO`.
      - `20 <= humedad <= 40` → `RIEGO_LIGERO` (el enunciado dice "entre el 20% y el 40%"; se toman ambos extremos incluidos).
   5. **Ninguna regla aplicable** (por ejemplo, humedad entre 40 y 60 %, o temperatura ≤ 25 ºC sin lluvia) → `SIN_ACCION`. Se usa un valor propio en lugar de `NO_REGAR` para distinguir este caso de la regla de lluvia.

3. **Interfaz de consola:** si se introduce un valor con formato incorrecto (texto en vez de número, hora mal escrita…) o datos fuera de rango, se vuelven a pedir. Los decimales admiten coma o punto.
