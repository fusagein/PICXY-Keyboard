package com.picxy.keyboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.picxy.keyboard.ui.theme.PicxyColors
import com.picxy.keyboard.ui.theme.PicxyKeyboardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            PicxyKeyboardTheme {
                KeyboardSetupScreen()
            }
        }
    }
}

@Composable
fun KeyboardSetupScreen() {
    val context = LocalContext.current
    var version by remember { mutableStateOf(0) }

    val enabled = remember(version) {
        val list = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_INPUT_METHODS) ?: ""
        list.contains("${context.packageName}/.PicxyKeyboardService")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PicxyColors.PureBlack)
            .statusBarsPadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("PICXY KEYBOARD", style = MaterialTheme.typography.labelMedium, color = PicxyColors.TextSecondary)
        Spacer(modifier = Modifier.height(10.dp))
        Text("Liquid Glass Keys", style = MaterialTheme.typography.headlineMedium, color = PicxyColors.PureWhite)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            if (enabled) "PICXY Keyboard is enabled. Pick any text field and start typing."
            else "Open system settings, enable “PICXY Keyboard”, then come back.",
            style = MaterialTheme.typography.bodyMedium,
            color = PicxyColors.TextSecondary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(if (enabled) PicxyColors.SurfaceElevated else PicxyColors.PureWhite)
                .clickable {
                    runCatching { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
                        .onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                    version++
                }
                .padding(horizontal = 30.dp, vertical = 15.dp)
        ) {
            Text(
                if (enabled) "Open input settings" else "Enable keyboard",
                color = if (enabled) PicxyColors.PureWhite else PicxyColors.PureBlack,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
