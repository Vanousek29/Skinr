package cz.vanousek.skinr

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import cz.vanousek.skinr.apps.AppRepository
import cz.vanousek.skinr.data.SkinrStore
import cz.vanousek.skinr.ui.app.SkinrApp
import cz.vanousek.skinr.ui.theme.SkinrTheme

class SkinrActivity : ComponentActivity() {
    private val openTarget = mutableStateOf<Pair<String, Long>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        SkinrStore.init(this)
        AppRepository.init(this)
        handle(intent)
        setContent {
            SkinrTheme {
                SkinrApp(openTarget.value)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent?) {
        val t = intent?.getStringExtra("open") ?: return
        openTarget.value = t to System.nanoTime()
    }
}
