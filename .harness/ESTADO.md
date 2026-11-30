# 📊 ESTADO.md — Estado Dinámico del Proyecto
> **Uso:** Pegar junto con `CLAUDE.md` al inicio de CADA sesión.
> **Actualizar este archivo al cerrar cada sesión** (rama activa, último trabajo, blockers, próximo paso).
> **Última actualización:** 30/11/2026 — **Rebrand StoreFlow → Almacea (app Android)** implementado en `feat/rebrand-almacea` (spec `specs/003-rebrand-almacea/`), **sin push ni merge**. Detalle en el punto 17.
>
> 17. **Rebrand Almacea** (sesión 30/11):
>     - **Hecho:** todo texto visible dice "Almacea": `app_name`, wordmark del login, wordmark bicolor del Dashboard (`ALMA` cian + `CEA` naranja, reemplaza `STORE`+`FLOW`), encabezado `ALMACEA` del Dashboard y ~20 literales en 11 pantallas. Versión **6 / 1.2.0**. Los identificadores internos se mantienen: `applicationId cl.storeflow.app`, paquete `cl.storeflow.warehouse`, `storeflow.db`, `storeflow_datastore`, `WORK_NAME`. No hay migración.
>     - **Tests nuevos (`pre-push`):** `MarcaAlmaceaTest` (sin "StoreFlow" en los literales de `ui/**` ni en `strings.xml`, `app_name`, wordmark) e `IdentidadCongeladaTest` (nombres de almacenamiento, `applicationId`, `versionCode > 5`). Hay que subir la constante `ULTIMO_VERSION_CODE_PRODUCCION` al publicar.
>     - **Pendiente del dueño:** validación en dispositivo (recorrido visual + upgrade real sobre vc 5, quickstart, pasos 3-4); Play Console: nombre de la ficha, **gráfico destacado nuevo** (el actual dice "StoreFlow") y capturas; revisar si el PDF `res/raw/guia_storeflow.pdf` dice "StoreFlow" (no hay fuente en el repo); confirmar la división `ALMA`/`CEA` del wordmark bicolor.
>     - **Hallazgos reportados, sin corregir:** voseo "ingresás" en `ProductosListScreen.kt:733`; `v1.0` escrito a mano en `ReportarErrorScreen.kt:268`; la URL `storeflow-dashboard-bice.vercel.app` queda visible en Configuración (web fuera de alcance); correos de Supabase sin revisar (spec A-3); FR-006 no aplica porque la app no tiene notificaciones.
>
> **Actualización anterior (26/11/2026):** **1.1.0 (vc 5) publicada en Producción.** Planes & Entitlements v1 ya está en `main` (merge `0276e42`, bump de versión `df8d1c3`). Detalle en el punto 16.
>
> 16. **Publicación de la 1.1.0 en Producción** (sesión 26/11):
>     - **Antes:** la ficha pública mostraba la **1.0.3** (publicada el 18/11 y en vivo desde el 19/11). En Play Console, Resumen de publicación tenía **Producción → `5 (1.1.0)` → "Iniciar lanzamiento completo"** en "Cambios listos para publicarse", o sea que Google ya la había aprobado. La publicación gestionada estaba frenando la salida.
>     - **Acción:** se pulsó **"Publicar 1 cambio"** y se confirmó (Google advierte que no se puede deshacer). Ahora la consola marca la **última publicación el 26/11/2026** y no quedan cambios pendientes. Google indica que suele verse en Play en menos de 1 h.
>     - **Pendiente:** confirmar que la ficha pública (`Información de la aplicación` → Versión) muestre la 1.1.0.
>
> **Actualización anterior (21/11/2026):** Planes & Entitlements v1: Fases 5 a 8 implementadas en `feat/planes-entitlements` (app y web), **sin commit ni push**. M2 a M6 y la Edge Function solo en Sandbox. Avance 107 de 118. Pendiente: `psql` (T003, T073, T099, T110), validación en dispositivo de Fases 5 a 7 (T111) y Rollout (Fase 9). Detalle en `TASKS.md`.
>
> **Actualización anterior (18/11/2026):** Fix de páginas de 16 KB (CameraX 1.3.4 → 1.4.2) mergeado a `main` (`cd98503`, **sin push**), validado en Samsung S25 FE (login, Dashboard, escáner, linterna). AAB 1.0.3 regenerado desde `main` y **publicado en Prueba interna** como **4 (1.0.3)** el 18/11 22:42. Prueba cerrada sigue en 3 (1.0.2).
>
> 15. **Fix 16 KB + 1.0.3 en Prueba interna** (sesión 18/11):
>     - **Fix:** `gradle/libs.versions.toml` CameraX → 1.4.2 (rama `fix/16kb-page-size`, commit `56df660`). Sin cambio de versionCode: vc 4 nunca había llegado a Play.
>     - **AAB:** `app/release/storeflow-1.0.3-vc4-release.aab` reemplazó al de octubre (que no tenía el fix). Incluye el `DASHBOARD_URL` nuevo + el fix 16 KB. Notas es-419: compatibilidad 16 KB + nuevo enlace del Dashboard.
>     - **Revisión Play:** 0 errores, 11.301 dispositivos compatibles (sin pérdidas). 2 advertencias no bloqueantes: sin archivo de desofuscación (normal, `isMinifyEnabled = false`) y código nativo sin símbolos de depuración (opcional: `ndk { debugSymbolLevel = "SYMBOL_TABLE" }`).
>     - **Gotchas:** (1) instalar debug sobre una release de Play falla por firma distinta → hay que desinstalar primero (borra datos locales). (2) `connectedDebugAndroidTest` desinstala la app al terminar. (3) `ExampleInstrumentedTest` falla: compara contra `cl.storeflow.warehouse` y el applicationId es `cl.storeflow.app` — test de plantilla desactualizado, no regresión. (4) En Chrome, Play Console está en la cuenta `/u/1/`; `/u/0/` manda a "Crear cuenta de desarrollador".
>     - **PRODUCCIÓN (18/11):** la app ya tenía **acceso a producción concedido** (ESTADO.md estaba desactualizado: decía "en revisión de prueba cerrada"). Había un borrador de producción con 3 (1.0.2) sin enviar y 0 países. Se reemplazó por **4 (1.0.3)**, lanzamiento completo (100%), país **solo Chile**, nota "Lanzamiento inicial de StoreFlow.", y se completó la declaración de **estado de operador = Sí** (TOS URL vacío, es opcional). **Enviados 3 cambios a revisión de Google** (hasta ~7 días).
>     - ⚠️ **Publicación gestionada activada:** cuando Google apruebe, NO sale sola — queda en "Cambios listos para publicarse" y hay que pulsar **Publicar** en Resumen de publicación.
>     - **Pendiente:** push de `main`; publicar manualmente tras la aprobación.
>
> 14. **Migración del dashboard web a Vercel `robin-builds`** (sesión 26/10):
>     - **Por qué:** la cuenta Vercel vieja (`robinson-devs-projects`) se perdió sin recuperación. No se pudo transferir el proyecto (la transferencia exige acceso a la cuenta de origen), así que se **recreó** desde el código local. Proyecto nuevo `storeflow-dashboard`, team id `team_9H5Uj6zArGQwvJhULQXyStcq`. La URL vieja `stockflow-web-eight.vercel.app` queda viva pero congelada y fuera de control.
>     - **URL nueva:** `https://storeflow-dashboard-bice.vercel.app` (`storeflow-dashboard.vercel.app` ya era de un tercero). Mismo Supabase (`quvkxpjstzssivsaqimu`), env vars en production/preview/development. Login probado por el usuario.
>     - **GitHub:** el código web solo existía en el PC. Ahora está en el repo privado `Robin-builds/stockflow-web` (16 ramas, default `master`), conectado a Vercel: push a `master` = deploy a producción. App de Vercel en GitHub limitada a ese repo.
>     - **Gotcha:** el `user.email` global de git es `tu@email.cl` (de relleno) → Vercel **bloquea** los deploys cuyo autor no puede asociar a la cuenta. En `stockflow-web` se fijó localmente `285457338+Robin-builds@users.noreply.github.com`. El repo Android sigue con el de relleno.
>     - **Android:** `DASHBOARD_URL` actualizado + versión 1.0.3 (vc 4), mergeado a `main` y pusheado.
>
> ✅ **RESUELTO 18/11 — 1.0.3 publicada en Prueba interna con AAB regenerado (incluye fix 16 KB), ver punto 15.** Registro original (26/10/2026):
>     - AAB firmado listo: `app/release/storeflow-1.0.3-vc4-release.aab` (versionCode **4**, versionName **1.0.3**, firmado con `mi_keystore.jks` alias `storeflow-key`). Generado desde `main` en el commit `76eb48d`.
>     - Único cambio funcional: `DASHBOARD_URL` → `https://storeflow-dashboard-bice.vercel.app` (cuenta Vercel nueva `robin-builds`; la vieja `robinson-devs-projects` se perdió). Las versiones ≤1.0.2 siguen compartiendo `stockflow-web-eight.vercel.app`, que queda congelada en la cuenta perdida, sin control sobre ella.
>     - Antes de subir: validar en dispositivo Configuración → **Compartir Dashboard** (el link debe ser el nuevo y abrir). Si entretanto hay otros cambios en `main`, regenerar el AAB (`gradlew :app:bundleRelease`) en vez de subir este.
>     - Nota de cambios sugerida: "Actualizamos el enlace del panel web."
>
> 13. **Play Console: instalación de testers + prueba cerrada** (sesión 03/10):
>     - **Por qué el Moto G60 no podía instalar** ("No se encontró el elemento" en Play Store): `robinson.001.01@gmail.com` estaba en la lista de testers de la prueba **interna** ("2da Lista", 5 correos), pero **nunca había aceptado la invitación**. Estar en la lista NO alcanza: cada tester debe abrir el enlace de participación con SU cuenta y tocar "Accept invite". Tras aceptarla, se instaló sola desde Play (1.0.1). `chileapps.cl@gmail.com` tampoco la tiene aceptada al 03/10. Enlace prueba interna: `https://play.google.com/apps/internaltest/4701320568601278083`. Gotcha: si el navegador tiene varias cuentas de Google abiertas, verificar el avatar antes de aceptar (el enlace se abre con la cuenta por defecto).
>     - **Que el Moto G60 sea el dispositivo de desarrollo no bloquea nada** — solo importaría si estuviera instalado un build de Android Studio con el mismo `applicationId` (firma distinta → hay que desinstalarlo antes).
>     - **Prueba cerrada - Alpha** (track `4700787748170188385`): asignada "2da Lista", versión **3 (1.0.2)**, 172 países. Dos bloqueos resueltos antes de poder enviarla: (1) **declaración de permisos de fotos/videos** → se quitó `READ_MEDIA_IMAGES` del manifiesto (nunca se usaba: desde Android 10 `ReportarErrorScreen` usa el selector del sistema; Google rechaza la declaración para uso ocasional) — rama `fix/quitar-permiso-media`, mergeada a `main`; el error persistía mientras la prueba **interna** siguiera sirviendo la 1.0.1 (Play revisa todas las versiones activas), así que la 1.0.2 se publicó también en interna. (2) **Declaración de ID de publicidad** → "No" (no hay permiso `AD_ID` en el manifiesto final; Crashlytics no lo usa, no hay AdMob/Analytics). **Enviada a revisión el 03/10** (14 cambios). Advertencias no bloqueantes: sin archivo de desofuscación y sin símbolos nativos.
>     - **Requisito para producción (cuenta personal):** 12 testers inscritos en la prueba **cerrada** (no cuenta la interna) durante 14 días seguidos. Hoy hay 5 en la lista → faltan al menos 7. Verificar la cifra vigente en Panel de control → "Acceso a producción".
>     - **06/10:** prueba cerrada aprobada y activa (1.0.2). Enlace correcto para unirse: `https://play.google.com/apps/testing/cl.storeflow.app` (abrir en Chrome, NO tocarlo desde WhatsApp — abre la app Play Store y da "No se encontró el elemento"). La ficha `store/apps/details?id=cl.storeflow.app` solo funciona después de unirse. La app estaba **de pago ($10.000)** → en prueba cerrada se cobra a los testers; se cambió a **gratuita** (irreversible) — modelo futuro: freemium con suscripciones in-app (Play Billing). Al 06/10: 7 correos en "2da Lista", 1 tester aceptado. **Gotcha instalación:** si la app Play Store del celular dice "No se encontró el elemento" pero la ficha web sí muestra "Descargar", instalar desde la web (Chrome → Descargar → elegir dispositivo) — funcionó con el primer tester externo (06/10).
    - Cuenta de desarrollador: `chileapps.cl@gmail.com` (en Chrome es `/u/1` de Play Console; `/u/0` mercadeo9999 no tiene cuenta de desarrollador).
