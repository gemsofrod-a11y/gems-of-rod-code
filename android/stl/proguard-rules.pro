# Méthodes appelées depuis la page (window.Android.pickFile / shareImage).
-keepclassmembers class fr.gemsofrod.stl.Bridge {
    @android.webkit.JavascriptInterface <methods>;
}
