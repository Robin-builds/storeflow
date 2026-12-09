# Quickstart — validación de Almaceo como app nueva

Referencias: [contrato](./contracts/marca.md) · [research](./research.md)

## Prerrequisitos (manuales, del dueño)

1. **Firebase**: en el proyecto `storeflow-8bf78`, agregar las apps Android `cl.almaceo.app` y
   `cl.almaceo.app.sandbox`. Descargar los dos `google-services.json` y reemplazar
   `app/google-services.json` y `app/src/sandbox/google-services.json` (R-3). Sin esto, el
   build falla.
2. **Upload key**: crear el keystore nuevo y guardarlo fuera del repo (R-6):
   ```powershell
   keytool -genkeypair -v -keystore "<carpeta segura>\almaceo-upload.jks" -alias almaceo-upload -keyalg RSA -keysize 2048 -validity 10000
   ```
   Apuntar `keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`)
   al keystore nuevo. Respaldar el `.jks` y anotar las credenciales en `keystore-info.md`.

## 1. Tests del contrato (en local / `pre-push`)

```powershell
./gradlew testDebugUnitTest --tests "cl.storeflow.warehouse.constitucion.*"
```
Esperado: verde. `MarcaAlmaceoTest` (C-1) y `IdentidadCongeladaTest` (C-2) pasan. Para probar
que el test detecta una violación, poner temporalmente `"Almacea"` en un literal de `ui/`
(debe fallar) y revertir.

Chequeo rápido de SC-002:
```powershell
Select-String -Path app/src/main/res/values*/strings.xml -Pattern "storeflow|almacea"   # 0 resultados
```

## 2. Instalación en dispositivo (Puerta 3)

```powershell
./gradlew installDebug
adb shell pm list packages | Select-String almaceo     # package:cl.almaceo.app
```
Verificar a la vista: nombre bajo el ícono "Almaceo", wordmark del login, wordmarks del
Dashboard (`ALMACEO` y `ALMA`+`CEO` con los mismos colores), onboarding "¡Bienvenido a
Almaceo!", Configuración → Guía rápida, compartir inventario o alertas. Ningún texto dice
StoreFlow ni Almacea (salvo la URL del dashboard, R-11). Si StoreFlow está instalada en el
mismo equipo, conviven como apps separadas (FR-010). Iniciar sesión en Almaceo sincroniza
los datos de la empresa.

Sandbox: `./gradlew installSandbox` → package `cl.almaceo.app.sandbox`, apunta a Supabase Sandbox.

## 3. AAB firmado (SC-004)

```powershell
./gradlew bundleRelease
jarsigner -verify -verbose -certs app/release/app-release.aab   # "jar verified."; certificado = almaceo-upload
java -jar bundletool.jar validate --bundle=app/release/app-release.aab
```
Comprobar que la huella SHA-256 del certificado coincide con la de `keytool -list -v` del
keystore nuevo, **no** con `storeflow-key`.

## 4. Play Console (SC-006, SC-007, manual)

1. Crear app "Almaceo", gratuita, con Play App Signing. Subir el AAB a **Prueba interna**.
   El id que muestra Play debe ser `cl.almaceo.app`.
2. Completar la ficha y las declaraciones (R-8) con el gráfico destacado y las capturas nuevas.
3. Revisar "Acceso a producción": si pide prueba cerrada, hacerla con ≥12 testers durante 14
   días (R-7).
4. Lanzar a Producción (Chile). Verificar `play.google.com/store/apps/details?id=cl.almaceo.app`
   → título "Almaceo" (SC-006).
5. **Recién después**: StoreFlow → Disponibilidad de la app → "No publicada" (SC-007).
6. Actualizar `ULTIMO_VERSION_CODE_PRODUCCION` y `.harness/ESTADO.md` en el mismo commit.
