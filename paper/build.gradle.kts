plugins {
    `paper-plugin`
}

project.group = "${rootProject.group}"

repositories {
    maven("https://repo.momirealms.net/releases/")

    maven("https://repo.hibiscusmc.com/releases/")

    maven("https://repo.nexomc.com/releases/")

    maven("https://repo.oraxen.com/releases/")

    maven("https://maven.devs.beer/")
}

dependencies {
    compileOnly(project(":common"))

    implementation(libs.fusion.paper)
    implementation(libs.triumph.cmds)
    implementation(libs.metrics)

    compileOnly(libs.bundles.shared)
}