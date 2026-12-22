package dubrowgn.microtimer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d(this::class.java.name, "onReceive()")

        if (context == null || intent == null) {
            Log.e(this::class.java.name, "context or intent is null")
            return
        }

        // play the alarm sound from a foreground service so it works without opening the app
        context.startForegroundService(
            Intent(context, AlarmService::class.java).apply {
                putExtra("id", intent.getLongExtra("id", -1))
                putExtra("name", intent.getStringExtra("name"))
            }
        )
    }
}
