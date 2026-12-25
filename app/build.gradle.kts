plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.smarttuning.dsp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.smarttuning.dsp"
        minSdk = 26
        targetSdk = 35
        versionCode = 25
        versionName = "0.5.2"
    }

    signingConfigs {
        create("release") {
            val storeFilePath = System.getenv("DSP_KEYSTORE_PATH")
            val storePasswordValue = System.getenv("DSP_KEYSTORE_PASSWORD")
            val keyAliasValue = System.getenv("DSP_KEY_ALIAS")
            val keyPasswordValue = System.getenv("DSP_KEY_PASSWORD")
            if (!storeFilePath.isNullOrBlank()) storeFile = file(storeFilePath)
            if (!storePasswordValue.isNullOrBlank()) storePassword = storePasswordValue
            if (!keyAliasValue.isNullOrBlank()) keyAlias = keyAliasValue
            if (!keyPasswordValue.isNullOrBlank()) keyPassword = keyPasswordValue
        }
    }

    buildTypes {
        getByName("release") {
            val signingReady = listOf(
                System.getenv("DSP_KEYSTORE_PATH"),
                System.getenv("DSP_KEYSTORE_PASSWORD"),
                System.getenv("DSP_KEY_ALIAS"),
                System.getenv("DSP_KEY_PASSWORD")
            ).all { !it.isNullOrBlank() }
            if (signingReady) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
