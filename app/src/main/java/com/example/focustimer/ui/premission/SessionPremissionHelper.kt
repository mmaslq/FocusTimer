package com.example.focustimer.ui.premission

import android.Manifest
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.focustimer.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SessionPermissionHelper(
    private val activity: ComponentActivity,
    private val onAllGranted: () -> Unit
) {
    private val notificationManager by lazy{
        activity.getSystemService(NotificationManager::class.java)
    }

    private val notificationLauncher = activity.registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            verifyDndOrStart()
        } else {
            showDialog(PermissionDialogType.NOTIFICATIONS)
        }
    }

    fun checkAndStart() {
        val hasNotifications = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

        if (!hasNotifications) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            verifyDndOrStart()
        }
    }

    private fun verifyDndOrStart() {
        if (!notificationManager.isNotificationPolicyAccessGranted) {
            showDialog(PermissionDialogType.DND)
        } else {
            onAllGranted()
        }
    }

    private fun showDialog(type: PermissionDialogType) {
        MaterialAlertDialogBuilder(activity)
            .setTitle(type.titleRes)
            .setMessage(type.messageRes)
            .setPositiveButton(R.string.action_open_settings) { _, _ ->
                activity.startActivity(type.toSettingsIntent(activity))
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }
}