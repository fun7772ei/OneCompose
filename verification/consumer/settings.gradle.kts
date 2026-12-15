pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    val repoUri = providers.gradleProperty("onecompose.repository")
        .getOrElse("../../build/repository")
    val pomOnly = providers.gradleProperty("onecompose.pomOnly").orNull == "true"

    repositories {
        maven {
            url = uri(repoUri)
            if (pomOnly) {
                metadataSources {
                    mavenPom()
                    artifact()
                }
            }
            content {
                includeGroup("io.github.fun7772ei")
                includeGroup("com.github.fun7772ei")
            }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "OneComposeConsumer"
include(":app")
