# Data model — Rebrand StoreFlow → Almacea

**Sin cambios de modelo de datos.** Esta feature no agrega ni modifica entidades, tablas,
columnas ni contratos de sincronización.

| Capa | Estado | Versión |
|---|---|---|
| Room (`AppDatabase`) | Sin cambios. No hay migración. | Se mantiene la actual. |
| Supabase (`supabase/`) | Sin cambios. No se aplica la puerta 0 de la constitución. | — |
| DataStore | Sin cambios. Archivo `storeflow_datastore` se mantiene. | — |
| Sync (`SyncPayloads` / `PullDtos`) | Sin cambios. | — |

## Lo único con "estado": identificadores de almacenamiento congelados

La continuidad de datos (FR-008) depende de que **no cambien** estos nombres:
`storeflow.db`, `storeflow_datastore`, `storeflow_sync`, `storeflow_pull` y el
`applicationId` `cl.storeflow.app`. Detalle y test que los fija:
[contracts/marca.md § C-2](./contracts/marca.md).

Transición de instalación, la única que importa:

```text
vc 5 "1.1.0" (StoreFlow) ──instalar encima, mismo package y firma──▶ vc 6 "1.2.0" (Almacea)
   datos en storeflow.db / storeflow_datastore ─────────────▶ mismos archivos, sin migrar
```
