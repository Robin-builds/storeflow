# Feature Specification: Almaceo como app nueva en Play (rebrand de StoreFlow)

**Feature Branch**: `feat/rebrand-almaceo` (por crear)

**Created**: 2026-12-09

**Status**: Borrador

**Input**: Spec "Almaceo como app nueva en Play" entregada por el dueño. Reemplaza la estrategia de `specs/003-rebrand-almacea/` (que mantenía `cl.storeflow.app`). Decisión vigente (ADR, rev. 2026-12-09): publicar como **app nueva** con `cl.almaceo.app` y retirar la ficha StoreFlow.

## Problema y usuario

La marca "StoreFlow" es inviable: existe fuera de Chile y fue registrada dentro de Chile. La app está en Play (`cl.storeflow.app`) con cero descargas reales. Se decide tomar toda la app, renombrarla a **Almaceo** y **publicarla como app nueva** con package limpio `cl.almaceo.app`, retirando la ficha StoreFlow. Esto implica un build firmado nuevo y una carga nueva a Play.

- **Usuario afectado:** el almacenero/pyme que instalará Almaceo, y el dueño expuesto al riesgo de marca.
- **Núcleo del problema:** eliminar todo rastro del nombre en conflicto —textos, identificador técnico y URL de Play—, aceptando empezar la ficha de cero (costo nulo por cero descargas).

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Encuentro e instalo "Almaceo" (Priority: P1)

Como usuario, busco la app en Play, la encuentro como "Almaceo", la instalo y en ningún lugar (ficha, launcher, pantallas, notificaciones) aparece "StoreFlow".

**Why this priority**: es la cara pública de la marca; sin esto el conflicto sigue visible.

**Independent Test**: instalar el build en un dispositivo limpio y recorrer splash, onboarding, Acerca de y una notificación de prueba; ningún texto contiene la marca vieja.

**Acceptance Scenarios**:

1. **Given** un dispositivo sin la app, **When** instalo el build de release, **Then** el nombre bajo el ícono es "Almaceo".
2. **Given** la app instalada, **When** recorro splash, onboarding y Acerca de, **Then** ningún texto contiene "StoreFlow" ni "StockFlow" y el nombre visible es "Almaceo".
3. **Given** la app instalada y con notificaciones implementadas, **When** llega una notificación (push o local), **Then** su título y el nombre del canal muestran "Almaceo".

---

### User Story 2 — Package limpio `cl.almaceo.app` (Priority: P1)

Como dueño, la app se publica con el identificador `cl.almaceo.app`, sin "storeflow" en el identificador ni en la URL de Play.

**Why this priority**: cierra el conflicto de marca también en la capa técnica y pública (URL).

**Independent Test**: inspeccionar el build generado; el identificador es `cl.almaceo.app`.

**Acceptance Scenarios**:

1. **Given** el build de release, **When** se lee su identificador, **Then** es exactamente `cl.almaceo.app`.
2. **Given** la ficha publicada, **When** se abre su URL, **Then** contiene `id=cl.almaceo.app` y no contiene "storeflow".

---

### User Story 3 — Retiro de la ficha StoreFlow (Priority: P2)

Como dueño, despublico la ficha `cl.storeflow.app` una vez que Almaceo está publicada, para que no coexistan dos apps.

**Why this priority**: evita confusión y duplicados, pero solo tiene sentido después de US-1/US-2.

**Independent Test**: en Play Console, la ficha `cl.storeflow.app` aparece "No publicada".

**Acceptance Scenarios**:

1. **Given** Almaceo publicada y visible, **When** despublico StoreFlow, **Then** su estado en Play Console es "No publicada".
2. **Given** Almaceo aún no publicada, **When** se evalúa retirar StoreFlow, **Then** no se despublica todavía (orden obligatorio: primero publicar, después retirar).

---

### User Story 4 — AAB firmado que Play acepta (Priority: P2)

Como usuario, instalo una app firmada y válida que Play aceptó.

**Why this priority**: sin firma válida no hay distribución; depende de definir la llave del app nuevo.

**Independent Test**: el AAB pasa la verificación de firma/bundle localmente; Play Console lo acepta al subirlo.

**Acceptance Scenarios**:

1. **Given** el AAB de release, **When** se verifica su firma, **Then** la verificación es exitosa con la llave del app nuevo (no la de StoreFlow).
2. **Given** el AAB verificado, **When** se sube a Play Console, **Then** se acepta sin errores de firma ni de identificador.

---

