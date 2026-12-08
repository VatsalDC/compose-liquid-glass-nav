plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("maven-publish")
    id("signing")
}

group = providers.gradleProperty("GROUP").get()
version = providers.gradleProperty("VERSION_NAME").get()

android {
    namespace = "io.github.vatsaldc.liquidglass"
    compileSdk = 37

    defaultConfig {
        // Android 8.0. The floating bar falls back to its painted material
        // below Android 13, where Haze's glass renderer has no RuntimeShader.
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // Compose 1.12.2 is the baseline Haze 2.2.0 is built against.
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)

    // Compose types (ImageVector, Color, Modifier) are part of the public API.
    api("androidx.compose.ui:ui")
    api("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    // The liquid-glass material itself. Keep all three on one version.
    implementation("dev.chrisbanes.haze:haze:2.2.0")
    implementation("dev.chrisbanes.haze:haze-blur:2.2.0")
    implementation("dev.chrisbanes.haze:haze-glass:2.2.0")

    testImplementation("junit:junit:4.13.2")

    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.compose.material:material-icons-core")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                artifactId = "liquid-glass-nav"

                pom {
                    name.set("Liquid Glass Nav")
                    description.set(
                        "Liquid-glass bottom navigation bars for Jetpack Compose: " +
                            "a floating capsule with a refractive bubble, plus a " +
                            "full-width native-style bar.",
                    )
                    url.set("https://github.com/VatsalDC/compose-liquid-glass-nav")
                    licenses {
                        license {
                            name.set("The Apache License, Version 2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                    developers {
                        developer {
                            id.set("VatsalDC")
                            name.set("Vatsal")
                        }
                    }
                    scm {
                        connection.set("scm:git:git://github.com/VatsalDC/compose-liquid-glass-nav.git")
                        developerConnection.set("scm:git:ssh://github.com/VatsalDC/compose-liquid-glass-nav.git")
                        url.set("https://github.com/VatsalDC/compose-liquid-glass-nav")
                    }
                }
            }
        }
        repositories {
            // Offline-friendly: `./gradlew :library:publishReleasePublicationToLocalRepository`
            // writes a full Maven repository into library/build/repo.
            maven {
                name = "local"
                url = uri(layout.buildDirectory.dir("repo"))
            }

            // Central Portal staging endpoint. Release builds in CI supply the
            // credentials through the environment; nothing is needed locally.
            maven {
                name = "mavenCentral"
                url = uri("https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/")
                credentials {
                    username = providers.gradleProperty("mavenCentralUsername").orNull
                        ?: System.getenv("MAVEN_CENTRAL_USERNAME")
                    password = providers.gradleProperty("mavenCentralPassword").orNull
                        ?: System.getenv("MAVEN_CENTRAL_PASSWORD")
                }
            }
        }
    }

    // Signing is opt-in: a local `publishToMavenLocal` works without a key, and
    // a CI release signs every artifact when the key is present.
    signing {
        val key = providers.gradleProperty("signingInMemoryKey").orNull
            ?: System.getenv("SIGNING_KEY")
        val password = providers.gradleProperty("signingInMemoryPassword").orNull
            ?: System.getenv("SIGNING_PASSWORD")

        if (key != null && password != null) {
            useInMemoryPgpKeys(key, password)
            sign(publishing.publications)
        }
    }
}
