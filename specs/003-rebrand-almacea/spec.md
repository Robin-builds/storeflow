# Feature Specification: Rebrand StoreFlow → Almacea (app Android)

**Feature Branch**: `feat/rebrand-almacea`

**Created**: 2026-11-30

**Status**: Borrador

**Input**: Spec "Rebrand StoreFlow → Almacea" entregada por el dueño. Alcance: solo app Android; `applicationId` congelado.

## Problema y usuario

La marca "StoreFlow" es inviable: ya existe como marca de software fuera de Chile y alguien registró el nombre dentro de Chile. La app está en producción en Google Play (`cl.storeflow.app`) con cero descargas reales. Hay que reemplazar toda presencia visible de "StoreFlow" por **Almacea** en la app Android, sin cambiar el `applicationId` (congelado en producción) y sin romper instalaciones existentes.

- **Usuario afectado:** el almacenero/pyme que usa (o instalará) la app, y el dueño del producto expuesto al riesgo legal de marca.
- **Núcleo del problema:** coherencia de marca + eliminación del riesgo legal público, al menor costo operativo.

## Historias (priorizadas)

- **US-1 (P1)** — Como usuario, veo "Almacea" en todas las superficies de la app (launcher, pantallas, notificaciones) para que la marca sea coherente y no haya rastro de "StoreFlow". *Valor: coherencia de marca, cero confusión.*
- **US-2 (P1)** — Como dueño del producto, la ficha de Play muestra "Almacea" para cerrar el conflicto de marca en el canal público. *Valor: elimina el riesgo legal visible.*
- **US-3 (P2)** — Como usuario existente, actualizo a la versión rebrandeada sin perder mis datos locales (inventario, movimientos, config). *Valor: continuidad, no romper instalaciones.*
- **US-4 (P3)** — Como dev, el `applicationId` permanece estable para no perder la ficha de producción ni re-gatillar el testing de Play. *Valor: cero costo de migración.*

## Requisitos funcionales

- **FR-001** — El nombre bajo el ícono de la app (launcher label / `android:label`) es "Almacea".
- **FR-002** — Ninguna pantalla ni texto visible al usuario dentro de la app contiene el string "StoreFlow" (splash, onboarding, Acerca de, ajustes, vacíos, errores, diálogos).
- **FR-003** — El nombre de la app en la ficha de Google Play es "Almacea".
- **FR-004** — El `applicationId` permanece exactamente `cl.storeflow.app` (invariante: no se cambia).
- **FR-005** — El wordmark/logotipo textual de la app muestra "Almacea" (el ícono/forma visual se mantiene sin cambios).
- **FR-006** — Las notificaciones (push y locales) y el nombre de su canal muestran "Almacea" en todo texto visible.
- **FR-007** — Los metadatos visibles de la app (pantalla Acerca de / pie / about) muestran "Almacea" como nombre del producto.
- **FR-008** — Al instalar la versión rebrandeada sobre una instalación previa (mismo package), los datos locales persistentes (Room DB, DataStore/SharedPreferences) se conservan íntegros.
- **FR-009** — La release del rebrand incrementa `versionCode` y `versionName` respecto de la versión en producción.

## Criterios de aceptación

