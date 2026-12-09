# Implementation Plan: Almaceo como app nueva en Play (rebrand de StoreFlow)

**Branch**: `feat/rebrand-almaceo` (por crear) | **Date**: 2026-12-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `specs/004-rebrand-almaceo/spec.md`

## Summary

Dos partes:

1. **Código** (liviana): "Almacea" → "Almaceo" en `app_name`, los tres wordmarks (login,
   contorno y bicolor del Dashboard) y ~20 literales de 11 pantallas. `applicationId` →
   `cl.almaceo.app`, versión → `1 / 1.0.0`. Los tests de la spec 003 se adaptan:
   `MarcaAlmaceaTest` → `MarcaAlmaceoTest` (prohíbe también "Almacea") e
   `IdentidadCongeladaTest` (fija `cl.almaceo.app`, `versionCode ≥ 1`). Los `google-services.json`
   se reemplazan por los de las apps Firebase nuevas.
2. **Operación fuera del repo** (manual, del dueño): registrar las apps en Firebase, crear la
   upload key nueva, crear la ficha "Almaceo" en Play (probablemente con prueba cerrada de
   12 testers × 14 días), lanzar a Producción y recién ahí despublicar StoreFlow.

**Clasificación** (`.harness/CLAUDE.md`): **liviana** en código. No hay migración Room,
entidades, sync ni RLS, y sigue el patrón ya hecho en la spec 003. El riesgo está en el
calendario y en la operación de Play, no en el código.

## Technical Context

**Language/Version**: Kotlin (JVM target 11), Jetpack Compose

**Primary Dependencies**: sin dependencias nuevas. Firebase (solo Crashlytics) requiere un `google-services.json` que coincida con el package (R-3)

**Storage**: Room `storeflow.db` y DataStore `storeflow_datastore`. **Sin cambios** (R-2). App nueva = almacenamiento local vacío; los datos vienen de Supabase al iniciar sesión

**Testing**: JUnit 4, tests de escaneo de fuentes en `app/src/test/.../constitucion/` (hook `pre-push`); validación en dispositivo; `jarsigner` + `bundletool` para el AAB

**Target Platform**: Android minSdk 27 / targetSdk 36

**Project Type**: mobile-app (módulo único `app`)

**Performance Goals**: N/A

**Constraints**: sin CI (el enforcement va en `pre-push`). Play App Signing obligatorio en app nueva. Cuenta Play personal → probable prueba cerrada antes de Producción (R-7). StoreFlow no se despublica antes de que Almaceo esté en Producción

**Scale/Scope**: ~13 archivos de `ui/` + `strings.xml` + `build.gradle.kts` + 2 `google-services.json` + 3 tests (1 renombrado, 2 actualizados)

Todos los "NEEDS CLARIFICATION" quedaron resueltos en [research.md](./research.md): firma (R-6), prueba cerrada (R-7), versión (R-5) y Firebase (R-3).

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Regla de la constitución | ¿La toca? | Resultado |
|---|---|---|
| I Stock derivado | No | ✅ N/A |
| II Historial inmutable | No | ✅ N/A |
| III Aislamiento entre empresas | No (sin RLS ni queries remotas nuevas; mismo Supabase) | ✅ N/A |
| IV Montos CLP enteros | No | ✅ N/A |
| V Identidad global (UUID) | No | ✅ N/A |
| Ambientes Sandbox → Producción | El build sandbox cambia de package (`cl.almaceo.app.sandbox`), pero sigue apuntando a Supabase Sandbox. No toca `supabase/` | ✅ Se mantiene la separación |
| Puerta 1: tests unitarios en `pre-push` | Sí: 1 renombrado y 2 actualizados | ✅ Se cumple |
| Puerta 3: validación en dispositivo | Sí | ✅ Quickstart, paso 2 |
| Puerta 4: upgrade real | No aplica: es una instalación nueva, sin versión previa de `cl.almaceo.app` | ✅ N/A (FR-010) |
| Convención: español neutro, sin voseo | Solo se cambia la marca dentro de los literales | ⚠️ Sigue el voseo "ingresás" (`ProductosListScreen.kt:733`), ya reportado en la 003. No se corrige: fuera de alcance |
| Commits semánticos en inglés | Sí | ✅ Hook `commit-msg` |
| Cada feature en su rama | Sí | ✅ `feat/rebrand-almaceo` |
| Alcance: solo lo solicitado | Sí | ✅ Namespace, `storeflow.db` y demás internos no se tocan (S-7); los hallazgos se reportan |

**Post-diseño (Phase 1)**: sin violaciones. La sección Complexity Tracking queda vacía.

