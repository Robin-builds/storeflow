# Implementation Plan: Rebrand StoreFlow → Almacea (app Android)

**Branch**: `feat/rebrand-almacea` | **Date**: 2026-11-30 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `specs/003-rebrand-almacea/spec.md`

## Summary

Reemplazar "StoreFlow" por "Almacea" en **todo texto visible** de la app Android:
`app_name`, el wordmark del login y unos 20 literales en 10 pantallas. Los identificadores
internos (`applicationId`, paquete Kotlin, `storeflow.db`, DataStore, `WORK_NAME`) **no se
tocan**, así que la continuidad de datos se cumple sin migrar nada. Dos tests unitarios
nuevos, del mismo tipo que `AntiSteeringApkTest`, fijan la regla: uno escanea los literales
de UI y otro fija los identificadores congelados. Ambos corren en `pre-push`. Versión
`5/1.1.0 → 6/1.2.0`. La ficha de Play y los binarios (PDF de la guía, gráfico destacado)
quedan como verificación manual.

**Clasificación** (`.harness/CLAUDE.md`, liviana vs compleja): **liviana**. No hay migración
Room, ni entidades, ni sync, ni RLS. Sigue un patrón que ya existe en el repo
(`AntiSteeringApkTest`).

## Technical Context

**Language/Version**: Kotlin (JVM target 11), Jetpack Compose

**Primary Dependencies**: sin dependencias nuevas

**Storage**: Room (`storeflow.db`) y DataStore (`storeflow_datastore`). **Sin cambios** (R-1, R-8)

**Testing**: JUnit 4, tests unitarios en `app/src/test/.../constitucion/` (escaneo de fuentes); validación en dispositivo físico

**Target Platform**: Android minSdk 27 / targetSdk 36

**Project Type**: mobile-app (módulo único `app`)

**Performance Goals**: N/A

**Constraints**: `applicationId` congelado en `cl.storeflow.app`. Upgrade sobre vc 5 sin perder datos. Sin CI (el enforcement va en `pre-push`)

**Scale/Scope**: unos 13 archivos de `ui/` + `strings.xml` + `build.gradle.kts` + 1 test existente + 2 tests nuevos

Todos los "NEEDS CLARIFICATION" quedaron resueltos en [research.md](./research.md).

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Regla de la constitución | ¿La toca? | Resultado |
|---|---|---|
| I Stock derivado | No | ✅ N/A |
| II Historial inmutable | No | ✅ N/A |
| III Aislamiento entre empresas | No (sin RLS ni queries remotas) | ✅ N/A |
| IV Montos CLP enteros | No | ✅ N/A |
| V Identidad global (UUID) | No | ✅ N/A |
| Ambientes Sandbox → Producción | No toca `supabase/` | ✅ N/A |
| Puerta 1: tests unitarios en `pre-push` | Sí: dos tests nuevos y uno actualizado | ✅ Se cumple |
| Puerta 3: validación en dispositivo | Sí | ✅ Quickstart, pasos 3-4 |
| Puerta 4: upgrade real (no reinstalación limpia) | Sin cambio de esquema, pero se aplica igual para FR-008 | ✅ Quickstart, paso 4 |
| Convención: textos en español neutro, sin voseo | Sí: textos nuevos | ⚠️ Los literales que se tocan se reescriben solo en la marca. **Hallazgo:** `ProductosListScreen.kt:733` contiene "ingresás" (voseo). Se reporta y no se corrige: no está en el alcance. |
| Commits semánticos en inglés | Sí | ✅ Hook `commit-msg` |
| Cada feature en su rama | Sí | ✅ `feat/rebrand-almacea` |
| Alcance: solo lo solicitado | Sí | ✅ Los hallazgos (versión escrita a mano en el reporte, voseo, PDF, feature graphic) se **reportan**, no se corrigen |

**Post-diseño (Phase 1)**: sin violaciones. La sección Complexity Tracking queda vacía.

## Desvíos respecto de la spec (a validar por el dueño)