>
> 12. **`usuario_id` en `MovimientoEntity`** (23/08) — ver detalle abajo.
>
> **Detalle punto 12 — `usuario_id` en `MovimientoEntity`** — cierra el gap documentado en `PUENTE.md`: la web (columna "Usuario" en Movimientos, agregada el 23/08) mostraba "—" para todo porque Android nunca escribía este campo. Migración Room `MIGRATION_8_9` (mismo patrón que `lote_id` en la 7→8): `ALTER TABLE movimientos ADD COLUMN usuario_id TEXT REFERENCES usuarios(id) ON DELETE SET NULL`. `MovimientoRepository` ahora inyecta `AuthSessionDao` y setea `usuario_id` en las 4 rutas de creación de movimientos + el stock inicial de `ProductoRepository.crear()`. Propagado a Supabase vía `SyncPayloads`, leído de vuelta vía `PullDtos`. Test nuevo `MovimientoRepositoryTest.kt` (no existía antes, 4 tests). **Validado en dispositivo físico (Moto G60):** upgrade real v8→v9 (no reinstalación limpia) sin crash, movimiento nuevo sincronizado, columna Usuario en la web mostrando el nombre real. Único bache real del proceso: la primera prueba falló porque el `refresh_token` de la sesión del dispositivo estaba vencido (HTTP 400 al refrescar) — sin relación con el cambio, se resolvió cerrando/reabriendo sesión. Commit mergeado a `main` y pusheado a `origin/main`. Plan completo en `docs/plans/2026-08-23-usuario-id-movimientos.md`.
>
> **Nota — plan y ejecución del lado web (mismo día 23/08):** en la misma sesión se hizo bastante trabajo en `stockflow-web` (5 páginas nuevas de solo lectura, fix crítico de env vars de Supabase en Vercel — apuntaban al proyecto viejo desde la migración del 08/08 sin que nadie lo notara, paginación real server-side, sistema de temas, logo real, etc.) — el detalle completo vive en `stockflow-web\.harness\ESTADO.md`, no se duplica acá. Lo único con impacto directo en este repo es el punto 12 de arriba.
>
> 11. **Keystore nuevo encontrado + AAB firmado subido a Play Console** — el keystore que el usuario había creado el 15/08 no estaba donde `keystore.properties` apuntaba (`Desktop\storeflow-release.jks`, que no existe); apareció como `mi_keystore.jks` en 3 copias (`Desktop`, `Documents\StoreFlow - importante\jks`, `Documents\Obsidian Vault` — esta última es el keystore VIEJO del 18/07, no usar). Credenciales del usuario (alias `storeflow-key`) verificadas con `keytool -list` contra el archivo del 15/08 antes de firmar — coinciden. `keystore.properties` actualizado para apuntar a `Documents\StoreFlow - importante\jks\mi_keystore.jks`. Toda esta info quedó consolidada en `Documents\StoreFlow - importante\keystore-info.md` (los dos archivos viejos de esa carpeta, un `.md` y un `.pdf` con la misma info, se borraron a pedido del usuario). Se generó el AAB (`bundleRelease`) y se subió a Play Console → StoreFlow → Prueba interna: **al intentar subir se detectó que ya había una versión `1 (1.0.0)` publicada ahí desde el 15/08** (sin los fixes de sesiones anteriores) — Play Console no permite reusar `versionCode`, así que se subió `versionCode` a **2** / `versionName` a **"1.0.1"** en `app/build.gradle.kts` antes de regenerar el AAB. Publicado como versión **2 (1.0.1)**, 16/08 20:11, "Disponible para testers internos" — **pero el canal no tiene testers asignados todavía** (advertencia de Play Console al publicar), así que por ahora nadie puede instalarla hasta que se configure la pestaña "Testers" del canal de Prueba interna. Google Play App Signing está activo (las versiones se re-firman con la clave de Google al distribuirse; el keystore propio es solo la "upload key").
> 9. **Mensaje claro de sin conexión** — se detectó en dispositivo físico (Moto G60) que un registro fallido por falta de internet mostraba la excepción técnica cruda (`Unable to resolve host...`) directo al usuario. `AuthRepository` (`login`, `registrar`, `cambiarPassword`) ahora detecta `UnknownHostException`/mensaje "Unable to resolve host" y muestra "Sin conexión a internet. Verifica tu WiFi o datos móviles e intenta nuevamente." — commit `eb76947`.
> 10. **Integración Firebase Crashlytics** — primer SDK externo del proyecto (aparte de Supabase). Proyecto Firebase `storeflow-8bf78` ya creado por el usuario, app registrada con `applicationId = cl.storeflow.app`. Se agregaron plugins `google-services` (4.5.0) y `firebase-crashlytics` (3.0.7) + `firebase-bom` (34.17.0) — versiones verificadas contra el Maven de Google, no de memoria (conocimiento del asistente llega a enero 2026). `google-services.json` versionado (no es secreto, está restringido por `applicationId`+SHA — a diferencia de `keystore.properties`/`*.jks` que sí están gitignorados). Nueva clase `CrashlyticsTree` (`Timber.Tree`) que reenvía `Timber.w`/`Timber.e` existentes a `Crashlytics.recordException()` sin tocar los call sites de repositories/workers. Colección deshabilitada en debug (`setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG)`), habilitada por defecto en release. **Validado en dispositivo físico:** crash forzado temporalmente (revertido después) llegó a la consola de Firebase — con un matiz: el dispositivo se quedó sin internet a mitad de la prueba (mismo problema del punto 9) y Crashlytics lo reintentó solo al recuperar conexión, sin perder el reporte (queda cacheado en disco hasta poder subirlo). Primer crash de una app nueva en Firebase tardó ~2 min en aparecer en consola (demora esperada, documentada por Google).
> 8. **Cambio de `applicationId`** (`cl.storeflow.warehouse` → `cl.storeflow.app`) — el listing anterior en Play Store quedó con el keystore perdido; se abandona y se crea uno nuevo desde cero. `namespace` de Kotlin **se mantiene** en `cl.storeflow.warehouse` (solo cambia el identificador de publicación, no el código). `versionCode`/`versionName` en `app/build.gradle.kts` arrancaron en 1/"1.0.0", ahora en **2/"1.0.1"** (ver punto 11). Sin impacto en Supabase (no hay OAuth ni deep links atados al `applicationId`) ni en `AndroidManifest.xml` (usa `${applicationId}` dinámico). Quedan como referencias cosméticas sin actualizar (no bloquean build/publicación): `.harness/CLAUDE.md` (línea de nombre del proyecto), `docs/plans/2026-08-08-reset-password.md`, `.claude/settings.local.json` (rutas de test hardcodeadas). **Ya en `main`** (mergeado el 16/08 junto con los puntos 9-10). **Resuelto (16/08):** keystore nuevo localizado y AAB firmado generado y subido — ver punto 11. `proguard-rules.pro` revisado y está vacío pero `isMinifyEnabled = false` en release, así que no aplica para este build.
>
> **Sesión 09/08/2026** — recuperación/limpieza (sin feature nueva de fondo) + ajustes chicos de ayuda contextual y de idioma, todo directo a `main` (sin rama propia, cambios pequeños de texto/UI):
> 1. Se encontraron y mergearon a `main` dos ramas de julio que habían quedado huérfanas tras cambios de rama: `feat/guia-usuario-interactiva` (ayuda contextual) y `feat/scanner-busqueda-dashboard` (escaneo QR en buscador global) — commit `bc001d3`.
> 2. Se corrigió este documento: `feat/reset-password` y `feat/historial-movimientos-android` ya estaban mergeadas a `main` desde antes, pero seguían listadas aquí como pendientes — todas las ramas locales quedaron al día con `main` (`git branch --no-merged main` da vacío) — commit `b4e674e`.
> 3. Se agregó `BotonAyuda` ("?") junto al switch "Es perecedero" (form de producto) y al campo "Fecha de caducidad" (diálogo de Entrada en Movimientos) — el usuario (dueño del proyecto) no tenía claro dónde se ingresaba la fecha de vencimiento y pidió explicarlo ahí mismo. De paso se corrigieron 2 usos de "acá" (rioplatense) a "aquí" — commit `6c58e42`.
> 4. Se revisó todo `app/src/main/java/` buscando voseo/argentinismos (público: Chile) — no había más casos. Se agregó la convención "Textos UI: español neutro LatAm" a `CLAUDE.md` para que no se repita.
> 5. **Branding/ícono** (rama `feat/icono-app`, mergeada a `main`): se reemplazó el ícono placeholder de Android Studio (fondo verde con grilla, nunca personalizado) por un adaptive icon real — fondo `#0D1519`, primer plano con cajas cian/naranja, versión monocroma para íconos tematizados (Android 13+). El usuario proveyó el export de Android Studio (`Image Asset`) en `Desktop\res`; se fusionó con `app/src/main/res` en vez de reemplazar la carpeta entera (esa carpeta no traía `colors.xml`/`strings.xml`/`themes.xml`/`file_paths.xml`/el PDF de la guía — reemplazarla íntegra habría roto el build). De paso se migró `mipmap-anydpi` → `mipmap-anydpi-v26` (redundante desde que minSdk es 27) — commit `681d096`.
> 6. Se agregó el logo (`ic_launcher_foreground`) junto al nombre de la app en el header del Dashboard y en el TopAppBar de Configuración. El wordmark "STOREFLOW" — que se perdía en gris sobre el tema más oscuro — pasó a bicolor corporativo (STORE cian, FLOW naranja) con contorno blanco delgado (dos `Text` superpuestos: uno con `drawStyle = Stroke` en blanco detrás, el relleno de color encima) — mismo commit `681d096`. Se probó (y se descartó, a pedido del usuario) recolorear el ícono de engranaje de Configuración con los mismos colores de marca — quedó en su gris neutro original.
> 7. **Linterna en el escáner** — `BarcodeScannerDialog` (compartido por form de producto, Productos y buscador del Dashboard) ahora tiene un botón de linterna vía `CameraX CameraControl.enableTorch()`, útil para escanear en bodegas oscuras. Solo se muestra si `cameraInfo.hasFlashUnit()`. Primera versión (ícono chico, blanco sobre transparente) resultó poco visible — se rehízo como botón circular de 56dp con fondo sólido (naranja apagada `#F0921E` / amarillo encendida `#FFD500`, ícono negro). Se probó y se descartó una card "Linterna" standalone en el Dashboard (`CameraManager.setTorchMode`, sin preview) — el usuario prefirió mantener solo el botón dentro del escáner; "Historial de movimientos" volvió a ocupar el ancho completo — commit `dd983c3`.

