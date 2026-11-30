package cl.storeflow.warehouse.constitucion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Rebrand StoreFlow → Almacea (specs/003-rebrand-almacea, contrato C-1).
 *
 * Ningún texto que ve el usuario dice "StoreFlow". Los identificadores internos (paquetes,
 * clases, nombres de archivo de datos) no se revisan acá: ver IdentidadCongeladaTest.
 */
class MarcaAlmaceaTest {

    private val raiz: File = listOf(File("."), File(".."))
        .first { File(it, "gradle/libs.versions.toml").isFile }

    private val marcaVieja = Regex("""store\s*flow""", RegexOption.IGNORE_CASE)

    /** Literal permitido → motivo. Agregar una excepción exige escribir su motivo. */
    private val excepciones = mapOf(
        "https://storeflow-dashboard-bice.vercel.app" to
            "Dashboard web fuera de alcance (spec S-1); quitar cuando migre de dominio",
        "StoreFlowColoresExtendidos no proporcionados. Envolver en StoreFlowTheme." to
            "Error de programación; nunca se muestra al usuario"
    )

    /** Wordmark bicolor armado con dos literales ("STORE" + "FLOW"): el regex no lo ve entero. */
    private fun esMitadDeMarca(literal: String) =
        literal.trim().equals("store", ignoreCase = true) || literal.trim().equals("flow", ignoreCase = true)

    private fun literales(archivo: File): List<String> =
        archivo.readLines()
            .filterNot { it.trimStart().startsWith("//") || it.trimStart().startsWith("*") || it.trimStart().startsWith("/*") }
            .flatMap { linea -> Regex(""""((?:[^"\\]|\\.)*)"""").findAll(linea).map { it.groupValues[1] } }

    private fun stringsXml(): List<File> =
        File(raiz, "app/src/main/res").listFiles { f -> f.name.startsWith("values") }!!
            .flatMap { d -> d.listFiles { f -> f.name.startsWith("strings") }.orEmpty().toList() }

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
        val hallazgos = stringsXml().flatMap { archivo ->
            Regex("<string[^>]*>(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
                .findAll(archivo.readText())
                .map { it.groupValues[1] }
                .filter { marcaVieja.containsMatchIn(it) }
                .map { "${archivo.name}: $it" }
                .toList()
        }
        assertEquals(emptyList<String>(), hallazgos)
    }

    @Test
    fun `nombre de la app es Almacea`() {
        val strings = File(raiz, "app/src/main/res/values/strings.xml").readText()
        val appName = Regex("""<string name="app_name">(.*?)</string>""").find(strings)?.groupValues?.get(1)
        assertEquals("Almacea", appName)

        val manifiesto = File(raiz, "app/src/main/AndroidManifest.xml").readText()
        val labels = Regex("""android:label="@string/app_name"""").findAll(manifiesto).count()
        assertTrue("El manifest debe usar @string/app_name en <application> y en la activity launcher", labels >= 2)
    }

    @Test
    fun `wordmark del login es Almacea`() {
        val login = File(ui, "auth/LoginScreen.kt")
        assertTrue("LoginScreen no muestra el wordmark \"Almacea\"", "Almacea" in literales(login))
    }
}