| Spec | Plan | Motivo |
|---|---|---|
| SC-002: test instrumentado `getApplicationLabel` | Test unitario sobre `strings.xml` + manifest, y verificación visual en el dispositivo | Corre en `pre-push` sin emulador (R-5) |
| SC-003: test de UI Compose sobre splash, onboarding y Acerca de | Escaneo de literales de todo `ui/**` | Splash y "Acerca de" no existen. El escaneo cubre las 10 pantallas (R-4) |
| SC-005: test automatizado de instalación sobre la versión anterior | Test que fija los identificadores de almacenamiento + upgrade real en dispositivo | No hay CI ni harness de APKs (R-8) |
| SC-006: check de CI | Test unitario sobre `build.gradle.kts` en `pre-push` | No hay CI, por decisión de la constitución (R-8) |
| SC-007 / FR-006: canal de notificaciones | No aplica hoy: la app no tiene notificaciones. El escaneo de literales las cubre en forma preventiva | R-3. **La spec debería ajustar FR-006** |
| FR-003: solo el nombre de la ficha | Se agrega el gráfico destacado y las capturas a la verificación manual | El gráfico destacado actual dice "StoreFlow" (R-6) |

## Pendientes informados (no bloquean)

- **PDF de la guía** (`res/raw/guia_storeflow.pdf`): no hay fuente en el repo. Si dice
  "StoreFlow", el dueño debe entregar el reemplazo (R-6).
- **Gráfico destacado de Play**: hay que hacer uno nuevo fuera del repo (R-6).
- **S-5 / A-3**: correos de Supabase Auth y Edge Functions sin revisar (R-9).
- **URL del dashboard** `storeflow-dashboard-bice.vercel.app`: el usuario la ve, queda como
  excepción por S-1 (R-7).
- Los documentos internos (`.harness/`, la constitución, la spec 002) siguen diciendo
  "StoreFlow". No es superficie de usuario y no está pedido.

## Project Structure

### Documentation (this feature)

```text
specs/003-rebrand-almacea/
├── spec.md
├── plan.md              # este archivo
├── research.md          # Phase 0
├── data-model.md        # Phase 1 (sin cambios de modelo)
├── quickstart.md        # Phase 1 (validación)
├── contracts/
│   └── marca.md         # Phase 1 (superficie visible + identificadores congelados)
└── tasks.md             # Phase 2 (/speckit-tasks; no lo crea este comando)
```

### Source Code (repository root)

```text
app/
├── build.gradle.kts                                   # versionCode 6, versionName 1.2.0
└── src/
    ├── main/
    │   ├── res/values/strings.xml                     # app_name = Almacea
    │   └── java/cl/storeflow/warehouse/ui/
    │       ├── auth/LoginScreen.kt                    # wordmark
    │       ├── auth/RegistroScreen.kt
    │       ├── ayuda/OnboardingDialog.kt
    │       ├── ayuda/GuiaPdf.kt                       # nombre de archivo visible
    │       ├── configuracion/ConfiguracionScreen.kt   # + comentario de excepción DASHBOARD_URL
    │       ├── dashboard/DashboardScreen.kt
    │       ├── movimientos/MovimientosScreen.kt
    │       ├── productos/ProductosListScreen.kt
    │       ├── alertas/AlertasScreen.kt
    │       ├── reportar/ReportarErrorScreen.kt
    │       └── plan/AvisoPlanBanner.kt
    └── test/java/cl/storeflow/warehouse/constitucion/
        ├── AntiSteeringApkTest.kt                     # caso negativo → "Almacea"
        ├── MarcaAlmaceaTest.kt                        # NUEVO (contracts C-1)
        └── IdentidadCongeladaTest.kt                  # NUEVO (contracts C-2)
```

**Structure Decision**: módulo único `app`, sin cambios de estructura. Los tests nuevos van
junto a los otros tests "constitucionales" que escanean fuentes y corren en `pre-push`.

## Complexity Tracking

Sin violaciones; no aplica.
