package com.quickcall

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.quickcall.data.ContactsRepository
import com.quickcall.service.CallNotificationService
import com.quickcall.ui.SettingsScreen
import com.quickcall.ui.theme.QuickCallTheme

class MainActivity : ComponentActivity() {
    private val repository by lazy { ContactsRepository(applicationContext) }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        requestOverlayPermission()
    }

    private val overlayPermLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        startServiceIfAllowed()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val permissions = buildList {
            add(Manifest.permission.CALL_PHONE)
            add(Manifest.permission.READ_CONTACTS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionLauncher.launch(permissions.toTypedArray())

        setContent {
            QuickCallTheme {
                SettingsScreen(
                    repository = repository,
                    onSaved = { startServiceIfAllowed() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        startServiceIfAllowed()
    }

    private fun requestOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            overlayPermLauncher.launch(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
        } else {
            startServiceIfAllowed()
        }
    }

    private fun startServiceIfAllowed() {
        if (Settings.canDrawOverlays(this)) {
            CallNotificationService.start(this)
        }
    }
}
