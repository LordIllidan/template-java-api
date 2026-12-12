// Merged JaCoCo coverage of unit + integration + architecture tests, with thresholds.
// Raise the thresholds as the code grows; never lower them (add tests instead).
plugins {
    base
    id("jacoco-report-aggregation")
}

dependencies {
    jacocoAggregation(platform(libs.spring.boot.bom))
    listOf("domain", "application", "infrastructure", "api", "integration-tests", "architecture-tests").forEach {
        jacocoAggregation(project(":$it"))
    }
}

reporting { reports { create<JacocoCoverageReport>("coverageReport") { testSuiteName = "test" } } }

tasks.register("coverageCheck") {
    description = "Fails when merged line/branch coverage is below the thresholds."
    val minLine = 0.80
    val minBranch = 0.75
    dependsOn("coverageReport")
    val xml = layout.buildDirectory.file("reports/jacoco/coverageReport/coverageReport.xml")
    inputs.file(xml)
    doLast {
        val text = xml.get().asFile.readText()
        // The report-level counters are the last ones in the file.
        fun ratio(type: String): Double {
            val match = Regex("""<counter type="$type" missed="(\d+)" covered="(\d+)"/>""").findAll(text).last()
            val (missed, covered) = match.destructured
            return covered.toDouble() / (missed.toDouble() + covered.toDouble())
        }
        val line = ratio("LINE")
        val branch = ratio("BRANCH")
        println("line coverage %.1f%% (min %.0f%%), branch coverage %.1f%% (min %.0f%%)".format(line * 100, minLine * 100, branch * 100, minBranch * 100))
        check(line >= minLine && branch >= minBranch) {
            "Coverage below threshold: add tests for the uncovered code (coverage/build/reports/jacoco/coverageReport/html)."
        }
    }
}
