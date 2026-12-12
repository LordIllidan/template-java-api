// Api: HTTP endpoints (features/<feature>/), request/response contracts, hosting (security, errors, OpenAPI).
plugins { id("spring-boot-app") }

dependencies {
    implementation(project(":application"))
    implementation(project(":infrastructure"))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.oauth2.resource.server)
    implementation(libs.spring.boot.starter.opentelemetry)
    implementation(libs.springdoc.webmvc.api)
}

tasks.bootJar { archiveFileName = "app.jar" }
