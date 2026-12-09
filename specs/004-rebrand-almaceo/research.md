# Research — Almaceo como app nueva en Play

**Fecha**: 2026-12-09 · **Spec**: [spec.md](./spec.md)

Investigación hecha sobre el código real (`grep` de "Almacea"/"StoreFlow"/"storeflow" en `app/`,
`supabase/`, `play-store/`) y sobre el historial de publicación de `.harness/ESTADO.md`.
Punto de partida: la spec 003 ya está implementada en el código (todo texto visible dice
"Almacea", versión 6 / 1.2.0). En Producción de Play sigue la 5 / 1.1.0 de StoreFlow.

---

## R-1 — Qué se renombra (texto visible)

**Decisión**: reemplazar "Almacea" por "Almaceo" en los mismos puntos que tocó la spec 003.
No hay literales "StoreFlow" visibles que queden pendientes.

| Archivo | Superficie |
|---|---|
| `res/values/strings.xml` (`app_name`) | Launcher y tareas recientes (FR-002) |
| `ui/auth/LoginScreen.kt:46` | Wordmark del login (FR-004) |
| `ui/dashboard/DashboardScreen.kt:155` | Contorno del wordmark `"ALMACEA"` → `"ALMACEO"` (FR-004) |
| `ui/dashboard/DashboardScreen.kt:166-167` | Wordmark bicolor `"ALMA"` (cian) + `"CEA"` (naranja) → `"ALMA"` + `"CEO"` (FR-004; misma forma, S-5) |
| `ui/auth/RegistroScreen.kt`, `ui/ayuda/OnboardingDialog.kt`, `ui/ayuda/GuiaPdf.kt`, `ui/configuracion/ConfiguracionScreen.kt` (4), `ui/dashboard/DashboardScreen.kt:385`, `ui/movimientos/MovimientosScreen.kt` (2), `ui/productos/ProductosListScreen.kt` (3), `ui/alertas/AlertasScreen.kt`, `ui/reportar/ReportarErrorScreen.kt` (2), `ui/plan/AvisoPlanBanner.kt` | ~20 literales en textos, ayudas y encabezados de lo que se comparte (FR-003) |
| `test/.../constitucion/AntiSteeringApkTest.kt:60` | Caso negativo de prueba "contacta a Almacea." → "Almaceo." (dato de prueba, el criterio no cambia) |

**Alternativa descartada**: hacer de `app_name` la única fuente de la marca (con
`stringResource`) en todas las pantallas. Ordena el código, pero no lo pide la spec
(constitución: solo lo solicitado).

---

## R-2 — Identificador de la app

**Decisión**: `applicationId = "cl.almaceo.app"`. El build sandbox hereda el sufijo
`.sandbox` y queda como `cl.almaceo.app.sandbox`, sin tocar nada más.

**Se mantiene igual (interno, S-7)**: `namespace`/paquete Kotlin `cl.storeflow.warehouse`,
`storeflow.db`, `storeflow_datastore`, `WORK_NAME` (`storeflow_sync`/`storeflow_pull`),
`StoreFlowApp`, `Theme.StoreFlow`, el tag de Crashlytics. Ninguno es visible al usuario ni
aparece en Play.

**Por qué no renombrar el almacenamiento aunque la app sea nueva**: en una instalación
limpia da lo mismo el nombre del archivo, pero `IdentidadCongeladaTest` los fija para que
las **actualizaciones futuras de Almaceo** no pierdan datos. Cambiarlos ahora no aporta y
rompe ese ancla.

**Sin impacto en Supabase**: no hay OAuth, deep links ni verificación de compras atados al
package (`grep` en `supabase/` y en el manifest = 0; mismo hallazgo de ESTADO punto 8). El
manifest usa `${applicationId}` dinámico.

---

## R-3 — Firebase (dependencia de build, S-9)

**Hallazgo**: el plugin `google-services` exige que `google-services.json` tenga un cliente
con el `package_name` del build. Hoy `app/google-services.json` solo tiene
`cl.storeflow.app` y `app/src/sandbox/google-services.json` solo tiene la sandbox vieja.
**Con el `applicationId` nuevo, el build falla** hasta reemplazarlos.

