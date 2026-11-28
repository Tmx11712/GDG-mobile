plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
}

android {
    namespace = "id.lumio.tokomedan"
    compileSdk = 36

    defaultConfig {
        applicationId = "id.lumio.tokomedan"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin { jvmToolchain(17) }
    buildFeatures { compose = true }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)

    // Firebase BoM keeps Firebase libraries on compatible versions
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    // Cloud + hybrid: Firebase AI Logic
    implementation(libs.firebase.ai)
    implementation(libs.firebase.ai.ondevice)
    // Workshop only: debug App Check provider. Use Play Integrity in production.
    implementation(libs.firebase.appcheck.debug)

    // On-device function calling: ML Kit GenAI
    implementation(libs.mlkit.genai.prompt)
    implementation(libs.mlkit.genai.schema)

    implementation(libs.kotlinx.serialization.json)
}