## Desvíos respecto de la spec (a validar por el dueño)

| Spec | Plan | Motivo |
|---|---|---|
| SC-002: `getApplicationLabel` instrumentado | Test unitario sobre `strings.xml` + manifest, y verificación visual | Corre en `pre-push` sin emulador (R-10) |
| SC-003: test de UI Compose sobre splash, onboarding y "Acerca de" | Escaneo de literales de todo `ui/**` + wordmarks | Splash y "Acerca de" no existen; el escaneo cubre todas las pantallas (R-10) |
| SC-004: `apksigner verify` | `jarsigner -verify` + `bundletool validate` | `apksigner` no verifica AAB (R-6) |
| S-2: 20 testers | 12 testers × 14 días | Cifra verificada en Play Console con StoreFlow (R-7) |

## Orden de ejecución (dependencias)

1. **Manual**: apps en Firebase y los `google-services.json` nuevos (bloquea el build).
2. **Código**: marca y `applicationId`, versión y tests. Verde en `pre-push`.
3. **Manual**: upload key nueva → `bundleRelease` → verificar firma.
4. **Play**: app nueva → prueba interna → prueba cerrada (si aplica) → Producción.
5. **Play**: despublicar StoreFlow. Actualizar `ULTIMO_VERSION_CODE_PRODUCCION` y `ESTADO.md`.

## Pendientes informados (no bloquean el código)

- **Gráfico destacado y capturas** nuevos con "Almaceo", hechos fuera del repo (R-8).
- **URL de la política de privacidad**: revisar que no diga StoreFlow (R-8).
- **PDF de la guía** (`res/raw/guia_storeflow.pdf`): cubierto por T020 (revisión manual en
  dispositivo; si dice la marca vieja, el dueño entrega el reemplazo).
- **Correos de Supabase** (A-5 / S-6): fuera de esta spec.
- **Versión escrita a mano** `v1.0` en `ReportarErrorScreen.kt:268`: ya reportada en la 003; queda
  igual (solo cambia la marca).

## Project Structure

### Documentation (this feature)

```text
specs/004-rebrand-almaceo/
├── spec.md
├── plan.md              # este archivo
├── research.md          # Phase 0
├── data-model.md        # Phase 1 (sin cambios de modelo)
├── quickstart.md        # Phase 1 (validación)
├── contracts/
│   └── marca.md         # Phase 1 (C-1 superficie, C-2 identidad, C-3 manual)
├── checklists/
│   └── requirements.md
└── tasks.md             # Phase 2 (/speckit-tasks; no lo crea este comando)
```

### Source Code (repository root)

```text
app/
├── build.gradle.kts                                   # applicationId cl.almaceo.app, versionCode 1, versionName 1.0.0
├── google-services.json                               # REEMPLAZO (cliente cl.almaceo.app)
└── src/
    ├── sandbox/google-services.json                   # REEMPLAZO (cliente cl.almaceo.app.sandbox)
    ├── sandbox/res/values/strings.xml                 # app_name = Almaceo Sandbox
    ├── main/
    │   ├── res/values/strings.xml                     # app_name = Almaceo
    │   └── java/cl/storeflow/warehouse/ui/
    │       ├── auth/LoginScreen.kt                    # wordmark
    │       ├── auth/RegistroScreen.kt
    │       ├── ayuda/OnboardingDialog.kt
    │       ├── ayuda/GuiaPdf.kt
    │       ├── configuracion/ConfiguracionScreen.kt
    │       ├── dashboard/DashboardScreen.kt           # wordmarks ALMACEO y ALMA+CEO, ayuda
    │       ├── movimientos/MovimientosScreen.kt
    │       ├── productos/ProductosListScreen.kt
    │       ├── alertas/AlertasScreen.kt
    │       ├── reportar/ReportarErrorScreen.kt
    │       └── plan/AvisoPlanBanner.kt
    └── test/java/cl/storeflow/warehouse/constitucion/
        ├── AntiSteeringApkTest.kt                     # caso negativo → "Almaceo"
        ├── MarcaAlmaceoTest.kt                        # RENOMBRADO desde MarcaAlmaceaTest (C-1)
        └── IdentidadCongeladaTest.kt                  # cl.almaceo.app, ULTIMO_VERSION_CODE_PRODUCCION = 0 (C-2)
```

**Structure Decision**: módulo único `app`, sin cambios de estructura. El paquete Kotlin
`cl.storeflow.warehouse` se mantiene (S-7).

## Complexity Tracking

Sin violaciones; no aplica.
