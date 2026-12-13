plugins {
    id("java")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.ow2.asm:asm:9.11.1")
    implementation("net.bytebuddy:byte-buddy:1.18.17")
    compileOnly("org.apache.tomcat.embed:tomcat-embed-core:11.0.27") {
        isTransitive = false
    }
}

tasks.jar {
    archiveFileName = "agent.jar"
    manifest {
        attributes("Premain-Class" to "agent.Agent")
        attributes("Agent-Class" to "agent.Agent")
        attributes("Can-Retransform-Classes" to "true")
    }
    from(configurations.runtimeClasspath.map { classpath -> classpath.map { zipTree(it) } })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude("module-info.class")
}