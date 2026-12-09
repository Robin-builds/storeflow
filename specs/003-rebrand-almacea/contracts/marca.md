# Contrato de marca — superficie visible vs identificadores congelados

Esta feature no expone APIs nuevas. El "contrato" es la regla de qué textos pueden decir
"StoreFlow" y qué identificadores **no** pueden cambiar. Lo verifican dos tests unitarios
en `app/src/test/java/cl/storeflow/warehouse/constitucion/` que corren en `pre-push`.

## C-1 — Superficie visible (test `MarcaAlmaceaTest`)

| Regla | Fuente que se escanea | Falla si… | Cubre |
|---|---|---|---|
| Sin la marca vieja | Literales `"…"` de `app/src/main/java/**/ui/**/*.kt` (sin líneas de comentario, igual que `AntiSteeringApkTest.literales`) + `<string>` de `app/src/main/res/values*/strings.xml` | algún literal coincide con `(?i)store\s*flow`, o es exactamente `store` o `flow` (sin distinguir mayúsculas: mitades de un wordmark bicolor), y no está en la lista de excepciones | FR-002, FR-006 (preventivo), FR-007, SC-001, SC-003 |
| Nombre en el launcher | `strings.xml` → `app_name` | distinto de `Almacea` | FR-001, SC-002 |
| El label usa `app_name` | `AndroidManifest.xml` | `<application>` o la activity launcher no tienen `android:label="@string/app_name"` | FR-001, SC-002 |
| Wordmark | `ui/auth/LoginScreen.kt` | no contiene el literal `"Almacea"` | FR-005, SC-009 |

**Excepciones permitidas** (cada una con su motivo en el test):

| Literal | Motivo |
|---|---|
| `https://storeflow-dashboard-bice.vercel.app` | Dominio del dashboard web, fuera de alcance (S-1). Se quita cuando el dashboard migre. |
| `StoreFlowColoresExtendidos no proporcionados…` (`ui/theme/Theme.kt`) | Error de programación; nunca se muestra al usuario. |

Agregar una excepción requiere un motivo escrito en el test. Una excepción sin motivo es
un incumplimiento de este contrato.

## C-2 — Identificadores congelados (test `IdentidadCongeladaTest`)

| Identificador | Valor fijado | Si cambia… | Cubre |
|---|---|---|---|
| `BuildConfig.APPLICATION_ID` (debug) | `cl.storeflow.app` | Play lo trata como otra app | FR-004, SC-004 |
| `AppDatabase.NOMBRE_DB` | `storeflow.db` | Room abre una base vacía y se pierden los datos locales | FR-008, SC-005 |
| Archivo DataStore (`di/AppModule.kt`) | `storeflow_datastore` | se pierden las preferencias | FR-008, SC-005 |
| `SyncWorker.WORK_NAME` / `PullWorker.WORK_NAME` | `storeflow_sync` / `storeflow_pull` | trabajos duplicados de WorkManager | FR-008 |
| `versionCode` en `app/build.gradle.kts` | `> 5` (último en Producción) | Play rechaza el AAB | FR-009, SC-006 |

La constante "último versionCode en Producción" se actualiza en el mismo commit en que se
publica una versión nueva (el mismo paso que hoy actualiza `.harness/ESTADO.md`).

## C-3 — Fuera del repo (verificación manual)

| Superficie | Esperado | Cubre |
|---|---|---|
| Nombre de la ficha en Play Console | "Almacea" | FR-003, SC-008 |
| Gráfico destacado (feature graphic) | Sin "StoreFlow" | FR-003 (riesgo legal), SC-008 |
| Capturas de pantalla de la ficha | Sin "StoreFlow" visible | FR-003, SC-008 |
| `res/raw/guia_storeflow.pdf` (contenido) | Sin "StoreFlow" | FR-002 |