---

## 🌿 RAMAS

Sin rama activa — `feat/cambio-applicationId-play-store`, `fix/mensaje-error-sin-conexion` (16/08) y `fix/quitar-permiso-media` (03/10) ya están mergeadas a `main`. Siguen existiendo como ramas locales sin borrar; se pueden eliminar cuando se confirme que no hace falta volver a ellas.

**Estado de publicación (26/11):** Producción en **5 / "1.1.0"**, publicada el 26/11/2026 (antes estaba la 4 / "1.0.3"). Solo Chile, lanzamiento completo, con publicación gestionada activada. Ver el punto 16.

**Estado de publicación anterior (26/10):** `main` en versión **4 / "1.0.3"** (solo cambia el link del dashboard), AAB generado pero **no subido**; en Play sigue publicada la **3 / "1.0.2"**. Detalle 03/10: Prueba interna: 1.0.2 activa, instalada vía Play en el Moto G60. Prueba cerrada: 1.0.2 **en revisión de Google** (hasta ~7 días). **Pendiente:** (1) cuando se apruebe, que cada tester acepte la invitación de la prueba **cerrada** (enlace distinto al de la interna, aparece en su pestaña Testers); (2) juntar ≥12 testers inscritos y mantenerlos 14 días seguidos; (3) validar en el Moto G60 "Reportar problema → adjuntar imagen" con la 1.0.2 — ver punto 13.