### User Story 5 — Rename de código completo (Priority: P3)

Como dev, el rename (identificador, label, strings, wordmark) es completo y coherente.

**Why this priority**: coherencia interna; no bloquea al usuario si lo visible ya está bien.

**Independent Test**: búsqueda de la marca vieja en los recursos de texto de la app devuelve 0.

**Acceptance Scenarios**:

1. **Given** el código fuente, **When** se buscan "storeflow"/"stockflow" en los textos de usuario, **Then** hay 0 coincidencias.

---

### Edge Cases

- **Marca intermedia "Almacea"**: la spec 003 ya reemplazó "StoreFlow" por "Almacea" en la app. Todo texto visible "Almacea" también debe pasar a "Almaceo"; si quedara, sería una tercera marca visible.
- **Test de identidad congelada existente**: hay un test vigente que exige el identificador `cl.storeflow.app` (introducido por la spec 003). Debe actualizarse para exigir `cl.almaceo.app`, no eliminarse.
- **Variante sandbox**: el build sandbox deriva su identificador del principal (sufijo `.sandbox`); pasa a `cl.almaceo.app.sandbox`, nunca debe quedar con "storeflow".
- **Servicios atados al identificador**: la configuración de notificaciones push (Firebase) está registrada para `cl.storeflow.app`. Con el identificador nuevo, sin registrar `cl.almaceo.app` (y su variante sandbox) el build falla o las push no llegan → bloquea FR-005.
- **Datos locales de StoreFlow**: un dispositivo con StoreFlow instalada puede tener ambas apps a la vez (packages distintos); Almaceo arranca vacía y sincroniza desde el servidor tras iniciar sesión. Es aceptable (S-4).
- **Closed testing**: si Play exige 20 testers / 14 días para el app nuevo, la publicación a producción se retrasa; StoreFlow no se despublica hasta que Almaceo esté en producción.
- **Identificador interno de código** (namespace / paquetes Kotlin `cl.storeflow.warehouse`): no es visible al usuario ni aparece en Play; ver S-7.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** — El `applicationId` del build es `cl.almaceo.app` (nuevo, permanente).
- **FR-002** — El `android:label` (launcher) es "Almaceo".
- **FR-003** — Ningún texto visible al usuario contiene "StoreFlow", "StockFlow" ni "Almacea"; la marca mostrada es "Almaceo". Única excepción: la URL del dashboard web (`storeflow-dashboard-bice.vercel.app`) en Configuración, hasta que el dashboard migre de dominio (fuera de alcance).
- **FR-004** — El wordmark/logotipo textual muestra "Almaceo" (el ícono/forma se mantiene).
- **FR-005** — Si la app muestra notificaciones (push o locales), su título y el nombre de su canal muestran "Almaceo". Hoy la app no tiene notificaciones: el requisito se cubre de forma preventiva.
- **FR-006** — El AAB de release está firmado (keystore/upload key del app nuevo o Play App Signing) y es aceptado por Play.
- **FR-007** — Existe una ficha nueva en Play llamada "Almaceo" con id `cl.almaceo.app`.
- **FR-008** — El primer release define `versionCode` y `versionName` del app nuevo (base: versionCode 1).
- **FR-009** — La ficha StoreFlow (`cl.storeflow.app`) queda despublicada tras publicar Almaceo.
- **FR-010** — La app nueva no depende de datos de la app vieja (packages distintos; sin migración de datos).

### Key Entities

- **Identidad de la app**: nombre visible ("Almaceo"), identificador (`cl.almaceo.app`), versión (versionCode/versionName), llave de firma. Una sola identidad vigente; la de StoreFlow queda retirada.
- **Ficha de Play**: nombre, identificador, estado de publicación (publicada / no publicada). Dos fichas transitoriamente: Almaceo (nueva) y StoreFlow (a retirar).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** *(medible)* — Test unitario: `BuildConfig.APPLICATION_ID == "cl.almaceo.app"`. Cubre FR-001.
- **SC-002** *(medible)* — `grep -ri "storeflow" app/src/main/res/values*/strings.xml` = 0, y el label resuelve a "Almaceo" (`getApplicationLabel`). Cubre FR-002, FR-003.
- **SC-003** *(medible)* — Test de UI (Compose) sobre splash, onboarding y Acerca de: ningún nodo contiene "StoreFlow"/"StockFlow" (case-insensitive); nombre visible "Almaceo". Cubre FR-003, FR-004.
- **SC-004** *(mixto)* — El AAB firmado pasa `apksigner verify` / validación de bundletool (automatable); su aceptación final la confirma Play Console (manual). Cubre FR-006.
- **SC-005** *(medible)* — `versionCode` definido en `build.gradle(.kts)` ≥ 1. Cubre FR-008.
- **SC-006** *(manual pendiente)* — En Play Console, la ficha publicada muestra "Almaceo" con id `cl.almaceo.app`. Cubre FR-007.
- **SC-007** *(manual pendiente)* — En Play Console, la ficha `cl.storeflow.app` queda en estado "No publicada". Cubre FR-009.
- **SC-008** *(medible, preventivo)* — El escaneo de literales de UI falla si algún texto contiene la marca vieja. Cuando exista un canal de notificaciones, se agrega un test instrumentado sobre `NotificationChannel.name` y el título de una notificación de prueba. Cubre FR-005.

