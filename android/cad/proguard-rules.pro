# Méthodes appelées depuis le moteur 3D (JavaScript) par addJavascriptInterface :
# R8 ne les voit pas appelées et les retirerait.
-keepclassmembers class fr.gemsofrod.cad.EngineBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes JavascriptInterface
