package cz.vanousek.skinr

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.vanousek.skinr.apps.AppRepository
import cz.vanousek.skinr.data.SkinrStore
import cz.vanousek.skinr.data.isLight
import cz.vanousek.skinr.ui.launcher.LauncherScreen

class LauncherActivity : ComponentActivity() {
    private val battery = mutableIntStateOf(100)
    private val homeEvents = mutableIntStateOf(0)

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent ?: return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level >= 0 && scale > 0) battery.intValue = level * 100 / scale
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SkinrStore.init(this)
        AppRepository.init(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        // Na ploše samotné gesto zpět nic nedělá; šuplík a menu si ho zachytí přes BackHandler.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {}
        })

        setContent {
            val state by SkinrStore.state.collectAsStateWithLifecycle()
            val apps by AppRepository.apps.collectAsStateWithLifecycle()
            val light = state.current.isLight()
            LaunchedEffect(light) {
                val c = WindowCompat.getInsetsController(window, window.decorView)
                c.isAppearanceLightStatusBars = light
                c.isAppearanceLightNavigationBars = light
            }
            LauncherScreen(state, apps, battery.intValue, homeEvents.intValue)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeEvents.intValue++
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(batteryReceiver) }
        super.onDestroy()
    }
}
