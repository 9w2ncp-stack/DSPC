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

// Generate the Android launcher resources from the supplied master artwork.
// Keeping one source image avoids mismatched logos between density buckets.
val launcherIconRes = layout.buildDirectory.dir("generated/res/launcherIcons")
android.sourceSets.getByName("main").res.srcDir(launcherIconRes)

val generateLauncherIcons = tasks.register("generateLauncherIcons") {
    val masterIcon = layout.projectDirectory.file("src/main/icon-source/stellar-nakamichi.png")
    inputs.file(masterIcon)
    outputs.dir(launcherIconRes)

    doLast {
        val sourceImage = javax.imageio.ImageIO.read(masterIcon.asFile)
            ?: throw GradleException("Unable to read STELLAR x Nakamichi launcher artwork")
        val outputRoot = launcherIconRes.get().asFile
        val densitySizes = mapOf(
            "mipmap-mdpi" to 48,
            "mipmap-hdpi" to 72,
            "mipmap-xhdpi" to 96,
            "mipmap-xxhdpi" to 144,
            "mipmap-xxxhdpi" to 192
        )

        densitySizes.forEach { (folder, size) ->
            val icon = java.awt.image.BufferedImage(
                size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB
            )
            val graphics = icon.createGraphics()
            graphics.setRenderingHint(
                java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC
            )
            graphics.setRenderingHint(
                java.awt.RenderingHints.KEY_RENDERING,
                java.awt.RenderingHints.VALUE_RENDER_QUALITY
            )
            graphics.drawImage(sourceImage, 0, 0, size, size, null)
            graphics.dispose()

            val target = outputRoot.resolve("$folder/ic_launcher.png")
            target.parentFile.mkdirs()
            javax.imageio.ImageIO.write(icon, "png", target)
        }

        // Android adaptive icon safe zone: artwork occupies 264 of 432 px.
        val foreground = java.awt.image.BufferedImage(
            432, 432, java.awt.image.BufferedImage.TYPE_INT_ARGB
        )
        val foregroundGraphics = foreground.createGraphics()
        foregroundGraphics.setRenderingHint(
            java.awt.RenderingHints.KEY_INTERPOLATION,
            java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC
        )
        foregroundGraphics.setRenderingHint(
            java.awt.RenderingHints.KEY_RENDERING,
            java.awt.RenderingHints.VALUE_RENDER_QUALITY
        )
        foregroundGraphics.drawImage(sourceImage, 84, 84, 264, 264, null)
        foregroundGraphics.dispose()

        val foregroundFile = outputRoot.resolve("drawable-nodpi/stellar_launcher_foreground.png")
        foregroundFile.parentFile.mkdirs()
        javax.imageio.ImageIO.write(foreground, "png", foregroundFile)

        val valuesDir = outputRoot.resolve("values")
        valuesDir.mkdirs()
        valuesDir.resolve("stellar_launcher_colors.xml").writeText(
            """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="stellar_launcher_background">#050505</color>
</resources>
"""
        )

        val adaptiveIcon = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/stellar_launcher_background" />
    <foreground android:drawable="@drawable/stellar_launcher_foreground" />
</adaptive-icon>
"""
        val adaptiveDir = outputRoot.resolve("mipmap-anydpi-v26")
        adaptiveDir.mkdirs()
        adaptiveDir.resolve("ic_launcher.xml").writeText(adaptiveIcon)
        adaptiveDir.resolve("ic_launcher_round.xml").writeText(adaptiveIcon)
    }
}

tasks.named("preBuild").configure {
    dependsOn(generateLauncherIcons)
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
