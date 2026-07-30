package rs.bg.parking.data

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

object SmsSender {
    sealed class Result {
        data object Sent : Result()
        data object OpenedComposer : Result()
        data class Failed(val message: String) : Result()
    }

    fun sendOrCompose(context: Context, number: String, body: String): Result {
        val canSendDirect = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS,
        ) == PackageManager.PERMISSION_GRANTED

        if (canSendDirect) {
            return try {
                val smsManager = context.getSystemService(SmsManager::class.java)
                    ?: SmsManager.getDefault()
                smsManager.sendTextMessage(number, null, body, null, null)
                Result.Sent
            } catch (e: Exception) {
                openComposer(context, number, body)
                Result.OpenedComposer
            }
        }

        openComposer(context, number, body)
        return Result.OpenedComposer
    }

    fun openComposer(context: Context, number: String, body: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$number")
            putExtra("sms_body", body)
            putExtra(Intent.EXTRA_TEXT, body)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(intent)
    }
}
