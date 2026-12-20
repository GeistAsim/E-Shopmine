package com.eshopmine.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.eshopmine.app.model.AuthState
import com.eshopmine.app.ui.navigation.AppViewModel
import com.eshopmine.app.ui.navigation.EShopmineRoot
import com.eshopmine.app.ui.theme.EShopmineTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            appViewModel.authState.value is AuthState.Loading
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        setContent {
            EShopmineTheme {
                EShopmineRoot(
                    onDialPhone = ::dialPhone,
                    onCopyApplicationId = ::copyToClipboard,
                    viewModel = appViewModel,
                )
            }
        }
    }

    private fun dialPhone(phoneNumber: String) {
        val trimmed = phoneNumber.trim()
        if (trimmed.isEmpty()) return
        val intent = Intent(Intent.ACTION_DIAL, "tel:${Uri.encode(trimmed)}".toUri())
        runCatching { startActivity(intent) }
    }

    private fun copyToClipboard(applicationId: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText("Application ID", applicationId))
    }
}
