# Contrato de marca — Almaceo

Reemplaza el contrato de `specs/003-rebrand-almacea/contracts/marca.md`. La feature no expone
APIs. El contrato fija qué puede decir la superficie visible y qué identificadores definen la
app. Lo verifican dos tests unitarios en
`app/src/test/java/cl/storeflow/warehouse/constitucion/` que corren en `pre-push`.

## C-1 — Superficie visible (`MarcaAlmaceoTest`, renombrado desde `MarcaAlmaceaTest`)

| Regla | Fuente que se escanea | Falla si… | Cubre |
|---|---|---|---|
| Sin marcas viejas | Literales de `app/src/main/java/**/ui/**/*.kt` (sin comentarios) + `<string>` de `app/src/*/res/values*/strings*.xml` (todos los source sets: `main` y `sandbox`) | un literal coincide con `(?i)store\s*flow\|stock\s*flow\|almacea`, o es exactamente `store`, `flow` o `cea` (sin distinguir mayúsculas), y no está en las excepciones | FR-003, FR-005 (preventivo), SC-002, SC-003, SC-008 |
| Nombre en el launcher | `strings.xml` → `app_name` | distinto de `Almaceo` | FR-002, SC-002 |
| Nombre del sandbox | `app/src/sandbox/res/values/strings.xml` → `app_name` | distinto de `Almaceo Sandbox` | FR-002, FR-003 |
| El label usa `app_name` | `AndroidManifest.xml` | `<application>` o la activity launcher no tienen `android:label="@string/app_name"` | FR-002, SC-002 |
| Wordmark | `ui/auth/LoginScreen.kt` | no contiene el literal `"Almaceo"` | FR-004, SC-003 |
| Wordmark Dashboard | `ui/dashboard/DashboardScreen.kt` | no contiene `"ALMACEO"`, o no contiene la pareja `"ALMA"` + `"CEO"` | FR-004, SC-003 |

**Excepciones permitidas** (cada una con su motivo en el test):

| Literal | Motivo |
|---|---|
| `https://storeflow-dashboard-bice.vercel.app` | Dashboard web fuera de alcance. Quitar cuando migre el dominio (research R-11) |
| `StoreFlowColoresExtendidos no proporcionados…` (`ui/theme/Theme.kt`) | Error de programación; nunca se muestra al usuario |

## C-2 — Identidad de la app (`IdentidadCongeladaTest`)

| Identificador | Valor fijado | Si cambia… | Cubre |
|---|---|---|---|
| `BuildConfig.APPLICATION_ID` (debug) | `cl.almaceo.app` | Play lo trata como otra app; vuelve "storeflow" a la URL | FR-001, SC-001 |
| `AppDatabase.NOMBRE_DB` | `storeflow.db` | las actualizaciones futuras de Almaceo pierden datos locales | R-2 |
| Archivo DataStore (`di/AppModule.kt`) | `storeflow_datastore` | se pierden las preferencias al actualizar | R-2 |
| `SyncWorker.WORK_NAME` / `PullWorker.WORK_NAME` | `storeflow_sync` / `storeflow_pull` | trabajos duplicados de WorkManager | R-2 |
| `versionCode` en `app/build.gradle.kts` | `> ULTIMO_VERSION_CODE_PRODUCCION` (= `0` hasta el primer release de Almaceo) | Play rechaza el AAB | FR-008, SC-005 |

`ULTIMO_VERSION_CODE_PRODUCCION` se actualiza en el mismo commit en que se publica una
versión en Producción (igual que `.harness/ESTADO.md`).

## C-3 — Fuera del repo (verificación manual)

| Superficie | Esperado | Cubre |
|---|---|---|
| Firebase: apps `cl.almaceo.app` y `cl.almaceo.app.sandbox` registradas | `google-services.json` con esos `package_name` | S-9 (el build depende de esto) |
| Firma del AAB | `jarsigner -verify` OK con la upload key `almaceo-upload`; `bundletool validate` OK | FR-006, SC-004 |
| Ficha nueva en Play | Nombre "Almaceo", id `cl.almaceo.app`, sin "StoreFlow"/"Almacea" en gráfico destacado, capturas ni descripción | FR-007, SC-006 |
| Ficha StoreFlow | "No publicada", **después** de que Almaceo esté en Producción | FR-009, SC-007 |
