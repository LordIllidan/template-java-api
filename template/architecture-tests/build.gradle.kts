// Architecture, convention and API-standard tests. No Docker: the OpenAPI document is generated from a
// Spring context without a database (docs/api/openapi.json, the committed contract).
plugins { id("java-conventions") }

dependencies {
    testImplementation(project(":api"))
    testImplementation(project(":application"))
    testImplementation(project(":infrastructure"))
    testImplementation(libs.archunit)
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc)
    testImplementation(libs.spring.boot.starter.oauth2.resource.server)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.starter.security.test)
    testImplementation(libs.jackson.databind)
}

tasks.test {
    // Tests read repository files (docs/api, test sources): run from the repository root.
    workingDir = rootDir
}
