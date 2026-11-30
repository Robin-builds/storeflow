package cl.storeflow.warehouse.constitucion

import cl.storeflow.warehouse.BuildConfig
import cl.storeflow.warehouse.data.local.AppDatabase
import cl.storeflow.warehouse.data.sync.PullWorker
import cl.storeflow.warehouse.data.sync.SyncWorker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Identificadores que el rebrand a Almacea NO cambia (specs/003-rebrand-almacea, contrato C-2).
 *
 * Si cambian, una actualización pierde los datos locales o duplica la sincronización
 * (FR-008), o Play trata la app como otra distinta (FR-004).
 */
class IdentidadCongeladaTest {

    private val raiz: File = listOf(File("."), File(".."))
        .first { File(it, "gradle/libs.versions.toml").isFile }

    /** Actualizar al publicar cada versión en Producción (mismo commit que .harness/ESTADO.md). */
    private val ULTIMO_VERSION_CODE_PRODUCCION = 5

    @Test
    fun `nombre de la base local no cambia`() {
        assertEquals("storeflow.db", AppDatabase.NOMBRE_DB)
    }

    @Test
    fun `archivo de DataStore no cambia`() {
        val modulo = File(raiz, "app/src/main/java/cl/storeflow/warehouse/di/AppModule.kt").readText()
        assertTrue(
            "El archivo DataStore debe seguir siendo storeflow_datastore",
            "preferencesDataStoreFile(\"storeflow_datastore\")" in modulo
        )
    }

    @Test
    fun `nombres de workers no cambian`() {
        assertEquals("storeflow_sync", SyncWorker.WORK_NAME)
        assertEquals("storeflow_pull", PullWorker.WORK_NAME)
    }

    @Test
    fun `applicationId no cambia`() {
        assertEquals("cl.storeflow.app", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun `versionCode supera al de Produccion`() {
        val gradle = File(raiz, "app/build.gradle.kts").readText()
        val versionCode = Regex("""versionCode\s*=\s*(\d+)""").find(gradle)!!.groupValues[1].toInt()
        assertTrue(
            "versionCode $versionCode debe ser > $ULTIMO_VERSION_CODE_PRODUCCION (último en Producción)",
            versionCode > ULTIMO_VERSION_CODE_PRODUCCION
        )
    }
}
