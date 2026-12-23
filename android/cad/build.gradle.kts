plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Studio CAO — conception de bijoux en 3D. Deux variantes (« canal ») :
//  - atelier : l'APK de Sébastien (fr.gemsofrod.cad, cad-apk.yml) — grille tarifaire
//    Gems of Rod, tout débloqué ;
//  - play : la version publique du Play Store (fr.gemsofrod.studio, bundle de cad-apk.yml) —
//    sans accès réseau hors Google Play, tarifs vierges que chacun
//    remplit, version gratuite + Studio Pro (abonnement ou achat à vie, Play Billing).
// Ni l'une ni l'autre ne passe par android-release.yml, scopé à :app.
// Le moteur 3D (three.js) vit dans cad/engine et s'empaquette dans
// src/main/assets/engine (npm run build) : aucun accès réseau à l'exécution.
android {
    namespace = "fr.gemsofrod.cad"
    compileSdk = 36

    defaultConfig {
        applicationId = "fr.gemsofrod.cad"
        minSdk = 26
        targetSdk = 36
        // Numéro croissant à chaque publication (workflow cad-apk.yml).
        val build = System.getenv("CAD_BUILD")?.toIntOrNull()
        versionCode = if (build != null) 100 + build else 1
        versionName = if (build != null) "1.0.$build" else "1.0.0"
    }

    flavorDimensions += "canal"
    productFlavors {
        create("atelier") {
            dimension = "canal"
            applicationId = "fr.gemsofrod.cad"
            resValue("string", "app_name", "Studio CAO")
        }
        create("play") {
            dimension = "canal"
            applicationId = "fr.gemsofrod.studio"
            resValue("string", "app_name", "Gems of Rod Studio")
            // Clé publique de licence Google Play (Play Console → Monétiser → Configuration
            // de la monétisation) : si elle est fournie, chaque achat est vérifié par sa signature.
            // Période de test (demande de Sébastien, 09/12/2026) : tout reste gratuit, le paiement est
            // branché mais inactif. Passer PRO_FREE=false dans cad-play.yml pour activer Studio Pro payant.
            buildConfigField("boolean", "PRO_FREE", (System.getenv("PRO_FREE") ?: "true").toBoolean().toString())
            buildConfigField("String", "PLAY_LICENSE_KEY", "\"" + (System.getenv("PLAY_LICENSE_KEY") ?: "") + "\"")
        }
    }

    // Même clé de débogage fixe que :gestion (APK direct, jamais Play Store) :
    // les mises à jour s'installent par-dessus sans désinstaller.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        // Version Play Store : clé d'importation (mêmes secrets que l'encyclopédie,
        // fournis par cad-play.yml) ; Google Play re-signe ensuite avec sa clé d'app.
        val keystore = System.getenv("KEYSTORE_FILE")
        if (keystore != null) create("upload") {
            storeFile = file(keystore)
            storePassword = System.getenv("STORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    // Signature par variante (celle d'un type de build l'emporterait : aucune n'y est posée).
    productFlavors.getByName("atelier") { signingConfig = signingConfigs.getByName("debug") }
    productFlavors.getByName("play") { signingConfig = signingConfigs.findByName("upload") ?: signingConfigs.getByName("debug") }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        // Play Billing 9 et sa kotlin-stdlib 2.2 portent des métadonnées Kotlin plus récentes que le
        // compilateur du projet (2.0.21) : lecture autorisée pour ce module seul.
        freeCompilerArgs += "-Xskip-metadata-version-check"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Le moteur (.js, .wasm) et les vignettes ne doivent pas être compressés
    // différemment : la WebView les lit tels quels.
    androidResources {
        noCompress += listOf("wasm")
    }

}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.webkit:webkit:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    // Version Play Store : abonnement et achat à vie Studio Pro
    // (artefact Java : billing-ktx n'apporte rien ici ; tous deux sont compilés avec un Kotlin plus
    // récent que celui du projet, d'où -Xskip-metadata-version-check plus haut, limité à ce module)
    "playImplementation"("com.android.billingclient:billing:9.1.0")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
    // org.json n'existe qu'en bouchon dans android.jar : vraie implémentation pour les tests JVM.
    testImplementation("org.json:json:20240303")
}
