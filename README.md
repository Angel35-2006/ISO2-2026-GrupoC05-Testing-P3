# ISO2-2026-GrupoC05-Testing-P3
# ISO2-2026-GrupoC05-Testing-P3

* **Problema:** Problema 3 - Sistema de domótica agrícola (Control de riego en invernaderos).
* **Paso 1 (Implementación del programa):** Pareja 3 - [Angel y Diego]
* **Paso 2 (Diseño de casos de prueba):** Pareja 1 - [Oscar y Carla]
* **Paso 3 (Implementación de pruebas JUnit):** Pareja 2 - [Pablo Menchen y Pablo Santillana]

## Decisiones de diseño y suposiciones

1. **Validación en el constructor (`EstadoInvernadero`):**
   - Humedad del suelo permitida: `[0.0, 100.0]`. Valores fuera de rango lanzan `IllegalArgumentException`.
   - Temperatura ambiente operativa: `[-50.0, 70.0]`. Valores fuera de rango lanzan `IllegalArgumentException`.
   - La hora (`LocalTime`) y el objeto `EstadoInvernadero` no pueden ser `null` (lanzan `IllegalArgumentException`).

2. **Jerarquía de prioridades en `ServicioRiego.determinarAccionRiego`:**
   1. **Drenaje de emergencia:** Si `humedad > 60%` y `temperatura < 5 ºC` $\rightarrow$ `DRENAJE_EMERGENCIA`.
   2. **Franja de máxima insolación (`12:00` a `16:00` inclusive):**
      - Si `humedad < 10%` $\rightarrow$ `RIEGO_CRITICO`.
      - En cualquier otro caso dentro de la franja $\rightarrow$ `POSPONER_RIEGO`.
   3. **Previsión de lluvia inminente:** Si `humedad < 40%` y `previsionLluvia == true` $\rightarrow$ `NO_REGAR`.
   4. **Riego estándar (`temperatura > 25 ºC` y `previsionLluvia == false`):**
      - Si `humedad < 20%` $\rightarrow$ `RIEGO_INTENSO`.
      - Si `20% <= humedad <= 40%` $\rightarrow$ `RIEGO_LIGERO`.
   5. **Comportamiento por defecto:** Si no se cumple ninguna regla anterior (ej. humedad entre 40% y 60%, o temperatura $\le 25\,^\circ\text{C}$ sin lluvia) $\rightarrow$ `NO_REGAR`.