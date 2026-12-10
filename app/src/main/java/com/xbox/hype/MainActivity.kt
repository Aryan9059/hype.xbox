package com.xbox.hype

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.xbox.hype.settings.AppSettings
import com.xbox.hype.settings.LocalVibrationEnabled
import com.xbox.hype.ui.LayoutEditorScreen
import com.xbox.hype.ui.SettingsScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.xbox.hype.controller.ControllerState
import com.xbox.hype.controller.TiltSteering
import com.xbox.hype.net.ConnectionStatus
import com.xbox.hype.net.ControllerClient
import com.xbox.hype.ui.ConnectScreen
import com.xbox.hype.ui.ControllerScreen
import com.xbox.hype.ui.RevealHost
import com.xbox.hype.ui.RevealLayer
import androidx.compose.ui.geometry.Offset
import com.xbox.hype.ui.theme.HypexboxTheme
import com.xbox.hype.ui.theme.Themes

class MainActivity : ComponentActivity() {
    private lateinit var client: ControllerClient
    private lateinit var pad: ControllerState
    private lateinit var settings: AppSettings
    private lateinit var tilt: TiltSteering

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        client = ControllerClient(lifecycleScope, ::rumble)
        pad = ControllerState { client.update(it) }
        val prefs = getSharedPreferences("hype", Context.MODE_PRIVATE)
        settings = AppSettings(prefs)
        tilt = TiltSteering(this) { pad.setTilt(it) }

        setContent {
            HypexboxTheme(Themes.of(settings.theme)) {
                CompositionLocalProvider(LocalVibrationEnabled provides settings.vibration) {
                    var settingsOpen by remember { mutableStateOf(false) }
                    var layoutOpen by remember { mutableStateOf(false) }
                    var settingsOrigin by remember { mutableStateOf(Offset.Zero) }
                    var layoutOrigin by remember { mutableStateOf(Offset.Zero) }
                    val status by client.status.collectAsState()
                    val discovered by client.discovered.collectAsState()
                    val connected = status as? ConnectionStatus.Connected
                    // Tilt steering runs only on the controller screen, with the toggle on.
                    val steering = connected != null && settings.tiltSteering
                    LaunchedEffect(steering) { tilt.setEnabled(steering) }
                    LaunchedEffect(settings.steeringAngle) { tilt.maxAngleDeg = settings.steeringAngle }
                    Box(Modifier.fillMaxSize()) {
                        RevealHost(
                            host = connected?.host,
                            connect = {
                                ConnectScreen(
                                    discovered = discovered,
                                    lastHost = remember { prefs.getString("host", "") ?: "" },
                                    onConnect = { host ->
                                        prefs.edit().putString("host", host).apply()
                                        client.connect(host)
                                    },
                                    onRescan = client::startDiscovery,
                                    onOpenSettings = { settingsOrigin = it; settingsOpen = true },
                                )
                            },
                            controller = { host ->
                                ControllerScreen(pad, host, settings) {
                                    pad.reset()
                                    client.startDiscovery()
                                }
                            },
                        )
                        RevealLayer(settingsOpen, settingsOrigin) {
                            SettingsScreen(
                                settings,
                                tiltAvailable = tilt.available,
                                onEditLayout = { layoutOrigin = it; layoutOpen = true },
                                onBack = { settingsOpen = false },
                            )
                        }
                        RevealLayer(layoutOpen, layoutOrigin) {
                            LayoutEditorScreen(settings, onDone = { layoutOpen = false })
                        }
                    }
                }
            }
        }
        client.startDiscovery()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onResume() {
        super.onResume()
        tilt.setResumed(true)
    }

    override fun onPause() {
        tilt.setResumed(false)
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
        pad.reset()
    }

    override fun onDestroy() {
        client.stop()
        super.onDestroy()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // Draw into the notch area instead of leaving a black bar (landscape included)
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    else
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun rumble(large: Int, small: Int) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        else
            @Suppress("DEPRECATION") getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (!settings.vibration) {
            vibrator.cancel()
            return
        }
        val strength = maxOf(large, small)
        if (strength == 0) vibrator.cancel()
        else vibrator.vibrate(VibrationEffect.createOneShot(120, strength.coerceIn(1, 255)))
    }
}
