# Add project specific ProGuard rules here.

# Pont JavaScript de la carte légendaire (LegendaryMapScreen.kt) : la page
# HTML appelle window.Android.onCountrySelected(...) par réflexion depuis le
# WebView, invisible à l'analyse d'atteignabilité de R8 — sans cette règle,
# la méthode serait renommée/supprimée et l'énigme casserait silencieusement
# (aucune erreur de compilation, juste un pont JS qui ne répond plus).
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Protection du code publié : R8 renomme déjà tout ; ces règles rangent en plus
# toutes les classes dans un même paquet sans nom et effacent les noms de
# fichiers sources. La table de correspondance part avec l'AAB : les rapports
# de plantage de Play Console restent lisibles pour nous seuls.
-repackageclasses ''
-allowaccessmodification
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute x

# Aucun message de mise au point dans l'app publiée.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