- **SC-001** *(medible)* — `grep -ri "storeflow" app/src/main/res/values*/strings.xml` devuelve 0 coincidencias en strings de usuario. Cubre FR-002.
- **SC-002** *(medible)* — Test instrumentado: `packageManager.getApplicationLabel(applicationInfo)` resuelve a `"Almacea"`. Cubre FR-001.
- **SC-003** *(medible)* — Test de UI (Compose) sobre splash, onboarding y Acerca de: ningún nodo de texto contiene el substring "StoreFlow" (case-insensitive). Cubre FR-002, FR-007.
- **SC-004** *(medible)* — Test unitario: `BuildConfig.APPLICATION_ID == "cl.storeflow.app"`. Invariante que falla si alguien cambia el package. Cubre FR-004.
- **SC-005** *(medible)* — Test de upgrade/migración: se precarga la BD con N registros usando la versión anterior, se instala la nueva sobre ella, y el conteo de registros (productos, movimientos) post-instalación es igual a N. Cubre FR-008.
- **SC-006** *(medible)* — Check de CI: `versionCode` de la release > `versionCode` actual en producción. Cubre FR-009.
- **SC-007** *(medible)* — Test instrumentado sobre el canal de notificaciones: `NotificationChannel.name` y el título de una notificación de prueba no contienen "StoreFlow" y el nombre visible es "Almacea". Cubre FR-006.
- **SC-008** *(manual pendiente)* — Verificar en Google Play Console que la ficha publicada muestra "Almacea" tras aprobación de Google. No automatizable desde el repo; queda como verificación manual post-publicación. Cubre FR-003.
- **SC-009** *(manual pendiente)* — Revisión visual del wordmark asset: no contiene el texto "StoreFlow". Si el asset es vector con texto seleccionable, se automatiza por grep; si es imagen rasterizada, es revisión manual. Cubre FR-005.

## Supuestos

- **S-1** — El rebrand alcanza solo la **app Android**. El dashboard web (`stockflow-web`) y el sitio oficial quedan fuera (scope explícito del usuario).
- **S-2** — Existe un único wordmark/logotipo textual; se actualiza su texto manteniendo tipografía y forma. El ícono de la app no se toca.
- **S-3** — El nombre de desarrollador en Play ("Robinson Alexis") no cambia.
- **S-4** — El cambio de nombre de ficha es un cambio de metadata estándar que Google aprueba sin re-review mayor.
- **S-5** *(a confirmar)* — No hay correos transaccionales ni plantillas (p. ej. vía Supabase) que contengan "StoreFlow". Si los hay, se tratan en un ítem aparte, no en esta spec.

## Fuera de alcance (no-objetivos)

- **NO** cambia el `applicationId`: `cl.storeflow.app` se mantiene (decisión cerrada; descarta migrar a `cl.almacea.app`).
- **NO** incluye rediseño de ícono ni nueva identidad visual; solo el wordmark textual.
- **NO** cubre el dashboard web ni el sitio oficial.
- **NO** cubre registro de dominio (`almacea.cl` / `almacea.app`) ni registro de marca en INAPI — son track legal/infra, no feature de la app.
- **NO** modifica el esquema de BD ni migra datos (el package no cambia; no hay migración por rebrand).
- **NO** cambia ninguna funcionalidad del producto.

## Aclaraciones

- **A-1 — Estrategia de package.** *Pregunta:* ¿mantener `cl.storeflow.app` o migrar a `cl.almacea.app`? *Resolución:* mantener `cl.storeflow.app`. Dado cero descargas, el string viejo solo sobrevive en la URL de Play (invisible al usuario) y se evita el riesgo de re-gatillar 20 testers / 14 días. → FR-004, no-objetivo de migración.
- **A-2 — Alcance de identidad visual.** *Pregunta:* ¿rebrand completo de identidad o solo textos? *Resolución:* solo wordmark + textos; el ícono se mantiene. → FR-005, S-2, no-objetivo de rediseño.
- **A-3 — Correos/backend (pendiente).** ¿Hay strings "StoreFlow" fuera de la app (plantillas de correo, mensajes de Supabase)? Sin confirmar → S-5. No bloquea esta spec, pero debe verificarse antes de dar el rebrand por total.

## Trazabilidad requisito → test

| Requisito | Criterio(s) / test |
|---|---|
| FR-001 | SC-002 |
| FR-002 | SC-001, SC-003 |
| FR-003 | SC-008 (manual) |
| FR-004 | SC-004 |
| FR-005 | SC-009 (grep si vector / manual si raster) |
| FR-006 | SC-007 |
| FR-007 | SC-003 |
| FR-008 | SC-005 |
| FR-009 | SC-006 |

> Un test de trazabilidad falla si algún FR queda sin criterio asociado. Todos los FR tienen cobertura; SC-008 y SC-009 están marcados como verificación manual (no automatizable desde el repo).