Única feature con diseño abierto (no una rama activa): **Proveedores UI** — ver `🗺️ FEATURES FUTURAS / PENDIENTES`.

---

## ✅ ESTADO ACTUAL — Fases completadas

```
FASE 0 (Setup)                         ✅ Completa
FASE 1 (Auth)                          ✅ Completa
FASE 2 (Productos CRUD)                ✅ Completa
FASE 3 (Movimientos)                   ✅ Completa
FASE 4 (Alertas)                       ✅ Completa
FASE 5A (Sync push)                    ✅ Completa — validada en dispositivo físico
FASE 5B (Sync pull)                    ✅ Completa — validada en dispositivo físico (2 cuentas)
FASE 6 (Multi-bodega + Roles)          ✅ Completa — validada en dispositivo físico
FASE 7 (Pulido UI)                     ✅ Completa — validada en dispositivo físico
FASE 8 S1-S5 (Dom. rico + Atributos)  ✅ Completa — tests de dominio verdes
FASE 9 S1 (Config. atributos UI)       ✅ Completa — validada en dispositivo físico
FASE 9 S2 (Form. producto atributos)   ✅ Completa
FASE 9 S3 (Sync push atributos)        ✅ Completa — validada en dispositivo físico
FASE 9 S4 (Pull atributos)             ✅ Completa — validada en 2 dispositivos
FASE 10 S1 (Reg. usuario en empresa)   ✅ Completa — Edge Function deployada
FASE 10 S2 (UsuariosScreen ADMIN)      ✅ Completa — validada en 2 dispositivos físicos

POST-MVP:
  Escaneo QR/Barcode (SKU)             ✅ Validada en dispositivo físico
  Selección masiva                     ✅ Validada en dispositivo físico
  Compartir stock / dashboard web      ✅ Validada en dispositivo físico
  Búsqueda SKU/barcode                 ✅ Validada en dispositivo físico
  Login UX teclado                     ✅ Completo
  Renombrado StockFlow→StoreFlow       ✅ Completo (package cl.storeflow.warehouse)
  Sistema de temas composable          ✅ Validado en dispositivo físico (incl. Búnker)
  Reportar problema                    ✅ Wireado en MainActivity/ConfiguracionScreen
  Card alertas en Dashboard            ✅ Presente en código actual
  Nombres duplicados + descripción     ✅ SKU único por empresa (case-insensitive)
  ConfiguracionScreen (cards)          ✅ Completo
  Dashboard web                        ✅ En producción
  Paginación "Cargar más" Productos    ✅ Validada en dispositivo físico
  Fallback downgrade Room              ✅ main (86d69fa)
  Búsqueda productos en Dashboard      ✅ Validada en dispositivo físico, mergeada a main
  Lotes / Trazabilidad caducidad       ✅ Completo (5/5 sesiones) — mergeada a main
  Historial global de movimientos      ✅ Validada en dispositivo físico — mergeada a main
  Cambio/reseteo de password           ✅ Validada en dispositivo físico — mergeada a main
  Ayuda contextual ("?" + PDF + toggle)✅ Validada en dispositivo físico — mergeada a main (09/08)
  Escaneo QR en buscador de Dashboard  ✅ Validada en dispositivo físico — mergeada a main (09/08)
  Ícono de app + wordmark de marca     ✅ Validada en dispositivo físico — mergeada a main (09/08)
  Linterna en escáner QR/barcode       ✅ Validada en dispositivo físico — mergeada a main (09/08)
```

