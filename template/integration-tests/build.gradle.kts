// Real HTTP pipeline (MockMvc over the full Spring context) + real PostgreSQL (Testcontainers, needs Docker).
plugins { id("java-conventions") }

dependencies {
    testImplementation(project(":api"))
    testImplementation(project(":application"))
    testImplementation(project(":infrastructure"))
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc)
    testImplementation(libs.spring.boot.starter.oauth2.resource.server)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.starter.security.test)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.spring.boot.starter.jdbc)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.testcontainers.junit)
    testImplementation(libs.jackson.databind)
}
