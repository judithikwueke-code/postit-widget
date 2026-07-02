package com.judith.postit.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_REMINDER_ID, -1)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        if (id == -1L) return

        NotificationHelper.showReminder(context, id, title)

        val isRecurring = intent.getBooleanExtra(EXTRA_IS_RECURRING, false)
        val recurrenceDays = intent.getIntExtra(EXTRA_RECURRENCE_DAYS, 0)
        if (isRecurring && recurrenceDays > 0) {
            val nextTrigger = System.currentTimeMillis() + recurrenceDays * 24L * 60L * 60L * 1000L
            ReminderScheduler.schedule(context, id, title, nextTrigger, true, recurrenceDays)
        }
    }

    companion object {
        const val EXTRA_REMINDER_ID = "reminder_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_IS_RECURRING = "is_recurring"
        const val EXTRA_RECURRENCE_DAYS = "recurrence_days"
    }
}
