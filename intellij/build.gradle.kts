plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.24"
    id("org.jetbrains.intellij") version "1.17.4"
}

group = "com.arielinternational"
version = "0.1.1"

repositories {
    mavenCentral()
}

dependencies {
    // Gson ships inside the IntelliJ platform, but declare it explicitly so the
    // Kotlin compiler resolves it; it is provided at runtime by the platform.
    compileOnly("com.google.code.gson:gson:2.10.1")
}

// Compile against the LOWEST platform we support (build 233 = 2023.3), never the
// newest. The platform API only gains methods going up, so bytecode built against
// 233 resolves on 233, 241, 242, ... everything above. Building against 2024.1
// while advertising sinceBuild=233 was the cause of the NoSuchMethodError crash
// (ServicesKt.serviceNotFoundError, emitted by the service<>() accessor, changed
// signature between 233 and 241). Keep this in lock-step with sinceBuild below.
intellij {
    version.set("2023.3")
    type.set("IC") // build against IntelliJ Community; the plugin loads in Android Studio too
    plugins.set(listOf())
}

// Target Java 17 bytecode (IntelliJ 2024.1 baseline) without pinning a toolchain,
// so the build runs on whatever JDK 17+ is present (e.g. the JDK 21 on this box).
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks {
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        kotlinOptions.jvmTarget = "17"
    }
    // Bundle the repo's MIT LICENSE into the plugin jar so the license text
    // travels with the distributed software (MIT requirement). Single source of
    // truth — the root LICENSE — rather than a duplicated copy.
    processResources {
        from("../LICENSE") { into("META-INF") }
    }
    patchPluginXml {
        // Floor build (233 = 2023.3). Matches the compile target above so the
        // bytecode never references a method newer than what sinceBuild promises.
        sinceBuild.set("233")
        // No untilBuild: the plugin depends only on com.intellij.modules.platform
        // and uses only ancient, stable extension points (postStartupActivity,
        // projectConfigurable), so it stays forward-compatible. The Plugin Verifier
        // (runPluginVerifier) is what proves this, not assumption.
        untilBuild.set(provider { null })
    }

    // Compatibility gate: run JetBrains' official binary-compatibility checker
    // against a spread of IDEs spanning the whole supported range, including
    // Android Studio (the primary target). A failure here means a NoSuchMethodError
    // is waiting for some user — block the release before it ships, not after.
    //   ./gradlew runPluginVerifier
    runPluginVerifier {
        ideVersions.set(listOf(
            "IC-2023.3",   // floor (sinceBuild)
            "IC-2024.1",
            "IC-2024.3",   // recent
            "AI-2023.3.1.18" // Android Studio Iguana — the real deployment target
        ))
    }
    // No signing/publishing config here — package with `buildPlugin`.
}
