import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Developer/CI settings: local.properties (git-ignored) or -P / ORG_GRADLE_PROJECT_* env vars.
val localProps = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}
fun setting(name: String, default: String = ""): String =
    (findProperty(name) as String?) ?: localProps.getProperty(name) ?: System.getenv(name) ?: default
fun String.quoted() = "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.t4.app"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.t4.app"
        minSdk = 26
        targetSdk = 37
        versionCode = setting("T4_VERSION_CODE", "1").toInt()
        versionName = "1.0.0"

        buildConfigField("String", "SUPABASE_URL", setting("T4_SUPABASE_URL").quoted())
        buildConfigField("String", "SUPABASE_ANON_KEY", setting("T4_SUPABASE_ANON_KEY").quoted())
    }

    signingConfigs {
        create("release") {
            // Upload key for Google Play App Signing. Supplied by CI or keystore.properties.
            val storePath = setting("T4_UPLOAD_STORE_FILE")
            if (storePath.isNotEmpty()) {
                storeFile = file(storePath)
                storePassword = setting("T4_UPLOAD_STORE_PASSWORD")
                keyAlias = setting("T4_UPLOAD_KEY_ALIAS")
                keyPassword = setting("T4_UPLOAD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // 10.0.2.2 is the host machine from the Android emulator (wrangler dev on :8787).
            buildConfigField("String", "API_URL", setting("T4_API_URL_DEBUG", "http://10.0.2.2:8787").quoted())
        }
        release {
            buildConfigField("String", "API_URL", setting("T4_API_URL", "https://t4-api.example.workers.dev").quoted())
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release").takeIf { it.storeFile != null }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions.unitTests.isReturnDefaultValues = true
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.client.okhttp)
    implementation(platform(libs.supabase.bom))
    implementation(libs.supabase.auth)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.ktor.client.mock)
}
