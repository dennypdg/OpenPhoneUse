package com.phoneuse.routine

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingEvent
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.phoneuse.proactive.ProactiveReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * The routine scheduler's alarm: only the next due thing (a time routine, a reminder, a before-event run or the
 * daily calendar read) is set, with setExactAndAllowWhileIdle; when it rings, RoutineSystem.tick handles what is
 * due and sets the next. Exact needs USE_EXACT_ALARM (13+) or SCHEDULE_EXACT_ALARM (12–12L); inexact otherwise.
 */
class RoutineScheduler(context: Context) {
    private val app = context.applicationContext

    fun exactAllowed(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return app.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
    }

    /** Sets the one alarm at [at], or cancels it when null. */
    fun set(at: Instant?) {
        val am = app.getSystemService(AlarmManager::class.java) ?: return
        val pending = PendingIntent.getBroadcast(
            app, REQUEST_CODE,
            Intent(app, RoutineAlarmReceiver::class.java).setAction(ACTION_TICK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        if (at == null) {
            am.cancel(pending)
            return
        }
        val millis = at.toEpochMilli()
        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
        }
    }

    /**
     * The "알아서 챙기기" check (ProactiveSystem): the 15-minute poll is inexact; [exact] for a nudge that must come on
     * time (a leave time, the briefing), falling back to inexact without exact-alarm access. Null cancels.
     */
    fun setProactive(at: Instant?, exact: Boolean = false) {
        val am = app.getSystemService(AlarmManager::class.java) ?: return
        val pending = PendingIntent.getBroadcast(
            app, PROACTIVE_REQUEST_CODE,
            Intent(app, ProactiveReceiver::class.java).setAction(ProactiveReceiver.ACTION_TICK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        if (at == null) {
            am.cancel(pending)
            return
        }
        val millis = at.toEpochMilli()
        if (exact && exactAllowed()) {
            try {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
                return
            } catch (e: SecurityException) {
                // Access was taken away meanwhile: inexact below.
            }
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
    }

    companion object {
        const val ACTION_TICK = "com.phoneuse.ROUTINE_TICK"
        private const val REQUEST_CODE = 7100
        private const val PROACTIVE_REQUEST_CODE = 7102
    }
}

/**
 * Place routines as low-power geofences (Google Play services; the same mechanism map apps use, so it costs
 * little battery). Without Play services, place routines are "이 기기에서 못 씀". Needs precise and background
 * location; until both are granted nothing is registered and the routine screen shows the permission card.
 */
class RoutineGeofences(context: Context) {
    fun available(): Boolean = false
    fun clear() = Unit
    fun sync(routines: List<Routine>, onAdded: () -> Unit = {}, onUnavailable: () -> Unit = {}) = Unit
    companion object {
        fun key(routines: List<Routine>): String = "disabled"
    }
}

/** The one routine alarm rang. */
class RoutineAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != RoutineScheduler.ACTION_TICK) return
        val done = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                RoutineSystem.get(context).tick()
            } catch (e: Exception) {
                Log.e("Routines", "tick failed", e)
            } finally {
                done.finish()
            }
        }
    }
}

/** After a reboot, an update or a clock change: alarms and geofences are set again (they do not survive a reboot). */
/** The "잠금 해제 후 실행" notification's target: runs the routine (Android asks to unlock first) and closes. */
class RoutineRunActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getLongExtra(EXTRA_ID, 0)
        if (id != 0L) RoutineSystem.get(this).runNow(id, fromLockedNotice = true)
        finish()
    }

    companion object {
        private const val EXTRA_ID = "routine_id"

        fun intent(context: Context, id: Long): Intent =
            Intent(context, RoutineRunActivity::class.java).putExtra(EXTRA_ID, id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
