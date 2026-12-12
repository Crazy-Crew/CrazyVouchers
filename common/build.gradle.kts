plugins {
    `shadow-plugin`
}

project.group = "${rootProject.group}"

dependencies {
    api(libs.bundles.databases) {
        exclude("org.checkerframework")
        exclude("org.slf4j")
    }
    api(libs.bundles.tinylog)

    compileOnlyApi(project(":api"))
    compileOnly(libs.gson)
}