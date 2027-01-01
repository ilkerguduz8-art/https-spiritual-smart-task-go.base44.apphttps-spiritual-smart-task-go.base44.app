package com.ilker.shieldfive

import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ilker.shieldfive.ui.theme.ShieldFiveTheme

class AppLockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)

        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        val appName = packageManager.getApplicationInfoOrNull(packageName)
            ?.let { packageManager.getApplicationLabel(it).toString() }
            ?: getString(R.string.app_name)
        val prefs = getSharedPreferences("shieldfive", Context.MODE_PRIVATE)

        setContent {
            ShieldFiveTheme {
                BackHandler(enabled = true) {}
                Column(
                    Modifier.fillMaxSize()
                        .background(Color(0xFF09120F))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF9DEB55))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "$appName kilitli",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(20.dp))
                    PinScreen(
                        title = "Devam etmek için PIN'i gir",
                        buttonText = "Kilidi aç",
                        compact = true,
                        onSubmit = { entered, _ ->
                            if (PinCredentials.verify(prefs, entered) != null) {
                                finish()
                                true
                            } else {
                                false
                            }
                        }
                    )
                }
            }
        }
    }

    private fun android.content.pm.PackageManager.getApplicationInfoOrNull(
        packageName: String
    ): android.content.pm.ApplicationInfo? = try {
        getApplicationInfo(packageName, 0)
    } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
        null
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "locked_package_name"
    }
}
