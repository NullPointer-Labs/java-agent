plugins {
    id("java")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.jar {
    archiveFileName = "agent.jar"
    manifest {
        attributes("Premain-Class" to "agent.Agent")
    }
}