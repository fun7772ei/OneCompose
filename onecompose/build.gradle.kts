plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

val isJitPack = providers.environmentVariable("JITPACK").orNull == "true"
fun jitPackCoordinate(name: String): String = providers.environmentVariable(name).orNull
    ?.takeIf { it.isNotBlank() }
    ?: throw GradleException("JitPack must supply $name")

group = if (isJitPack) jitPackCoordinate("GROUP") else "io.github.fun7772ei"
version = if (isJitPack) jitPackCoordinate("VERSION") else "1.3.0-SNAPSHOT"
val publishedArtifactId = if (isJitPack) jitPackCoordinate("ARTIFACT") else "onecompose"

android {
    namespace = "io.github.fun7772ei.onecompose"
    compileSdk = 36
    resourcePrefix = "one_"

    defaultConfig {
        minSdk = 31
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.animation)
    api(libs.androidx.compose.material3)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui.tooling.preview)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}

publishing {
    repositories {
        maven {
            name = "OneComposeLocal"
            url = rootProject.layout.buildDirectory.dir("repository").get().asFile.toURI()
        }
    }
    publications {
        register<MavenPublication>("release") {
            artifactId = publishedArtifactId
            afterEvaluate {
                from(components["release"])
            }
            pom {
                name.set("OneCompose")
                description.set("A high-craft, state-hoisted Jetpack Compose UI library inspired by One UI 9.")
                url.set("https://github.com/fun7772ei/OneCompose")
                scm {
                    url.set("https://github.com/fun7772ei/OneCompose")
                    connection.set("scm:git:https://github.com/fun7772ei/OneCompose.git")
                }
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/license/mit/")
                        distribution.set("repo")
                    }
                }
            }
        }
    }
}
