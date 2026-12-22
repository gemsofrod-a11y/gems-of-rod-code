package fr.gemsofrod.stl

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Base64
import android.view.View
import android.view.WindowInsets
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.webkit.WebViewAssetLoader
import org.json.JSONObject
import java.io.File

/**
 * Visionneuse STL : une seule WebView qui affiche la page de la visionneuse
 * (assets/viewer, three.js, sans réseau). Le fichier choisi ou reçu par
 * « Ouvrir avec » est servi à la page à l'adresse locale /file/…, lue en flux
 * depuis Android : la page ne voit jamais le stockage du téléphone.
 */
class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    private var pageReady = false
    private var current: Uri? = null
    private var pending: Pair<Uri, String>? = null
    private var serial = 0

    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) open(uri)
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .addPathHandler("/file/") { _ -> serveCurrent() }
            .build()

        web = WebView(this).apply {
            setBackgroundColor(Color.rgb(0x15, 0x17, 0x1B))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                    loader.shouldInterceptRequest(request.url)

                override fun onPageFinished(view: WebView, url: String) {
                    pageReady = true
                    pending?.let { (uri, name) -> pending = null; send(uri, name) }
                }
            }
            addJavascriptInterface(Bridge(this@MainActivity), "Android")
        }

        // Écran bord à bord : la page garde ses boutons hors des barres système.
        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(0x15, 0x17, 0x1B))
            addView(web, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
            setOnApplyWindowInsetsListener { v, insets ->
                val bars = if (Build.VERSION.SDK_INT >= 30) {
                    insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                        .let { intArrayOf(it.left, it.top, it.right, it.bottom) }
                } else {
                    @Suppress("DEPRECATION")
                    intArrayOf(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
                }
                v.setPadding(bars[0], bars[1], bars[2], bars[3])
                insets
            }
        }
        setContentView(root)
        if (Build.VERSION.SDK_INT < 35) {
            @Suppress("DEPRECATION")
            root.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }

        // Retour : la page referme d'abord son panneau ou la mesure, puis l'app se ferme.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!pageReady) { finish(); return }
                web.evaluateJavascript("window.stl && window.stl.back()") { handled ->
                    if (handled != "true") finish()
                }
            }
        })

        web.loadUrl("https://appassets.androidplatform.net/assets/viewer/index.html")
        handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }

    override fun onDestroy() {
        web.destroy()
        super.onDestroy()
    }

    private fun handle(intent: Intent?) {
        val uri = when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> if (Build.VERSION.SDK_INT >= 33) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            else -> null
        } ?: return
        open(uri)
    }

    private fun open(uri: Uri) {
        val name = displayName(uri)
        if (pageReady) send(uri, name) else pending = uri to name
    }

    private fun send(uri: Uri, name: String) {
        current = uri
        serial++
        val url = "https://appassets.androidplatform.net/file/$serial"
        web.evaluateJavascript("window.stl.openUrl(${JSONObject.quote(url)}, ${JSONObject.quote(name)})", null)
    }

    /** Appelé par WebViewAssetLoader (hors fil principal) : le fichier ouvert, en flux. */
    private fun serveCurrent(): WebResourceResponse? {
        val uri = current ?: return null
        return try {
            val input = contentResolver.openInputStream(uri) ?: return null
            WebResourceResponse("application/octet-stream", null, input)
        } catch (e: Exception) {
            null
        }
    }

    private fun displayName(uri: Uri): String {
        try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0)?.let { if (it.isNotBlank()) return it }
            }
        } catch (_: Exception) {
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: "modèle"
    }

    internal fun pickFile() {
        try {
            picker.launch(arrayOf("*/*"))
        } catch (e: Exception) {
            Toast.makeText(this, "Aucun gestionnaire de fichiers disponible", Toast.LENGTH_LONG).show()
        }
    }

    internal fun shareImage(base64: String, name: String) {
        val dir = File(cacheDir, "captures").apply { mkdirs() }
        val safe = name.replace(Regex("[^\\p{L}\\p{N}._ -]"), "_").ifBlank { "capture.png" }
        val file = File(dir, safe)
        file.writeBytes(Base64.decode(base64, Base64.DEFAULT))
        val uri = FileProvider.getUriForFile(this, "$packageName.files", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(send, "Partager la capture"))
    }
}

/** Ce que la page peut demander à Android (window.Android). */
class Bridge(private val activity: MainActivity) {
    @JavascriptInterface
    fun pickFile() = activity.runOnUiThread { activity.pickFile() }

    @JavascriptInterface
    fun shareImage(base64: String, name: String) = activity.runOnUiThread { activity.shareImage(base64, name) }
}
