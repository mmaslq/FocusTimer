package com.example.focustimer.ui.premission

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import com.example.focustimer.R

enum class PermissionDialogType(
    @param:StringRes val titleRes: Int,
    @param:StringRes val messageRes: Int
) {
    NOTIFICATIONS(
        titleRes = R.string.permission_notifications_title,
        messageRes = R.string.permission_notifications_message
    ),
    DND(
        titleRes = R.string.permission_dnd_title,
        messageRes = R.string.permission_dnd_message
    );

    fun toSettingsIntent(context: Context): Intent = when (this) {
        NOTIFICATIONS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            )
        }

        DND -> Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    }
}