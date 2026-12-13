// Build rules for EVERY module: the deterministic guardrails for agents and humans.
// javac lint warnings are errors, Error Prone + NullAway run in every compile, Spotless owns formatting.
// Do not weaken them here; fix the code (or ask a human if a rule is wrong).
import net.ltgt.gradle.errorprone.errorprone

plugins {
    java
    jacoco
    id("net.ltgt.errorprone")
    id("com.diffplug.spotless")
}

val libs = the<VersionCatalogsExtension>().named("libs")
fun lib(alias: String) = libs.findLibrary(alias).get()

java { toolchain { languageVersion = JavaLanguageVersion.of(25) } }

dependencies {
    val bom = platform(lib("spring-boot-bom"))
    implementation(bom)
    testImplementation(bom)
    errorprone(lib("errorprone-core"))
    errorprone(lib("nullaway"))
    compileOnly(lib("jspecify"))
    testCompileOnly(lib("jspecify"))
    testImplementation(lib("junit-jupiter"))
    testImplementation(lib("assertj"))
    testRuntimeOnly(lib("junit-launcher"))
}

// Reproducible dependency graph: lock files are committed, CI fails on drift (osv-scanner reads them).
dependencyLocking { lockAllConfigurations() }

// After a dependency change: `sh gradlew resolveAndLockAll --write-locks` rewrites gradle.lockfile in every module.
tasks.register("resolveAndLockAll") {
    notCompatibleWithConfigurationCache("Resolves all configurations at execution time")
    doFirst { require(gradle.startParameter.isWriteDependencyLocks) { "Run with --write-locks" } }
    doLast { configurations.filter { it.isCanBeResolved }.forEach { it.resolve() } }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing,-serial", "-Werror", "-parameters"))
    options.errorprone {
        disableWarningsInGeneratedCode = true
        allErrorsAsWarnings = false
        // Null safety: everything in the base package is non-null unless annotated @Nullable (JSpecify).
        option("NullAway:AnnotatedPackages", providers.gradleProperty("basePackage").get())
        if (name.contains("Test")) {
            disable("NullAway")
        } else {
            error("NullAway")
        }
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // `just test-files` filters by class name across all modules; modules without a match are fine.
    filter { isFailOnNoMatchingTests = false }
    // Same time zone and locale everywhere: tests must not depend on the machine.
    systemProperty("user.timezone", "UTC")
    jvmArgs("-Duser.language=en", "-XX:+EnableDynamicAgentLoading")
    testLogging { events("failed"); exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
}

spotless {
    java {
        target("src/**/*.java")
        palantirJavaFormat(libs.findVersion("palantir-java-format").get().requiredVersion)
        // Own packages first (static, then normal), then everything else: stable for any base package.
        val basePackage = providers.gradleProperty("basePackage").get()
        importOrder("\\#$basePackage", "\\#", basePackage, "")
        removeUnusedImports()
        formatAnnotations()
        trimTrailingWhitespace()
        endWithNewline()
    }
}