---

## ✨ FEATURES IMPLEMENTADAS (resumen para contexto)

- 📷 **Escaneo QR/Barcode** — `BarcodeScannerDialog` (ML Kit + CameraX). Botón en campo SKU (form de producto), en el buscador de `ProductosListScreen`, y en el buscador global del Dashboard (`BusquedaProductoCard`). Incluye linterna (`CameraControl.enableTorch()`) — botón circular 56dp, naranja/amarillo según estado, visible solo si `cameraInfo.hasFlashUnit()`.
- 🗂️ **Selección masiva** — `seleccionados: StateFlow<Set<String>>`, `modoSeleccion` derivado, `eliminarSeleccionados()`, `transferirSeleccionados()`. "Seleccionar todos" opera sobre `productosVisibles`.
- 🎨 **Atributos dinámicos** — solo tipo TEXT en UI (MVP). `NUMBER`/`DATE` en enum, sin UI.
- 🌗 **Temas composables** — `PaletaId` (Forja/Planta/Búnker) × `OscuridadId` (Penumbra/Nocturno/Abismo). Reemplaza `TemaApp` (eliminado). Persiste en DataStore (dos keys). Selector visual en ConfiguracionScreen.
- 💬 **Compartir stock** — `ACTION_SEND` desde AlertasScreen, ProductosListScreen y ConfiguracionScreen.
- 👥 **Gestión de usuarios ADMIN** — Edge Function `registrar-usuario-empresa` con `SUPABASE_SERVICE_ROLE_KEY` server-side (Supabase Admin API no disponible en móvil).
- 📄 **Paginación "Cargar más"** — en memoria. `tamanioPagina` (25/50/100). Búsqueda resetea ventana visible. "Compartir inventario" sigue operando sobre el total filtrado.
- 🔍 **Búsqueda global en Dashboard** — por nombre/SKU en **todas las bodegas** (`ProductoDao.observarConStockPorEmpresa`). Solo lectura, con escaneo QR. "Ver en Productos" navega con búsqueda precargada vía `Rutas.productosConBusqueda()`.
- 🥫 **Lotes / FEFO** — `es_perecedero` toggle en form de producto. Entrada pide `DatePicker` + número de lote. Salida aplica FEFO automático multi-lote. "Próximos a vencer" en AlertasScreen + card dividida en Dashboard (`AlertaMiniCard`). Sync completo contra Supabase.
- 📋 **Historial global de movimientos** — `MovimientoDao.observarPorEmpresa` (JOIN productos), `HistorialMovimientosViewModel/Screen` con búsqueda + paginación "Cargar más". Card de entrada en Dashboard (todos los roles).
- 🔑 **Cambio/reseteo de contraseña** — auto-servicio (`AuthRepository.cambiarPassword`, diálogo en Configuración) + reseteo por ADMIN (`AuthRepository.resetearPasswordUsuario`, Edge Function `resetear-password-usuario`, diálogo en UsuariosScreen, oculto para la propia fila del ADMIN logueado).
- ❓ **Ayuda contextual** — `BotonAyuda` ("?") en cards de Dashboard (Productos, Bodegas, Historial, alertas stock bajo/próximos a vencer, Configurar productos, Usuarios, Menor stock, Sin actividad), en Configuración (Dashboard Web, Apariencia), en form de producto (Stock mínimo, Es perecedero) y en el diálogo de Entrada de Movimientos (Fecha de caducidad). Toggle "Mostrar ayuda contextual" en Configuración → sección Ayuda (`AyudaRepository`/`AyudaViewModel`, persistido en DataStore, expuesto a todo el árbol vía `LocalMostrarAyuda`). Guía PDF descargable (`GuiaPdf.abrirGuiaPdf`, `FileProvider`). `OnboardingDialog` en primer ingreso al Dashboard.
- 🎨 **Ícono de app + wordmark** — adaptive icon real (fondo `#0D1519`, cajas cian `#2EC6DA`/naranja `#F0921E`, monocromo para Android 13+), reemplaza el placeholder de Android Studio. Logo (`ic_launcher_foreground`) junto al nombre en el header del Dashboard (28dp) y en el TopAppBar de Configuración (30dp, lado derecho). Wordmark "STOREFLOW" bicolor (STORE cian, FLOW naranja) con contorno blanco delgado vía `Text` duplicado (`drawStyle = Stroke` blanco detrás + relleno de color encima).

