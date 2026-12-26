plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val betaSigning = listOf(
    "TRAVEL_PLANNER_BETA_KEYSTORE",
    "TRAVEL_PLANNER_BETA_STORE_PASSWORD",
    "TRAVEL_PLANNER_BETA_KEY_ALIAS",
    "TRAVEL_PLANNER_BETA_KEY_PASSWORD",
).associateWith { providers.environmentVariable(it).orNull }
val hasBetaSigning = betaSigning.values.any { it != null }
val missingBetaSigningInputs = betaSigning.filterValues { it.isNullOrBlank() }.keys
require(!hasBetaSigning || missingBetaSigningInputs.isEmpty()) {
    "Set all beta signing variables together. Missing: ${missingBetaSigningInputs.joinToString()}"
}

android {
    namespace = "com.example.travelplanner"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.travelplanner"
        minSdk = 26
        targetSdk = 37
        versionCode = 10
        versionName = "1.3.0"
    }

    val betaReleaseSigning = if (hasBetaSigning) {
        signingConfigs.create("betaRelease") {
            storeFile = rootProject.file(requireNotNull(betaSigning["TRAVEL_PLANNER_BETA_KEYSTORE"]))
            storeType = "PKCS12"
            storePassword = betaSigning["TRAVEL_PLANNER_BETA_STORE_PASSWORD"]
            keyAlias = betaSigning["TRAVEL_PLANNER_BETA_KEY_ALIAS"]
            keyPassword = betaSigning["TRAVEL_PLANNER_BETA_KEY_PASSWORD"]
        }
    } else {
        null
    }

    buildTypes.named("release") {
        applicationIdSuffix = ".beta"
        signingConfig = betaReleaseSigning
    }

    androidResources {
        generateLocaleConfig = true
        localeFilters += listOf("en", "vi")
    }

    bundle {
        language {
            enableSplit = false
        }
    }

    buildFeatures.compose = true
}

dependencies {
    implementation(project(":composeApp"))
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.window:window:1.5.1")
    implementation("androidx.work:work-runtime:2.12.0")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
}
