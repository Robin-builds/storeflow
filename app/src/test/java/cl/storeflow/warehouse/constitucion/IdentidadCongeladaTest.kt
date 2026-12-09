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
 * Identidad de la app Almaceo (specs/004-rebrand-almaceo, contrato C-2).
 *
 * El applicationId define la ficha de Play (FR-001). Los nombres de almacenamiento se fijan
 * para que las actualizaciones futuras no pierdan datos locales ni dupliquen la sincronización.
 */
class IdentidadCongeladaTest {

    private val raiz: File = listOf(File("."), File(".."))
        .first { File(it, "gradle/libs.versions.toml").isFile }

    /**
     * Almaceo aún sin versiones en Producción; actualizar al publicar
     * (mismo commit que .harness/ESTADO.md).
     */
    private val ULTIMO_VERSION_CODE_PRODUCCION = 0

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
        assertEquals("cl.almaceo.app", BuildConfig.APPLICATION_ID)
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
