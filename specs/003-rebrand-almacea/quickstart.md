# Quickstart — validar el rebrand Almacea

Guía de validación. Qué verifica cada test: [contracts/marca.md](./contracts/marca.md).

## Prerrequisitos

- Rama `feat/rebrand-almacea` con la implementación.
- Hooks activos: `git config core.hooksPath .githooks`.
- Un dispositivo físico con **vc 5 (1.1.0) instalada desde Play** (o desde el AAB/APK de
  vc 5) y una sesión iniciada con una empresa de prueba.

## 1. Tests unitarios (automático, también en `pre-push`)

```bash
./gradlew testDebugUnitTest --tests "cl.storeflow.warehouse.constitucion.*"
```

Esperado: `MarcaAlmaceaTest`, `IdentidadCongeladaTest` y `AntiSteeringApkTest` (con su caso
negativo actualizado) en verde. Además, la suite completa `testDebugUnitTest` en verde.

## 2. Comprobación rápida con grep (SC-001)

```bash
grep -ri "storeflow" app/src/main/res/values*/strings.xml   # → sin resultados
```

## 3. Recorrido visual en el dispositivo (FR-001, FR-002, FR-005, FR-007)

Instalar vc 6 encima de vc 5 (ver paso 4) y comprobar que dice "Almacea" y no "StoreFlow" en:

1. El nombre bajo el ícono en el launcher y en la vista de apps recientes.
2. Login (wordmark), Registro ("Crea tu cuenta en Almacea").
3. El onboarding ("¡Bienvenido a Almacea!"). Para volver a verlo, borrar los datos de una
   instalación de **prueba**, no la del paso 4.
4. Configuración: textos de ayuda, "Guía rápida de Almacea" y el texto al compartir el panel.
   La URL `storeflow-dashboard-…` sigue igual a propósito (S-1).
5. Compartir desde Productos ("Inventario completo — Almacea") y desde Alertas.
6. Reportar un error: encabezado y pie del mensaje.
7. Las ayudas de Dashboard (usuarios), Movimientos (FEFO) y Productos.

## 4. Upgrade real sin pérdida de datos (FR-008, SC-005, puerta 4 de la constitución)

> **Firma:** la app instalada desde Play está firmada con la clave de Google (Play App
> Signing). Ni un APK debug ni uno firmado con la upload key se pueden instalar encima.
> Hay dos caminos válidos:
> - **A (local):** instalar la build debug de vc 5 (`git checkout 7d6d898 && ./gradlew
>   installDebug`), cargar datos, volver a la rama y correr `./gradlew installDebug`.
>   Misma clave debug, upgrade real.
> - **B (Play):** subir vc 6 a Prueba interna y actualizar desde Play sobre la vc 5 de
>   Producción. Es el camino del usuario real.

1. Con vc 5 instalada, anotar el número de productos, movimientos y bodegas, y el tema
   elegido.
2. Instalar vc 6 **encima**, sin desinstalar (camino A o B).
3. Abrir la app: la sesión sigue iniciada, los conteos son iguales y el tema se mantiene.
4. Hacer un movimiento y confirmar que sincroniza (no hay workers duplicados: un solo
   `storeflow_sync` en `adb shell dumpsys jobscheduler | grep storeflow`).

## 5. Revisiones manuales (SC-008, SC-009 residual, R-6)

- [ ] Abrir "Guía rápida" en la app: el PDF no dice "StoreFlow". Si lo dice, el dueño
      entrega un PDF nuevo (no hay fuente en el repo).
- [ ] Play Console → ficha principal: nombre "Almacea".
- [ ] Play Console → gráfico destacado reemplazado (el actual dice "StoreFlow").
- [ ] Play Console → capturas sin "StoreFlow" visible.
- [ ] Después de la aprobación de Google, la ficha pública muestra "Almacea".

## Resultado esperado

Pasos 1-4 en verde, confirmados por el dueño en el dispositivo. Los ítems del paso 5
quedan marcados o registrados como pendientes en `.harness/ESTADO.md`.
