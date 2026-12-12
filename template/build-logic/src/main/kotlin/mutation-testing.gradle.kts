// Mutation testing (`just mutation`, weekly in CI): do the unit tests catch real bugs?
plugins {
    id("java-conventions")
    id("info.solidsoft.pitest")
}

val libs = the<VersionCatalogsExtension>().named("libs")

pitest {
    junit5PluginVersion = libs.findVersion("pitest-junit5").get().requiredVersion
    targetClasses = setOf("${providers.gradleProperty("basePackage").get()}.*")
    mutators = setOf("STRONGER")
    timestampedReports = false
    outputFormats = setOf("HTML", "XML")
}