**Decisión**: registrar `cl.almaceo.app` y `cl.almaceo.app.sandbox` como apps nuevas en el
**mismo proyecto Firebase** (`storeflow-8bf78`) y versionar los dos `google-services.json`
nuevos (no son secretos, ESTADO punto 10). Paso manual del dueño en la consola de Firebase,
previo al cambio de `applicationId`.

**Alternativa descartada**: crear un proyecto Firebase nuevo "almaceo". El id del proyecto no
lo ve el usuario ni Play. Duplicaría la configuración de Crashlytics sin beneficio.

---

## R-4 — Notificaciones (FR-005 / SC-008)

**Hallazgo** (igual que R-3 de la spec 003, verificado de nuevo hoy): la app **no tiene
notificaciones**. No usa `NotificationChannel`, `NotificationCompat` ni Firebase Messaging.
Firebase solo se usa para Crashlytics.

**Decisión**: no hay canal sobre el cual escribir el test instrumentado de SC-008. La cobertura
preventiva la da el escaneo de literales (C-1): una notificación futura con la marca vieja en
un literal hace fallar el test. **Desvío a validar por el dueño** (ver plan).

---

## R-5 — Versión del app nuevo (FR-008)

**Decisión**: `versionCode = 1`, `versionName = "1.0.0"`. Es un listing nuevo en Play, sin
historial de versionCode. `ULTIMO_VERSION_CODE_PRODUCCION` en `IdentidadCongeladaTest` pasa a
`0` (Almaceo no tiene versiones en Producción): el test exige `versionCode ≥ 1` (SC-005).

**Alternativa considerada**: seguir con 7 / 1.3.0 para mantener la numeración. Se descarta
porque FR-008 pide base 1. Ojo: si se sube un AAB a **cualquier** canal de Almaceo (incluida
la prueba interna), ese versionCode queda consumido (gotcha de ESTADO punto 11). Cada
re-subida exige subirlo.

---

## R-6 — Firma (A-2 / S-3 / FR-006)

**Decisión**:
- **Play App Signing** activo (obligatorio para apps nuevas que se publican como AAB). Google
  guarda la llave de firma de la app.
- **Upload key nueva**: un keystore nuevo `almaceo-upload.jks` (alias `almaceo-upload`) creado con
  `keytool`, guardado **fuera del repo** en la carpeta segura del dueño, con respaldo. Las
  credenciales se anotan en el mismo `keystore-info.md` de la carpeta "importante".
- `keystore.properties` (gitignorado) apunta al keystore nuevo. `build.gradle.kts` no cambia:
  ya lee `storeFile`/`keyAlias` de ese archivo.

**Alternativa descartada**: reusar `mi_keystore.jks` (alias `storeflow-key`) como upload key.
Play lo permite, pero la spec (S-3) pide una llave propia del app nuevo, y separar las llaves
evita confundirlas.

**Verificación (SC-004)**: `apksigner` verifica APK, **no AAB**. Para el AAB se usa
`jarsigner -verify -verbose -certs` (firma y huella de la upload key nueva) y
`bundletool validate` (estructura). La aceptación final la confirma Play Console.

---

## R-7 — Prueba cerrada antes de Producción (A-3 / S-2)

**Hallazgo**: la cuenta es **personal**. Con StoreFlow, Play exigió **12 testers** (no 20) en
prueba cerrada durante **14 días seguidos** antes de dar acceso a Producción (ESTADO, punto
13: cifra verificada en Play Console).

**Decisión**: asumir que el requisito **vuelve a aplicarse** a `cl.almaceo.app`, porque el
acceso a producción se concede por app, no por cuenta. Al crear la app, confirmarlo en Play
Console → Panel → "Acceso a producción". Plan de calendario:
1. Prueba interna (inmediata) para validar instalación.
2. Prueba cerrada con la lista de testers de StoreFlow ("2da Lista"): cada uno debe
   **aceptar la invitación nueva** (gotcha de ESTADO punto 13). Mínimo 12 durante 14 días.