---

## 🗺️ FEATURES FUTURAS / PENDIENTES

| Feature | Estado | Notas |
|---|---|---|
| 💬 WhatsApp notif. push | ☐ Pendiente | Edge Function Supabase; requiere aprobación Meta; cero impacto Android |
| Atributos NUMBER/DATE | ☐ Pendiente | Enum listo, sin UI |
| Proveedores UI | ☐ Pendiente — intento revertido | Rolodex simple insuficiente. Falta definir relación N:N producto↔proveedor y dónde vive el precio de costo (por proveedor, no en `Producto`) antes de reintentar. Es COMPLEJA (migración Room + decisión de diseño abierta) → amerita `docs/plans/*.md`. Ver detalle en `TASKS.md` |
| Paginación real Supabase (web) | ☐ Pospuesta | Stock no es columna real — requeriría vista SQL en Supabase para ordenar/paginar por stock |

---

## 🌐 PROYECTO WEB (`stockflow-web`)

**Path local:** `C:\Users\Windows 11\Documents\dev\stockflow-web`
**Stack:** Next.js · TypeScript · Tailwind · @supabase/ssr
**URL producción:** `https://storeflow-dashboard-bice.vercel.app` — cuenta Vercel `robin-builds`, proyecto `storeflow-dashboard` (migrado 26/10/2026; la URL vieja `stockflow-web-eight` quedó en la cuenta perdida `robinson-devs-projects`). `DASHBOARD_URL` en Android actualizado en rama `fix/url-dashboard-nueva-cuenta`.

