plugins {
    id("com.gradleup.shadow")
    id("java-plugin")
}

tasks {
    shadowJar {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE

        archiveClassifier.set("")

        mergeServiceFiles()

        exclude("META-INF/**")
    }
}