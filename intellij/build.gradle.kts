plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.24"
    id("org.jetbrains.intellij") version "1.17.4"
}

group = "com.arielinternational"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    // Gson ships inside the IntelliJ platform, but declare it explicitly so the
    // Kotlin compiler resolves it; it is provided at runtime by the platform.
    compileOnly("com.google.code.gson:gson:2.10.1")
}

// Target the IntelliJ platform that Android Studio is built on.
// Android Studio Koala (2024.1) is based on IntelliJ IDEA 2024.1.
intellij {
    version.set("2024.1")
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
        sinceBuild.set("233")
        // No untilBuild: the plugin uses no version-specific API, so it stays
        // compatible with future Android Studio / IntelliJ releases.
        untilBuild.set(provider { null })
    }
    // No signing/publishing config here — package with `buildPlugin`.
}