**Páginas:** login, dashboard (resumen), productos, movimientos, `productos/importar` (nuevo).
- Productos: filtro por bodega, orden Nombre/Precio/Stock/Alerta, exportar CSV (BOM UTF-8).
- Movimientos: paginación 25/página, orden por columna, búsqueda por nombre de producto (`?q=`), badge tipo ENTRADA/SALIDA/AJUSTE corregido.
- **Fix crítico:** `utils/getRol.ts` consultaba `usuarios.user_id` (no existe — la PK `id` ya es el uid de auth) → rol siempre caía a OPERADOR. Corregido en `feat/historial-movimientos` e `feat/importar-productos-csv`.

**Ramas sin mergear a `master`:**
- `feat/historial-movimientos` — búsqueda + fix badge tipo + fix getRol (commiteada).
- `feat/importar-productos-csv` — import CSV masivo (en progreso): plantilla descargable con atributos dinámicos, preview/validación, commit en lotes de 300 vía `supabase-js` (sin RPC). Solo creación, no actualiza existentes. Toca `getRol.ts` (mismo fix, sin conflicto esperado) y `productos/page.tsx`.

*(Nota: esto es del repo web, separado del Android. No se tocó en la sesión 09/08.)*

---

## 🧪 ÚLTIMAS PRUEBAS FÍSICAS

