package com.example.travelplanner

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.await
import androidx.work.workDataOf
import com.example.travelplanner.data.account.AccountIdentity
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.data.trip.TripSummary
import com.example.travelplanner.data.trip.planReminders
import com.example.travelplanner.data.trip.reminderDelay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Clock
import kotlin.time.toJavaDuration
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone

// Manifest.permission has this name only from Android 13. ContextCompat handles older versions.
internal const val NotificationPermission = "android.permission.POST_NOTIFICATIONS"
private const val GuestOwner = "guest"
private const val AccountTag = "account-trip-reminder"
private const val ChannelId = "trip_reminders"
private const val NotificationId = 1
private const val NameInput = "name"
private const val PlaceInput = "placeId"
private const val StartInput = "startEpochDay"

private val Context.reminderStore by preferencesDataStore("trip_reminders")
private val PermissionAsked = booleanPreferencesKey("permission_asked")

// Every profile has its own database, so trip 1 can exist for the guest and for each account.
private fun reminderName(owner: String, tripId: Long) = "$owner/$tripId"

private fun Preferences.handledBy(owner: String): Map<Long, Long> = asMap().entries.mapNotNull { (key, value) ->
    val tripId = key.name.removePrefix("$owner/").takeIf { it != key.name }?.toLongOrNull()
    if (tripId != null && value is Long) tripId to value else null
}.toMap()

private fun Context.canNotify() =
    ContextCompat.checkSelfPermission(this, NotificationPermission) == PackageManager.PERMISSION_GRANTED

/** Keeps one pending notification for every upcoming trip of the active profile. */
internal class TripReminders(context: Context) {
    private val app = context.applicationContext
    private val work = WorkManager.getInstance(app)
    private val notifications = NotificationManagerCompat.from(app)

    /** Schedules, moves and cancels reminders to match [trips]. Returns true when a trip is still ahead. */
    suspend fun update(account: AccountIdentity?, trips: List<TripSummary>): Boolean {
        val owner = account?.accountId ?: GuestOwner
        val handled = app.reminderStore.data.first().handledBy(owner)
        val plan = planReminders(handled, trips, Clock.System.now(), TimeZone.currentSystemDefault())
        for (tripId in plan.cancel) cancel(reminderName(owner, tripId))
        for ((trip, delay) in plan.schedule) {
            val name = reminderName(owner, trip.id)
            notifications.cancel(name, NotificationId)
            // Record this first. A worker without permission removes the entry so the reminder can be tried again.
            app.reminderStore.edit { it[longPreferencesKey(name)] = trip.startEpochDay }
            val request = OneTimeWorkRequestBuilder<TripReminderWorker>()
                .setInitialDelay(delay.toJavaDuration())
                .setInputData(
                    workDataOf(NameInput to name, PlaceInput to trip.placeId, StartInput to trip.startEpochDay),
                )
                .apply { if (account != null) addTag(AccountTag) }
                .build()
            work.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request).await()
        }
        return plan.hasUpcomingTrip
    }

    /** After sign-out, the phone must not show trips from a private account. */
    suspend fun clearAccounts() {
        work.cancelAllWorkByTag(AccountTag).await()
        val names = app.reminderStore.data.first().asMap().keys.map { it.name }
            .filter { '/' in it && !it.startsWith("$GuestOwner/") }
        for (name in names) cancel(name)
    }

    /** True once, when Android needs the traveler's permission. Later changes are made in Android settings. */
    suspend fun claimPermissionRequest(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || app.canNotify()) return false
        if (app.reminderStore.data.first()[PermissionAsked] == true) return false
        app.reminderStore.edit { it[PermissionAsked] = true }
        return true
    }

    private suspend fun cancel(name: String) {
        work.cancelUniqueWork(name).await()
        notifications.cancel(name, NotificationId)
        app.reminderStore.edit { it.remove(longPreferencesKey(name)) }
    }
}

class TripReminderWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val name = inputData.getString(NameInput) ?: return Result.failure()
        val destination = inputData.getString(PlaceInput)?.let(TripDestination::resolve) ?: return Result.failure()
        val start = inputData.getLong(StartInput, Long.MIN_VALUE)
        // The phone may have been off until the trip began.
        if (reminderDelay(start, Clock.System.now(), TimeZone.currentSystemDefault()) == null) return Result.success()
        if (!applicationContext.canNotify()) {
            applicationContext.reminderStore.edit { it.remove(longPreferencesKey(name)) }
            return Result.success()
        }
        show(name, destination.name, start)
        return Result.success()
    }

    private fun show(name: String, destination: String, startEpochDay: Long) {
        val localized = applicationContext.withAppLanguage()
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                ChannelId, localized.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = localized.getString(R.string.reminder_channel_description) },
        )
        val date = LocalDate.ofEpochDay(startEpochDay).format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(localized.resources.configuration.locales[0]),
        )
        val text = localized.getString(R.string.reminder_text, date)
        // The launcher intent returns to the screen that is already open.
        val open = applicationContext.packageManager.getLaunchIntentForPackage(applicationContext.packageName)?.let {
            PendingIntent.getActivity(applicationContext, 0, it, PendingIntent.FLAG_IMMUTABLE)
        }
        val notification = NotificationCompat.Builder(applicationContext, ChannelId)
            .setSmallIcon(R.drawable.ic_trip_reminder)
            .setContentTitle(localized.getString(R.string.reminder_title, destination))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify(name, NotificationId, notification)
    }
}