3. Solicitar acceso a Producción, y después hacer el lanzamiento (solo Chile, igual que StoreFlow).

**Impacto**: ≥14 días + revisión de Google (hasta ~7 días). La spec dice "20 testers", y aquí
se corrige a la cifra verificada (12). No cambia ningún requisito.

---

## R-8 — Ficha nueva en Play (FR-007)

**Decisión**: la ficha "Almaceo" se arma de cero. Repite las declaraciones que ya tuvo
StoreFlow (ESTADO puntos 13 y 15): política de privacidad, seguridad de los datos,
clasificación IARC, público objetivo, ID de publicidad = No, estado de operador = Sí,
app **gratuita**, país solo Chile.

Material gráfico **sin "StoreFlow" ni "Almacea"**:
- Ícono 512 (`play-store/ic_launcher_512.png`): se reutiliza (S-5, sin texto).
- Gráfico destacado 1024×500: hay que hacer uno nuevo con "Almaceo". El actual
  (`storeflow_feature_graphic_1024x500.png`) dice StoreFlow.
- Capturas: tomarlas de nuevo desde el build Almaceo. Las actuales muestran la marca vieja.

**Pendiente para el dueño**: la URL de la política de privacidad. Si su dominio o su texto
dicen "StoreFlow", hay que actualizarla antes de enviar la ficha (fuera del repo).

---

## R-9 — Retiro de StoreFlow (FR-009)

**Decisión**: Play no permite borrar una app que alguna vez se publicó. Se **despublica**:
Play Console → StoreFlow → Configuración → "Disponibilidad de la app" → **No publicada**.
**Orden obligatorio**: recién cuando Almaceo esté **disponible en Producción**. Antes de eso,
StoreFlow sigue siendo la única app instalable.

Tras despublicar, se dejan de subir versiones a `cl.storeflow.app`. El keystore
`mi_keystore.jks` se conserva igual (por si hay que volver a publicar o hacer un trámite en Play).

---

## R-10 — Tests (cómo se cubren los SC)

Mismo enfoque que en la spec 003: tests unitarios que escanean fuentes y corren en el hook
`pre-push`, sin emulador ni CI (constitución: no hay CI).

| SC | Cómo | Desvío |
|---|---|---|
| SC-001 | `IdentidadCongeladaTest`: `BuildConfig.APPLICATION_ID == "cl.almaceo.app"` | — |
| SC-002 | `MarcaAlmaceoTest`: escaneo de `strings.xml` + `app_name == "Almaceo"` + el manifest usa `@string/app_name` | `getApplicationLabel` instrumentado → test unitario + verificación visual |
| SC-003 | `MarcaAlmaceoTest`: escaneo de literales de todo `ui/**` + wordmark del login y el Dashboard | Test de UI Compose → escaneo (splash y "Acerca de" no existen; el escaneo cubre todas las pantallas) |
| SC-004 | Comandos `jarsigner` + `bundletool` en quickstart; Play Console manual | `apksigner` no aplica a AAB |
| SC-005 | `IdentidadCongeladaTest`: `versionCode ≥ 1` | — |
| SC-008 | Escaneo preventivo (R-4) | No hay canal de notificaciones |

**Regex de marca prohibida** (C-1): `(?i)store\s*flow|stock\s*flow|almacea`, más las mitades
exactas de wordmark bicolor `store`, `flow`, `cea`.

---

## R-11 — Excepción visible que se mantiene: URL del dashboard

`ConfiguracionScreen.kt:51` muestra y comparte `https://storeflow-dashboard-bice.vercel.app`.
Choca con la letra de FR-003, pero el dashboard web está **fuera de alcance** (no-objetivos)
y el dominio no se puede cambiar desde la app. Se mantiene como excepción documentada en el
test (ya existe en `MarcaAlmaceaTest`). Se quita cuando la spec del dashboard migre el dominio.
**Se informa al dueño**: es el único "storeflow" visible que queda en la app.

---

## R-12 — Correos de backend (A-5 / S-6)

Sin cambios: siguen fuera de esta spec (S-6). No bloquean el build ni la ficha.
