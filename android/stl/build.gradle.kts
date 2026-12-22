plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Visionneuse STL (demande de Sébastien du 15/12/2026) : ouvrir sur le
// téléphone les fichiers STL reçus ou importés, les voir en 3D, les mesurer et
// estimer leur poids par métal. Module séparé, APK direct (stl-apk.yml) :
// jamais dans le pipeline Play Store android-release.yml, scopé à :app.
android {
    namespace = "fr.gemsofrod.stl"
    compileSdk = 36

    defaultConfig {
        applicationId = "fr.gemsofrod.stl"
        minSdk = 26
        targetSdk = 36
        // Numéro croissant à chaque publication (workflow stl-apk.yml), pour
        // que le téléphone installe la nouvelle version par-dessus l'ancienne.
        val build = System.getenv("STL_BUILD")?.toIntOrNull()
        versionCode = if (build != null) 100 + build else 1
        versionName = if (build != null) "1.0.$build" else "1.0.0"
    }

    // Clé de débogage FIXE, versionnée exprès (comme :gestion) : sans elle
    // chaque compilation sur GitHub Actions signerait avec une clé nouvelle et
    // le téléphone refuserait la mise à jour. Pas une clé de publication.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-ktx:1.9.1")
    implementation("androidx.webkit:webkit:1.11.0")
}
