plugins {
    id("com.android.application")
}

android {
    namespace = "com.enginbicen.ekrancevirmen"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.enginbicen.ekrancevirmen"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    // Yazı tanıma (Google Play hizmetleri üzerinden, uygulama boyutunu küçük tutar)
    implementation("com.google.android.gms:play-services-mlkit-text-recognition:19.0.2")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition-chinese:16.0.2")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition-japanese:16.0.2")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition-korean:16.0.2")
    // Cihaz içinde, internetsiz çeviri
    implementation("com.google.mlkit:translate:17.0.3")
}
