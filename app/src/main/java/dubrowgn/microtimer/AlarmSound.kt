package dubrowgn.microtimer

import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.util.Log

object AlarmSound {
    private var ringtone: Ringtone? = null
    private var appContext: Context? = null

    fun start(context: Context) {
        if (ringtone?.isPlaying == true)
            return

        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        if (alarmUri == null) {
            Log.e(this::class.java.name, "No default alarm or notification sound is configured")
            return
        }

        val player = RingtoneManager.getRingtone(context.applicationContext, alarmUri)
        if (player == null) {
            Log.e(this::class.java.name, "Unable to load the default alarm sound")
            return
        }

        appContext = context.applicationContext
        player.isLooping = true
        player.play()
        ringtone = player
    }

    fun stop() {
        ringtone?.stop()
        ringtone = null
        appContext?.let { it.stopService(Intent(it, AlarmService::class.java)) }
    }
}
