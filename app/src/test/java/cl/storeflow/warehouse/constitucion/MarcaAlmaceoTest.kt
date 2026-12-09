package cl.storeflow.warehouse.constitucion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Rebrand → Almaceo (specs/004-rebrand-almaceo, contrato C-1).
 *
 * Ningún texto que ve el usuario dice "StoreFlow", "StockFlow" ni "Almacea". Los identificadores
 * internos (paquetes, clases, nombres de archivo de datos) no se revisan acá: ver
 * IdentidadCongeladaTest.
 */
class MarcaAlmaceoTest {

    private val raiz: File = listOf(File("."), File(".."))
        .first { File(it, "gradle/libs.versions.toml").isFile }

    private val marcaVieja = Regex("""store\s*flow|stock\s*flow|almacea""", RegexOption.IGNORE_CASE)

    /** Literal permitido → motivo. Agregar una excepción exige escribir su motivo. */
    private val excepciones = mapOf(
        "https://storeflow-dashboard-bice.vercel.app" to
            "Dashboard web fuera de alcance (spec 004, FR-003); quitar cuando migre el dominio",
        "StoreFlowColoresExtendidos no proporcionados. Envolver en StoreFlowTheme." to
            "Error de programación; nunca se muestra al usuario"
    )

    /** Mitades de wordmarks bicolor viejos ("STORE" + "FLOW", "ALMA" + "CEA"): el regex no las ve enteras. */
    private fun esMitadDeMarca(literal: String) =
        literal.trim().lowercase() in setOf("store", "flow", "cea")

    private fun literales(archivo: File): List<String> =
        archivo.readLines()
            .filterNot { it.trimStart().startsWith("//") || it.trimStart().startsWith("*") || it.trimStart().startsWith("/*") }
            .flatMap { linea -> Regex(""""((?:[^"\\]|\\.)*)"""").findAll(linea).map { it.groupValues[1] } }

    /** `strings*.xml` de todos los source sets (`main`, `sandbox`, …). */
    private fun stringsXml(): List<File> =
        File(raiz, "app/src").listFiles { f -> f.isDirectory }!!
            .mapNotNull { sourceSet -> File(sourceSet, "res").takeIf { it.isDirectory } }
            .flatMap { res -> res.listFiles { f -> f.name.startsWith("values") }.orEmpty().toList() }
            .flatMap { d -> d.listFiles { f -> f.name.startsWith("strings") }.orEmpty().toList() }

    private fun appName(archivo: File): String? =
        Regex("""<string name="app_name">(.*?)</string>""").find(archivo.readText())?.groupValues?.get(1)

    private val ui get() = File(raiz, "app/src/main/java/cl/storeflow/warehouse/ui")

    @Test
    fun `sin marca vieja en los textos de UI`() {
        val hallazgos = ui.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { archivo ->
                literales(archivo)
                    .filter { (marcaVieja.containsMatchIn(it) || esMitadDeMarca(it)) && it !in excepciones }
                    .map { "${archivo.name}: $it" }
            }
            .toList()
        assertEquals(emptyList<String>(), hallazgos)
    }

    @Test
    fun `sin marca vieja en los recursos de texto`() {
        val archivos = stringsXml()
        assertTrue("No se encontraron strings.xml", archivos.isNotEmpty())
        val hallazgos = archivos.flatMap { archivo ->
            Regex("<string[^>]*>(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
                .findAll(archivo.readText())
                .map { it.groupValues[1] }
                .filter { marcaVieja.containsMatchIn(it) }
                .map { "${archivo.path}: $it" }
                .toList()
        }
        assertEquals(emptyList<String>(), hallazgos)
    }

    @Test
    fun `nombre de la app es Almaceo`() {
        assertEquals("Almaceo", appName(File(raiz, "app/src/main/res/values/strings.xml")))

        val manifiesto = File(raiz, "app/src/main/AndroidManifest.xml").readText()
        val labels = Regex("""android:label="@string/app_name"""").findAll(manifiesto).count()
        assertTrue("El manifest debe usar @string/app_name en <application> y en la activity launcher", labels >= 2)
    }

    @Test
    fun `nombre del sandbox es Almaceo Sandbox`() {
        assertEquals("Almaceo Sandbox", appName(File(raiz, "app/src/sandbox/res/values/strings.xml")))
    }

    @Test
    fun `wordmark del login es Almaceo`() {
        val login = File(ui, "auth/LoginScreen.kt")
        assertTrue("LoginScreen no muestra el wordmark \"Almaceo\"", "Almaceo" in literales(login))
    }

    @Test
    fun `wordmarks del Dashboard son Almaceo`() {
        val dashboard = literales(File(ui, "dashboard/DashboardScreen.kt"))
        listOf("ALMACEO", "ALMA", "CEO").forEach {
            assertTrue("DashboardScreen no contiene el literal \"$it\"", it in dashboard)
        }
    }
}