## Assumptions

- **S-1 (reversión)** — Se publica como app nueva con `cl.almaceo.app`; la decisión previa de mantener `cl.storeflow.app` (spec 003, 07-12) queda revertida (ver ADR).
- **S-2 (riesgo de calendario, a verificar)** — Si la cuenta Play es personal post-2023, el app nuevo puede requerir **20 testers + 14 días de closed testing** antes de producción. Verificar en Play Console; puede agregar ~2 semanas.
- **S-3 (a definir)** — Se crea y resguarda una keystore/upload key nueva para el app nuevo (o Play App Signing). La keystore de StoreFlow no aplica.
- **S-4** — Cero descargas reales en StoreFlow → sin base de usuarios ni datos que migrar; la no-continuidad de datos entre packages es aceptable.
- **S-5** — Solo wordmark + textos; el ícono se mantiene.
- **S-6 (a confirmar)** — Correos/plantillas de backend (Supabase) con la marca se tratan en un ítem aparte.
- **S-7** — El namespace y los paquetes Kotlin internos (`cl.storeflow.warehouse`) no son visibles al usuario ni a Play; su renombre no es requisito de esta spec (US-5 cubre identificador, label, strings y wordmark).
- **S-8** — "Almaceo" reemplaza también a "Almacea" (marca intermedia de la spec 003) en todo texto visible.
- **S-9 (dependencia)** — Antes del build con el identificador nuevo, el proyecto Firebase debe tener registradas las apps `cl.almaceo.app` y `cl.almaceo.app.sandbox` con su configuración descargada; sin eso FR-005 no se cumple.

## Fuera de alcance (no-objetivos)

- **NO** mantiene `cl.storeflow.app`: se reemplaza por `cl.almaceo.app` (reversión de la decisión del 07-12).
- **NO** migra datos de la app vieja a la nueva (packages distintos; moot por cero descargas).
- **NO** rediseña ícono ni identidad visual; solo wordmark textual.
- **NO** cubre el sitio oficial ni el dashboard web (specs aparte).
- **NO** cambia el dominio del dashboard web; su URL, visible en Configuración, es la única excepción de FR-003.
- **NO** cubre registro de dominio ni de marca en INAPI (track legal/infra).

## Aclaraciones

- **A-1 — Estrategia de package.** *Resuelto 2026-12-09:* app nueva `cl.almaceo.app` (revierte "mantener cl.storeflow.app" del 07-12). Motivo: cero rastro del nombre en conflicto, identificador incluido.
- **A-2 — Firma.** Pendiente: definir/crear la keystore o Play App Signing del app nuevo. → S-3.
- **A-3 — Closed testing.** Pendiente: verificar si el app nuevo re-gatilla 20 testers / 14 días. → S-2.
- **A-4 — StoreFlow viejo.** Despublicar tras lanzar Almaceo. → FR-009.
- **A-5 — Correos/backend (pendiente).** ¿Hay "StoreFlow" en plantillas de Supabase? → S-6.

## Trazabilidad requisito → test

| Requisito | Criterio(s) / test |
|---|---|
| FR-001 | SC-001 |
| FR-002 | SC-002 |
| FR-003 | SC-002, SC-003 |
| FR-004 | SC-003 |
| FR-005 | SC-008 |
| FR-006 | SC-004 |
| FR-007 | SC-006 (manual) |
| FR-008 | SC-005 |
| FR-009 | SC-007 (manual) |
| FR-010 | — (invariante por diseño: package distinto; sin test — se garantiza por FR-001) |

> SC-006 y SC-007 son verificación manual en Play Console. FR-010 es un invariante estructural (no requiere test propio; se sigue de FR-001).
