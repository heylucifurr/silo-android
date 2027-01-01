/*
 * WeFlix brand overlay for the generated translation catalog.
 *
 * The catalog under `android-shared/src/androidMain/res` (one `values…`
 * directory per shipped language, each holding a `strings_catalog.xml`) is
 * generated from the shared Silo translation platform and must stay
 * byte-identical to it: `scripts/check-translations` (CI) and
 * `CatalogSourceTest` both verify the committed files. This step therefore
 * copies the catalog into this module's build directory, replaces the brand
 * word in *values only*, and registers that copy as an app resource directory
 * — app resources override the library's, so the shipped text is branded while
 * the committed catalog stays untouched.
 *
 * Only the product name changes. Resource names and keys, `Silo-Server`, the
 * `X-Silo-*` request headers, URLs and the `SiloCast` protocol name are left
 * alone, so code that reads them keeps working.
 */
val weflixCatalogSource = rootProject.layout.projectDirectory.dir("android-shared/src/androidMain/res")
val weflixCatalogOutput = layout.buildDirectory.dir("weflix-branded-catalog")

// "Silo" as the product name: not SiloCast (protocol), not Silo-Server
// (project), not X-Silo-* (headers). Case-sensitive, so lowercase hostnames
// and `org.siloserver.silo` package text are never touched.
val weflixBrandWord = Regex("(?<!X-)Silo(?!Cast)(?!-Server)")

// The feature's shown name. Languages that translate it keep their own word.
val weflixPartyName = Regex("\\b[Ww]atch [Pp]art(y|ies)\\b")

val brandTranslationCatalog = tasks.register("brandTranslationCatalog") {
    group = "weflix"
    description = "Copies the generated translation catalog with the Silo brand word replaced by WeFlix."
    val source = weflixCatalogSource.asFile
    val output = weflixCatalogOutput.get().asFile
    inputs.files(fileTree(source) { include("values*/strings_catalog.xml") })
        .withPropertyName("generatedCatalogs")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(weflixCatalogOutput)
        .withPropertyName("brandedCatalogs")
    doLast {
        output.deleteRecursively()
        // Element text only: attribute values (resource names) are never rewritten.
        val textRegions = Regex(">([^<]*)<")
        source.listFiles { file -> file.isDirectory && file.name.startsWith("values") }
            .orEmpty()
            .forEach { localeDir ->
                val catalog = localeDir.resolve("strings_catalog.xml")
                if (!catalog.isFile) return@forEach
                val branded = textRegions.replace(catalog.readText()) { match ->
                    ">" + weflixBrandWord.replace(match.groupValues[1], "WeFlix")
                        .replace(weflixPartyName, "Weflix Part$1") + "<"
                }
                val target = output.resolve(localeDir.name)
                target.mkdirs()
                target.resolve("strings_catalog.xml").writeText(branded)
            }
    }
}

// Exposed to the applying app module, which registers it as a resource
// directory (the AGP type lives in the app build script, not here).
extra["weflixBrandedCatalog"] = weflixCatalogOutput

// Resource merging and compilation run after preBuild.
tasks.named("preBuild") { dependsOn(brandTranslationCatalog) }