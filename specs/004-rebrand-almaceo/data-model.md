# Data Model — Almaceo como app nueva en Play

**Sin cambios de modelo de datos.** No hay entidades Room nuevas, columnas, migraciones,
tablas en Supabase ni RLS. El esquema y los nombres de almacenamiento (`storeflow.db`,
`storeflow_datastore`) se mantienen (research R-2).

La app nueva arranca con almacenamiento local vacío (package distinto, FR-010). Tras iniciar
sesión, sincroniza desde Supabase igual que una instalación nueva de StoreFlow: los datos de
las empresas viven en el servidor (mismo proyecto `quvkxpjstzssivsaqimu`).

## Entidades de configuración (no persistidas en BD)

| Entidad | Atributos | Valor nuevo | Dónde vive |
|---|---|---|---|
| Identidad de la app | applicationId, label, versionCode, versionName | `cl.almaceo.app`, "Almaceo", 1, "1.0.0" | `app/build.gradle.kts`, `strings.xml` |
| Identidad sandbox | applicationId | `cl.almaceo.app.sandbox` (derivado) | `app/build.gradle.kts` (sufijo, sin cambio) |
| Llave de subida | keystore, alias | `almaceo-upload.jks` / `almaceo-upload` | Fuera del repo; `keystore.properties` (gitignorado) |
| Config Firebase | package_name por cliente | `cl.almaceo.app`, `cl.almaceo.app.sandbox` | `app/google-services.json`, `app/src/sandbox/google-services.json` |

## Transiciones de estado — fichas de Play

```text
Almaceo:   (no existe) → Prueba interna → Prueba cerrada (≥12 testers × 14 días) → Producción
StoreFlow: Producción ──────────────── (solo cuando Almaceo está en Producción) ──→ No publicada
```

Regla: StoreFlow nunca pasa a "No publicada" mientras Almaceo no esté en Producción (FR-009,
research R-9).
