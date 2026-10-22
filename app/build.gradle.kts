plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.lectoaventura.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.lectoaventura.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        debug {
            val apiUrl = providers.gradleProperty("lecturaApiBaseUrl").getOrElse("http://10.0.2.2:3000/api/v1")
            require(Regex("https?://[A-Za-z0-9.:-]+/api/v1").matches(apiUrl))
            buildConfigField("String", "API_BASE_URL", "\"$apiUrl\"")
        }
        release {
            // Sin host de producción confirmado no se hace una llamada real.
            buildConfigField("String", "API_BASE_URL", "\"\"")
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":application"))
    implementation(project(":data"))
    implementation(project(":presentation"))
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
}
