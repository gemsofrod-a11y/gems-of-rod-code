package fr.gemsofrod.cad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import fr.gemsofrod.cad.ui.CadTheme
import java.io.File

class MainActivity : ComponentActivity() {
    private lateinit var engine: Engine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        I18n.init(this, intent.getStringExtra("lang"))
        enableEdgeToEdge()
        engine = Engine(this)
        val store = ProjectStore(File(filesDir, "projets"))
        val catalog = Catalog.load(this)
        val demo = intent.getStringExtra("demo")
        setContent {
            CadTheme {
                Box(Modifier.fillMaxSize().safeDrawingPadding()) { StudioCaoApp(engine, store, catalog, demo) }
            }
        }
    }

    override fun onDestroy() { engine.webView.destroy(); super.onDestroy() }
}
