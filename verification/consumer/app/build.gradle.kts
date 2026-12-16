plugins {
    id("com.android.application") version "8.9.1"
    id("org.jetbrains.kotlin.android") version "2.1.20"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.20"
}

val oneComposeCoord = providers.gradleProperty("onecompose.coordinate")
    .getOrElse("io.github.fun7772ei:onecompose:1.3.0-SNAPSHOT")

android {
    namespace = "io.github.fun7772ei.onecompose.consumer"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.fun7772ei.onecompose.consumer"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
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
}

dependencies {
    implementation(oneComposeCoord)
    implementation("androidx.activity:activity-compose:1.10.1")
}
