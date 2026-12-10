package com.example.focustimer.ui.premission

import android.Manifest
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
fun rememberNotificationPermissionAction(
    onPermissionChecked: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    var dialogType by rememberSaveable { mutableStateOf<PermissionDialogType?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        when {
            !isGranted -> dialogType = PermissionDialogType.NOTIFICATIONS
            !notificationManager.isNotificationPolicyAccessGranted -> dialogType = PermissionDialogType.DND
            else -> onPermissionChecked()
        }
    }

    dialogType?.let { type ->
        PermissionSettingsDialog(
            type = type,
            onOpenSettings = {
                dialogType = null
                context.startActivity(type.toSettingsIntent(context))
            },
            onDismiss = { dialogType = null }
        )
    }

    return {
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        val hasNotifications = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

        when {
            !hasNotifications -> launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            !notificationManager.isNotificationPolicyAccessGranted -> dialogType = PermissionDialogType.DND
            else -> onPermissionChecked()
        }
    }
}