plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// ID client OAuth Google de type « Android » (Google Cloud Console), à
// renseigner ICI SEULEMENT : le schéma de redirection et AppConfig en sont
// déduits. Public, sans secret (client Android). Guide pas à pas :
// README.md, « Connexion Google ».
val googleOAuthClientId = "259211075435-fnrcn54t4ep1n2dlae0k0dukgo72vovc.apps.googleusercontent.com"

android {
    namespace = "fr.gemsofrod.assistant"
    compileSdk = 36

    defaultConfig {
        applicationId = "fr.gemsofrod.assistant"
        minSdk = 26
        targetSdk = 36
        versionName = "0.1.0"

        buildConfigField("String", "GOOGLE_OAUTH_CLIENT_ID", "\"$googleOAuthClientId\"")
        // Numéro de version = numéro de compilation GitHub (assistant-apk.yml),
        // pour que chaque nouvelle version s'installe par-dessus l'ancienne.
        versionCode = (System.getenv("ASSISTANT_BUILD") ?: "1").toInt()
    }

    // Clé de signature FIXE, versionnée exprès (comme pour Gestion) : Google
    // n'autorise la connexion qu'à l'app signée par la clé dont l'empreinte
    // SHA-1 est déclarée dans Google Cloud Console, et le téléphone n'accepte
    // une mise à jour que signée par la même clé. Clé de débogage, propre à
    // cette app distribuée en APK direct, jamais utilisée pour le Play Store.
    // SHA-1 : EA:B6:C1:A1:C0:92:1A:20:10:2A:FD:7D:B2:71:56:F8:C7:33:4B:0E
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation("androidx.activity:activity-ktx:1.9.1")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Connexion Google intégrée au téléphone (Google Identity Services) —
    // voir auth/GoogleAuthManager.kt.
    implementation("com.google.android.gms:play-services-auth:21.3.0")
    // Stockage chiffré des clés et du compte connecté (Android Keystore).
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Appels directs à l'API Anthropic (Saphir) depuis le téléphone — voir
    // ai/AnthropicClient.kt. Remplace l'ancien backend FastAPI. Fait en HTTP
    // brut (OkHttp + org.json, déjà des dépendances du module) plutôt qu'avec
    // le SDK Java officiel : impossible de compiler/vérifier ce module dans
    // l'environnement où ce code a été écrit, donc on évite tout pari sur des
    // noms de méthode de builder qu'on ne peut pas vérifier — le format JSON
    // brut de l'API Messages est stable et déjà bien connu (c'est ce que le
    // SDK Python du backend envoie/reçoit sous le capot).
    // implementation("com.anthropic:anthropic-java:2.34.0")

    // Extraction de texte des PDF reçus en pièce jointe — voir
    // ai/PdfTextExtractor.kt. Fork Android de Apache PDFBox.
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")

    // Tri automatique périodique en tâche de fond — voir triage/TriageWorker.kt.
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    debugImplementation("androidx.compose.ui:ui-tooling")

    // Tests JVM de l'analyse de sécurité des emails (security/MailScanner.kt).
    testImplementation("junit:junit:4.13.2")
}
