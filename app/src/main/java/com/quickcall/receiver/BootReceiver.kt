package com.quickcall.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.quickcall.data.ContactsRepository
import com.quickcall.service.CallNotificationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON"
        ) return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val contacts = ContactsRepository(context).contacts.first()
                if (contacts.isNotEmpty()) CallNotificationService.start(context)
            } finally {
                pending.finish()
            }
        }
    }
}
