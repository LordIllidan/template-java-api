// Application: use cases (features/<feature>/<UseCase>.java) and ports (interfaces). No Spring.
plugins {
    id("mutation-testing")
    `java-library`
}

dependencies { api(project(":domain")) }
