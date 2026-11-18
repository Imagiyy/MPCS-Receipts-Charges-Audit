plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

application {
    mainClass.set("com.audit.rcgenerator.desktop.MainKt")
}

sourceSets {
    main {
        kotlin {
            srcDirs(
                "../app/src/main/java",
                "src/main/kotlin"
            )
            include("com/audit/rcgenerator/domain/**")
            include("com/audit/rcgenerator/desktop/**")
        }
        resources {
            srcDirs(
                "../app/src/main/assets",
                "src/main/resources"
            )
        }
    }
}

val launch4jTools: Configuration = configurations.create("launch4jTools")

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.coroutines.core)

    // FlatLaf - Windows 11 Look & Feel for Swing
    implementation("com.formdev:flatlaf:3.5.4")
    implementation("com.formdev:flatlaf-extras:3.5.4")

    // PDFBox for pure JVM PDF generation
    implementation("org.apache.pdfbox:pdfbox:2.0.31")

    // Launch4j cross-compiler dependencies for generating Windows .exe
    launch4jTools("net.sf.launch4j:launch4j:3.50:core")
    launch4jTools("net.sf.launch4j:launch4j:3.50:workdir-linux64")
    launch4jTools("com.thoughtworks.xstream:xstream:1.4.20")

    // Testing
    testImplementation(libs.junit5)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
}

// Create standalone runnable Fat JAR
tasks.register<Jar>("fatJar") {
    archiveBaseName.set("RCGenerator-standalone")
    archiveClassifier.set("")
    archiveVersion.set("1.0.0")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes["Main-Class"] = "com.audit.rcgenerator.desktop.MainKt"
    }

    from(sourceSets.main.get().output)

    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get().filter { it.name.endsWith("jar") }.map { zipTree(it) }
    })
}

// Cross-compile standalone Windows PE executable (RCGenerator.exe)
tasks.register("createExe") {
    dependsOn("fatJar")
    description = "Generates standalone Windows PE executable RCGenerator.exe using Launch4j"
    group = "distribution"

    val outDir = layout.buildDirectory.dir("launch4j").get().asFile
    val workDir = layout.buildDirectory.dir("launch4j-workdir").get().asFile
    val jarFile = layout.buildDirectory.file("libs/RCGenerator-standalone-1.0.0.jar").get().asFile
    val exeFile = File(outDir, "RCGenerator.exe")

    inputs.file(jarFile)
    outputs.file(exeFile)

    doLast {
        if (!outDir.exists()) outDir.mkdirs()
        if (!workDir.exists()) workDir.mkdirs()

        val workdirJar = launch4jTools.files.first { it.name.contains("workdir-linux64") }
        val coreJar = launch4jTools.files.first { it.name.contains("launch4j-3.50-core") }
        val xstreamJar = launch4jTools.files.first { it.name.contains("xstream") }

        copy {
            from(zipTree(workdirJar))
            into(workDir)
        }

        val l4jBase = File(workDir, "launch4j-3.50-workdir-linux64")
        val binDir = File(l4jBase, "bin")
        binDir.listFiles()?.forEach { it.setExecutable(true, false) }

        val libDir = File(l4jBase, "lib").apply { if (!exists()) mkdirs() }
        copy {
            from(coreJar)
            into(l4jBase)
            rename { "launch4j.jar" }
        }
        copy {
            from(xstreamJar)
            into(libDir)
        }

        val configFile = File(workDir, "launch4j-config.xml")
        val safeJarPath = jarFile.absolutePath.replace("&", "&amp;")
        val safeExePath = exeFile.absolutePath.replace("&", "&amp;")

        configFile.writeText(
            """
            <launch4jConfig>
              <headerType>gui</headerType>
              <outfile>$safeExePath</outfile>
              <jar>$safeJarPath</jar>
              <dontWrapJar>false</dontWrapJar>
              <errTitle>R&amp;C Generator</errTitle>
              <downloadUrl>https://adoptium.net</downloadUrl>
              <stayAlive>false</stayAlive>
              <restartOnCrash>false</restartOnCrash>
              <classPath>
                <mainClass>com.audit.rcgenerator.desktop.MainKt</mainClass>
              </classPath>
              <jre>
                <minVersion>17</minVersion>
                <jdkPreference>preferJre</jdkPreference>
                <runtimeBits>64/32</runtimeBits>
              </jre>
              <versionInfo>
                <fileVersion>1.0.0.0</fileVersion>
                <txtFileVersion>1.0.0</txtFileVersion>
                <fileDescription>Receipts &amp; Charges Audit Statement Generator</fileDescription>
                <copyright>Department of Cooperative Audit</copyright>
                <productVersion>1.0.0.0</productVersion>
                <txtProductVersion>1.0.0</txtProductVersion>
                <productName>R&amp;C Generator</productName>
                <companyName>Cooperative Audit</companyName>
                <internalName>RCGenerator</internalName>
                <originalFilename>RCGenerator.exe</originalFilename>
              </versionInfo>
            </launch4jConfig>
            """.trimIndent()
        )

        val javaExe = System.getProperty("java.home") + "/bin/java"
        val process = ProcessBuilder(
            javaExe,
            "-Dlaunch4j.dir=${l4jBase.absolutePath}",
            "-cp",
            "launch4j.jar:lib/*",
            "net.sf.launch4j.Main",
            configFile.absolutePath
        )
            .directory(l4jBase)
            .redirectErrorStream(true)
            .start()

        val output = process.inputStream.bufferedReader().readText()
        val exitCode = process.waitFor()
        if (exitCode != 0 || !exeFile.exists()) {
            throw GradleException("Launch4j execution failed (code $exitCode):\n$output")
        }
        println("Launch4j successfully generated: ${exeFile.absolutePath} (${exeFile.length() / (1024 * 1024)} MB)")
    }
}

// Windows distribution zip task
tasks.register<Zip>("packageDistribution") {
    dependsOn("createExe")
    archiveBaseName.set("RCGenerator-Windows")
    archiveVersion.set("1.0.0")
    destinationDirectory.set(layout.buildDirectory.dir("distributions"))

    from(layout.buildDirectory.dir("launch4j")) {
        include("RCGenerator.exe")
    }
    from("scripts") {
        include("RCGenerator.bat")
        include("README.txt")
    }
}
