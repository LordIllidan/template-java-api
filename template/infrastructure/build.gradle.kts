// Infrastructure: adapters for Application ports (JDBC + PostgreSQL, outbox, external clients).
plugins {
    id("java-conventions")
    `java-library`
}

dependencies {
    implementation(project(":application"))
    implementation(libs.spring.boot.starter.jdbc)
    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.jackson.databind)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)
}
