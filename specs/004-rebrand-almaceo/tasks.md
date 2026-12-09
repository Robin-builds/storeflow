---

description: "Task list — Almaceo como app nueva en Play (rebrand de StoreFlow)"
---

# Tasks: Almaceo como app nueva en Play (rebrand de StoreFlow)

**Input**: Design documents from `specs/004-rebrand-almaceo/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/marca.md, quickstart.md

**Tests**: la spec los pide (SC-001…SC-008). Su forma sigue el plan ("Desvíos respecto de la
spec"): tests unitarios en `app/src/test/java/cl/storeflow/warehouse/constitucion/` que
escanean fuentes y corren en `pre-push`, más `jarsigner`/`bundletool` y validación en dispositivo.

**Organization**: por historia de usuario (US1–US5 de la spec). Las tareas marcadas
**(MANUAL — dueño)** se hacen fuera del repo (Firebase, keystore, Play Console). Quien
implementa no las ejecuta: las pide y espera la confirmación.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: puede ir en paralelo (archivo distinto, sin dependencias pendientes)
- **[Story]**: historia de usuario a la que pertenece

## Path Conventions

- Código: `app/src/main/java/cl/storeflow/warehouse/` (abreviado `…/warehouse/`)
- Tests: `app/src/test/java/cl/storeflow/warehouse/constitucion/` (abreviado `…/constitucion/`)
- **Nunca** renombrar el paquete `cl.storeflow.warehouse`, las clases `StoreFlow*`, `Theme.StoreFlow`, `storeflow.db`, `storeflow_datastore`, los `WORK_NAME` ni `R.raw.guia_storeflow` (research R-2, spec S-7).
- En los literales se cambia **solo la marca**: el resto del texto queda igual (incluido el voseo "ingresás" y el `v1.0` escrito a mano, que solo se reportan).

---

## Phase 1: Setup

**Purpose**: rama y línea base. El módulo `app` ya existe.

- [X] T001 Crear la rama `feat/rebrand-almaceo` desde el HEAD actual, que ya contiene el rebrand 003 (commit `a161df0`), y verificar que `git config core.hooksPath` devuelva `.githooks` (si no, ejecutar `git config core.hooksPath .githooks`)
- [X] T002 Correr `./gradlew testDebugUnitTest` sin cambios y registrar que está en verde (línea base)

---

## Phase 2: Foundational

**Purpose**: nada bloqueante y compartido. US1 no depende de nada externo. US2 depende de
Firebase, pero esa tarea va dentro de US2 porque solo bloquea el cambio de `applicationId`.

**Checkpoint**: se puede empezar US1 de inmediato.

---

## Phase 3: User Story 1 — La app dice "Almaceo" en todo texto visible (Priority: P1) 🎯 MVP

**Goal**: launcher (también el del sandbox), wordmarks y textos dicen "Almaceo". Ningún texto
visible dice StoreFlow, StockFlow ni Almacea (salvo la excepción de la URL del dashboard, FR-003).

**Independent Test**: `./gradlew testDebugUnitTest --tests "cl.storeflow.warehouse.constitucion.MarcaAlmaceoTest"` en verde.

### Tests for User Story 1 (escribir primero; deben FALLAR antes de T005)

- [X] T003 [US1] Renombrar con `git mv` `…/constitucion/MarcaAlmaceaTest.kt` → `…/constitucion/MarcaAlmaceoTest.kt` (clase `MarcaAlmaceoTest`) y ajustarlo al contrato C-1 de `contracts/marca.md`:
  1. KDoc: "Rebrand → Almaceo (specs/004-rebrand-almaceo, contrato C-1)".
  2. `marcaVieja` = `Regex("""store\s*flow|stock\s*flow|almacea""", RegexOption.IGNORE_CASE)`.
  3. `esMitadDeMarca`: literal recortado igual (sin distinguir mayúsculas) a `store`, `flow` o `cea`. Actualizar el comentario: mitades de wordmark bicolor viejas.
  4. Mantener las dos `excepciones` existentes con sus motivos. Cambiar el motivo de la URL a "Dashboard web fuera de alcance (spec 004, FR-003); quitar cuando migre el dominio".
  5. Test `nombre de la app es Almaceo`: `app_name == "Almaceo"`.
  6. Test `wordmark del login es Almaceo`: `"Almaceo" in literales(LoginScreen.kt)`.
  7. **Nuevo** test `wordmarks del Dashboard son Almaceo`: en `literales(ui/dashboard/DashboardScreen.kt)` están `"ALMACEO"`, `"ALMA"` y `"CEO"`.
  8. El test del manifest (`android:label="@string/app_name"`) queda igual.
  9. `stringsXml()` recorre `app/src/*/res/values*` (todos los source sets, no solo `main`). **Nuevo** test `nombre del sandbox es Almaceo Sandbox`: `app_name` de `app/src/sandbox/res/values/strings.xml` == `"Almaceo Sandbox"`.
  Correrlo y confirmar que **falla** (hoy los textos dicen "Almacea" y el sandbox "StoreFlow Sandbox").
- [X] T004 [P] [US1] En `…/constitucion/AntiSteeringApkTest.kt:60`, cambiar el caso negativo `"Para recuperar tu plan, contacta a Almacea."` por `"Para recuperar tu plan, contacta a Almaceo."` (dato de prueba; el criterio no cambia)

### Implementation for User Story 1

- [X] T005 [P] [US1] `app/src/main/res/values/strings.xml`: `app_name` → `Almaceo` (FR-002)
- [X] T006 [P] [US1] `app/src/sandbox/res/values/strings.xml`: `app_name` "StoreFlow Sandbox" → "Almaceo Sandbox" (FR-002, FR-003)
- [X] T007 [P] [US1] `…/warehouse/ui/auth/LoginScreen.kt:46`: wordmark `"Almacea"` → `"Almaceo"` (FR-004)
- [X] T008 [P] [US1] `…/warehouse/ui/dashboard/DashboardScreen.kt`: línea 155 `"ALMACEA"` → `"ALMACEO"`; líneas 166-167 `append("ALMA")` (cian) se mantiene y `append("CEA")` (naranja) → `append("CEO")`. Los colores y el estilo no cambian (S-5). Línea 385: "empresa en Almacea" → "empresa en Almaceo" (FR-004, FR-003)
- [X] T009 [P] [US1] `…/warehouse/ui/auth/RegistroScreen.kt:56` ("Crea tu cuenta en Almaceo"), `…/warehouse/ui/ayuda/OnboardingDialog.kt:37` ("¡Bienvenido a Almaceo!") y `…/warehouse/ui/ayuda/GuiaPdf.kt:13` (archivo `"Almaceo_Guia_Rapida.pdf"`) (FR-003)
- [X] T010 [P] [US1] `…/warehouse/ui/configuracion/ConfiguracionScreen.kt` líneas 146, 163, 178 y 225: "Almacea" → "Almaceo". **No** tocar `DASHBOARD_URL` (línea 51, excepción de FR-003) (FR-003)
- [X] T011 [P] [US1] `…/warehouse/ui/movimientos/MovimientosScreen.kt` (líneas 419, 423) y `…/warehouse/ui/productos/ProductosListScreen.kt` (líneas 683, 733, 809): "Almacea" → "Almaceo" (FR-003)
- [X] T012 [P] [US1] `…/warehouse/ui/alertas/AlertasScreen.kt:142`, `…/warehouse/ui/reportar/ReportarErrorScreen.kt` (líneas 261, 268) y `…/warehouse/ui/plan/AvisoPlanBanner.kt:23`: "Almacea" → "Almaceo" (FR-003)
- [X] T013 [US1] Correr `./gradlew testDebugUnitTest --tests "cl.storeflow.warehouse.constitucion.*"` → verde. Además, `git grep -n -i "almacea" -- app/src` debe devolver 0 resultados fuera de `app/src/test` (SC-002, SC-003)

**Checkpoint**: la marca visible está completa. Se puede commitear (`feat(brand): rename user-facing Almacea to Almaceo`).

---

## Phase 4: User Story 2 — Package limpio `cl.almaceo.app` (Priority: P1)

**Goal**: el build tiene el identificador `cl.almaceo.app` (sandbox: `cl.almaceo.app.sandbox`) y
la versión 1 / "1.0.0".

**Independent Test**: `IdentidadCongeladaTest` en verde, más `adb shell pm list packages` → `package:cl.almaceo.app`.

- [ ] T014 [US2] **(MANUAL — dueño)** En la consola de Firebase, proyecto `storeflow-8bf78`, agregar las apps Android `cl.almaceo.app` y `cl.almaceo.app.sandbox`, y descargar sus dos `google-services.json` (research R-3). **Bloquea T017**: sin esto, el build falla
- [ ] T015 [US2] Reemplazar `app/google-services.json` y `app/src/sandbox/google-services.json` por los descargados en T014. Verificar que `"package_name"` sea `cl.almaceo.app` y `cl.almaceo.app.sandbox`, respectivamente
- [ ] T016 [US2] Test primero, en `…/constitucion/IdentidadCongeladaTest.kt` (contrato C-2):
  - KDoc: "Identidad de la app Almaceo (specs/004-rebrand-almaceo, contrato C-2)". Los nombres de almacenamiento se fijan para que las actualizaciones futuras no pierdan datos.
  - `applicationId no cambia`: esperar `"cl.almaceo.app"`.
  - `ULTIMO_VERSION_CODE_PRODUCCION = 0`, con el comentario "Almaceo aún sin versiones en Producción; actualizar al publicar".
  - Los tests de `storeflow.db`, `storeflow_datastore` y `WORK_NAME` **no cambian**.
  Confirmar que `applicationId no cambia` **falla** antes de T017.
- [ ] T017 [US2] `app/build.gradle.kts`: `applicationId = "cl.almaceo.app"`, `versionCode = 1`, `versionName = "1.0.0"` (FR-001, FR-008). **No** tocar `namespace`, el sufijo `.sandbox` ni los `buildConfigField`
- [ ] T018 [US2] Correr `./gradlew testDebugUnitTest` (verde) y `./gradlew assembleDebug assembleSandbox` (compila con los `google-services.json` nuevos). Instalar con `./gradlew installDebug installSandbox` y verificar con `adb shell pm list packages` que aparecen `package:cl.almaceo.app` y `package:cl.almaceo.app.sandbox` (SC-001, SC-005)

**Checkpoint**: commit `feat(release): publish as new app cl.almaceo.app (versionCode 1)`.

---

## Phase 5: Validación en dispositivo (Puerta 3)

**Purpose**: confirmación del dueño antes de generar el AAB y tocar Play. Cubre US1 y US2.
**Bloquea la Phase 6 en adelante.**

- [ ] T019 Validación en dispositivo según el quickstart, paso 2, con el build `cl.almaceo.app`. Verificar a la vista el nombre bajo el ícono, el wordmark del login, los wordmarks del Dashboard (`ALMACEO`, `ALMA` cian + `CEO` naranja), el onboarding, Configuración → Guía rápida y el texto compartido de inventario y alertas. Iniciar sesión y confirmar que sincroniza los datos de la empresa (FR-010). Verificar también que el sandbox aparece como "Almaceo Sandbox" (`cl.almaceo.app.sandbox`) y apunta a Supabase Sandbox. **Esperar la confirmación del dueño**
- [ ] T020 **(MANUAL — dueño)** En el dispositivo, abrir Configuración → Guía rápida y revisar si el contenido de `app/src/main/res/raw/guia_storeflow.pdf` dice "StoreFlow" o "Almacea". Si lo dice, el dueño entrega un PDF corregido y se reemplaza el archivo **con el mismo nombre de recurso** (`guia_storeflow` es un identificador interno, research R-2) (FR-003)

**Checkpoint**: el dueño confirmó el build en el dispositivo.

---

## Phase 6: User Story 4 — AAB firmado que Play acepta (Priority: P2)

**Goal**: un AAB de release firmado con la upload key nueva y válido estructuralmente.

**Independent Test**: los comandos del quickstart, paso 3, salen OK.

- [ ] T021 [US4] **(MANUAL — dueño)** Crear la upload key nueva: `keytool -genkeypair -v -keystore "<carpeta segura>\almaceo-upload.jks" -alias almaceo-upload -keyalg RSA -keysize 2048 -validity 10000`. Guardarla **fuera del repo**, con respaldo, y anotar las credenciales en `keystore-info.md` de la carpeta "importante" (research R-6)
- [ ] T022 [US4] Actualizar `keystore.properties` (raíz, **gitignorado, no commitear**): `storeFile`, `storePassword`, `keyAlias=almaceo-upload`, `keyPassword` del keystore de T021. `app/build.gradle.kts` no cambia
- [ ] T023 [US4] `./gradlew bundleRelease`. Luego `jarsigner -verify -verbose -certs app/release/app-release.aab` ("jar verified.") y `java -jar bundletool.jar validate --bundle=app/release/app-release.aab`. Comparar la SHA-256 del certificado con `keytool -list -v -keystore <almaceo-upload.jks>`: debe coincidir y **no** ser la de `storeflow-key`. Copiar el AAB como `app/release/almaceo-1.0.0-vc1-release.aab` (SC-004, parte automatizable)

**Checkpoint**: AAB listo para Play.

---

## Phase 7: User Story 1 (Play) — Ficha "Almaceo" publicada (Priority: P1)

**Goal**: el usuario encuentra e instala "Almaceo" desde Play con el id `cl.almaceo.app` (FR-007).

**Independent Test**: `play.google.com/store/apps/details?id=cl.almaceo.app` muestra "Almaceo" (SC-006).

**Depende de**: US2 (T018), Phase 5 (T019–T020) y US4 (T023).

- [ ] T024 [P] [US1] **(MANUAL — dueño)** Hacer el gráfico destacado nuevo de 1024×500 con "Almaceo" y guardarlo en `play-store/almaceo_feature_graphic_1024x500.png`. Sin "StoreFlow" ni "Almacea" (research R-8)
- [ ] T025 [P] [US1] Tomar capturas nuevas desde el build `cl.almaceo.app` (login, Dashboard, productos, movimientos) y guardarlas en `play-store/capturas de pantalla/almaceo/`. No deben mostrar la marca vieja
- [ ] T026 [P] [US1] **(MANUAL — dueño)** Revisar que la URL de la política de privacidad y su texto no digan "StoreFlow". Si lo dicen, actualizarla antes de T027 (R-8)
- [ ] T027 [US1] **(MANUAL — dueño)** Play Console → Crear app "Almaceo", idioma español (Latinoamérica), **gratuita**, con Play App Signing. Completar: ficha (descripción sin la marca vieja, ícono `play-store/ic_launcher_512.png`, gráfico de T024, capturas de T025), política de privacidad, seguridad de los datos, IARC, público objetivo, ID de publicidad = No y estado de operador = Sí (R-8)
- [ ] T028 [US1] **(MANUAL — dueño)** Subir el AAB de T023 a **Prueba interna**, confirmar que Play lo acepta (SC-004, parte manual) y que el id mostrado es `cl.almaceo.app`. Instalar desde Play en un dispositivo de prueba (aceptar antes la invitación de tester)
- [ ] T029 [US1] **(MANUAL — dueño)** Revisar Panel → "Acceso a producción". Si se exige prueba cerrada: crearla, asignar la lista de testers de StoreFlow ("2da Lista") y conseguir **≥12 testers que acepten la invitación nueva durante 14 días seguidos**. El enlace para unirse es `https://play.google.com/apps/testing/cl.almaceo.app`, abierto en Chrome (R-7)
- [ ] T030 [US1] **(MANUAL — dueño)** Con acceso concedido: lanzamiento a Producción, 100%, solo Chile. Verificar la ficha pública: título "Almaceo", URL con `id=cl.almaceo.app` (SC-006)

**Checkpoint**: Almaceo está en Producción. Recién ahora se puede ejecutar US3.

---

## Phase 8: User Story 3 — Retiro de la ficha StoreFlow (Priority: P2)

**Goal**: StoreFlow deja de estar publicada y no coexisten dos apps (FR-009).

**Independent Test**: Play Console muestra `cl.storeflow.app` como "No publicada" (SC-007).

**Depende de**: T030. **Nunca antes.**

- [ ] T031 [US3] **(MANUAL — dueño)** Play Console → StoreFlow → Configuración → "Disponibilidad de la app" → **No publicada**. Verificar el estado (SC-007). Conservar `mi_keystore.jks` (alias `storeflow-key`) y no subir más versiones a `cl.storeflow.app` (R-9)

---

## Phase 9: User Story 5 — Rename de código completo (Priority: P3)

**Goal**: confirmar que no queda marca vieja fuera de los identificadores internos permitidos.

**Independent Test**: el barrido de T032 solo devuelve elementos de la lista permitida.

- [ ] T032 [US5] Correr `git grep -n -i -E "storeflow|stockflow|almacea" -- app/src/main app/src/sandbox` y comparar el resultado con la lista permitida: paquete `cl.storeflow.warehouse` (imports y `package`), `namespace`, `StoreFlowApp`, `Theme.StoreFlow`, `StoreFlowTheme`, `StoreFlowColoresExtendidos`, `storeflow.db`, `storeflow_datastore`, `storeflow_sync`/`storeflow_pull`, `guia_storeflow`, el tag de Crashlytics y `DASHBOARD_URL`. Cualquier otro resultado es un texto visible pendiente: corregirlo y volver a correr T013

---

## Phase 10: Polish & Cross-Cutting Concerns

- [ ] T033 Actualizar `.harness/ESTADO.md` con un punto nuevo: rebrand Almaceo, `cl.almaceo.app`, 1 / 1.0.0, upload key nueva (sin credenciales), estado de Firebase y de Play, y los hallazgos reportados (correos de Supabase A-5, URL del dashboard, voseo y `v1.0` escrito a mano)
- [ ] T034 Tras T030: en `…/constitucion/IdentidadCongeladaTest.kt`, cambiar `ULTIMO_VERSION_CODE_PRODUCCION = 1` en el **mismo commit** en que `.harness/ESTADO.md` registra el release en Producción (contrato C-2)

---

## Dependencies & Execution Order

```text
T001 → T002 → US1 código (T003 → T004..T012 → T013)
                │
T014 (Firebase, manual) → T015 → T016 → T017 → T018   (US2; puede ir en paralelo con US1)
                                              │
                         T019 → T020          (Puerta 3, necesita T013 y T018)
                                              │
                         T021 → T022 → T023   (US4)
                                              │
                         T024..T026 [P] → T027 → T028 → T029 → T030   (US1-Play)
                                                                 │
                                                         T031 (US3) · T034
T032 (US5) después de T013 y T018 · T033 al cierre de cada etapa
```

- **US1 (código)** no depende de nada: es el MVP del repo.
- **US2** depende solo de T014 (Firebase). Toca archivos distintos de US1, así que pueden ir en paralelo.
- **Phase 5 (Puerta 3)** necesita US1 y US2, y bloquea todo lo que sigue.
- **US4** depende de US2 y de la Phase 5 (el AAB debe llevar el id nuevo y estar validado).
- **US1 (Play)** depende de US4.
- **US3** depende de T030 (Almaceo en Producción). Es un orden obligatorio.

## Parallel Example: User Story 1

```text
# Tras T003 (test en rojo), todos estos tocan archivos distintos:
T004 AntiSteeringApkTest.kt
T005 strings.xml (main)
T006 strings.xml (sandbox)
T007 LoginScreen.kt
T008 DashboardScreen.kt
T009 RegistroScreen.kt + OnboardingDialog.kt + GuiaPdf.kt
T010 ConfiguracionScreen.kt
T011 MovimientosScreen.kt + ProductosListScreen.kt
T012 AlertasScreen.kt + ReportarErrorScreen.kt + AvisoPlanBanner.kt
```

Mientras tanto, el dueño puede hacer T014 (Firebase) y T021 (keystore) en paralelo.

## Implementation Strategy

1. **MVP del repo**: Phases 1, 3 (US1), 4 (US2) y 5 → app `cl.almaceo.app` que dice "Almaceo", tests en verde y validada en dispositivo.
2. **Release**: Phase 6 (US4) → AAB firmado y verificado.
3. **Publicación**: Phase 7 → ficha y prueba interna de inmediato; prueba cerrada ≥14 días (el cuello de botella del calendario); Producción.
4. **Cierre**: Phase 8 (US3) despublica StoreFlow, más T034 y T033.

Commits semánticos en inglés (hook `commit-msg`), uno por checkpoint. Sin push ni merge
salvo pedido explícito.
