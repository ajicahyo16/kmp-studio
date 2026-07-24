plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
    application
}

group = "studio.mcp"
version = "1.0.0"

application {
    mainClass.set("studio.mcp.MainKt")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    
    // MCP SDK - official Kotlin implementation
    implementation("io.modelcontextprotocol:kotlin-sdk-server:0.7.0")
    
    // Okio for stdio transport
    implementation("com.squareup.okio:okio:3.9.0")
    
    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}

tasks.test {
    useJUnitPlatform()
    dependsOn(tasks.installDist)
    systemProperty(
        "studio.mcp.executable",
        layout.buildDirectory.file("install/ui-studio-mcp/bin/ui-studio-mcp").get().asFile.absolutePath,
    )
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "studio.mcp.MainKt"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}
