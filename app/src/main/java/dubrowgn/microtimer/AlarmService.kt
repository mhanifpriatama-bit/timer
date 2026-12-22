package dubrowgn.microtimer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.os.IBinder

/** Plays the alarm sound while the app is in the background. */
class AlarmService : Service() {
    private var foregrounded = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            AlarmSound.stop()
            stopSelf()
            return START_NOT_STICKY
        }

        val noteMgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // sound comes from AlarmSound, so the channel itself is silent
        noteMgr.createNotificationChannel(
            NotificationChannel(alarmNoteChannel, "Alarm Expired", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Visual indicator; sound is played by the app"
                enableVibration(false)
                setSound(null, null)
            }
        )

        val id = intent?.getLongExtra("id", -1) ?: -1
        val name = intent?.getStringExtra("name")

        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply { this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, AlarmService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val note = Notification.Builder(this, alarmNoteChannel)
            .setAutoCancel(true)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Timer for $name Expired!")
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setColor(Color.RED)
            .setContentIntent(openIntent)
            .setDeleteIntent(stopIntent)
            .setFullScreenIntent(openIntent, true)
            .build()

        if (!foregrounded) {
            startForeground(id.toInt(), note, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            foregrounded = true
        } else {
            noteMgr.notify(id.toInt(), note)
        }

        AlarmSound.start(this)
        return START_NOT_STICKY
    }

    companion object {
        const val ACTION_STOP = "dubrowgn.microtimer.STOP_ALARM"
    }
}