| Feature | Dispositivo | Resultado | Bugs encontrados |
|---|---|---|---|
| Lotes S1 esquema v7→v8 | Moto G60 | ✅ | 1er intento sin `REFERENCES` inline crasheaba — corregido |
| Lotes S2 Supabase sync | Moto G60 + Supabase real (~10k registros) | ✅ | ninguno |
| Lotes S3 toggle perecedero | Moto G60 | ✅ | Falsa alarma: atributo obligatorio sin valor (validación preexistente) |
| Lotes S4 entrada+salida FEFO | Moto G60 | ✅ split 6+4=10 confirmado | Falsa alarma: lotes de pruebas previas ya agotados |
| Lotes S5 alertas + Dashboard | Moto G60 | ✅ con fecha en el pasado | Falsa alarma: usuario no vio sección nueva sobre la conocida |
| Búsqueda productos Dashboard | Moto G60 | ✅ | ninguno |
| Sistema de temas composable | Moto G60 | ✅ (incl. Búnker cian) | 2 rondas de ajuste post-validación (contraste cerrar sesión + unificación íconos) |
| Paginación "Cargar más" | Moto G60 | ✅ | `gradlew.bat test` falla por `contarConNombre` (bug preexistente en `ProductoAtributosFormTest`, no relacionado) |
| Fix fallback downgrade Room | Moto G60 (schema v8 vs v7 en código) | ✅ | Crash root-caused vía logcat antes del fix |
| 5B Sync pull final | Samsung S25 FE, 2 cuentas | ✅ | Plugin serialización, precio Double→Int, Room FK migration (resueltos) |
| 10 S2 UsuariosScreen | 2 dispositivos físicos | ✅ | ninguno |
| Historial global de movimientos | Moto G60 | ✅ | ninguno |
| Fix edge-to-edge Dashboard (header fijo + insets) | Moto G60 | ✅ | Llave de cierre faltante al mover el header fuera del scroll — corregida antes de instalar |
| Cambio/reseteo de password (auto-servicio + ADMIN) | Dispositivo físico | ✅ | ninguno |
| Escaneo QR en buscador global del Dashboard | Moto G60 | ✅ | ninguno |
| Ayuda contextual ("?" en cards, toggle, guía PDF) | Moto G60 | ✅ | ninguno — recuperada de rama huérfana de julio, revalidada tras merge |
| Ayuda contextual — "Es perecedero" + "Fecha de caducidad" | Moto G60 | ✅ | ninguno |
| Linterna en escáner QR/barcode | Moto G60 | ✅ | 1ra versión (ícono chico) poco visible — rehecha como botón circular de color; card standalone en Dashboard probada y descartada |
| Ícono de app (adaptive icon nuevo) | Moto G60 | ✅ | ninguno |
| Logo + wordmark bicolor en Dashboard/Configuración | Moto G60 | ✅ | Colores del engranaje de Configuración probados en 2 combinaciones, ninguna convenció — se revirtió a gris neutro original |
| Instalación desde Play (prueba interna, 1.0.1) | Moto G60 | ✅ instalada vía `com.android.vending`, abre en login | "No se encontró el elemento" hasta que la cuenta aceptó la invitación de testers |
| Galería en "Reportar problema" sin `READ_MEDIA_IMAGES` (1.0.2) | Moto G60 | ☐ Pendiente | — |
