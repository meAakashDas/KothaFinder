import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.kothafinder"
    compileSdk = 35

    val localProps = Properties().apply {
        val localFile = rootProject.file("local.properties")
        if (localFile.exists()) {
            localFile.inputStream().use { load(it) }
        }
    }
    fun propString(key: String): String {
        val value = localProps.getProperty(key, "").replace("\\", "\\\\").replace("\"", "\\\"")
        return "\"$value\""
    }
    val useEmulator = localProps.getProperty("kothafinder.useFirebaseEmulator", "false").toBoolean()

    defaultConfig {
        applicationId = "com.example.kothafinder"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("boolean", "USE_FIREBASE_EMULATOR", useEmulator.toString())
        buildConfigField("String", "DEMO_SEEKER_EMAIL", propString("demo.seeker.email"))
        buildConfigField("String", "DEMO_SEEKER_PASSWORD", propString("demo.seeker.password"))
        buildConfigField("String", "DEMO_OWNER_EMAIL", propString("demo.owner.email"))
        buildConfigField("String", "DEMO_OWNER_PASSWORD", propString("demo.owner.password"))
        buildConfigField("String", "DEMO_ADMIN_EMAIL", propString("demo.admin.email"))
        buildConfigField("String", "DEMO_ADMIN_PASSWORD", propString("demo.admin.password"))
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(platform(libs.firebase.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.runtime.livedata)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.coil.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
