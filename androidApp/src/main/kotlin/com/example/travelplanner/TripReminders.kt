package com.example.travelplanner

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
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
import com.example.travelplanner.data.trip.ReminderDelivery
import com.example.travelplanner.data.trip.TripDestination
import com.example.travelplanner.data.trip.TripSummary
import com.example.travelplanner.data.trip.parseReminderTag
import com.example.travelplanner.data.trip.planReminders
import com.example.travelplanner.data.trip.readTrip
import com.example.travelplanner.data.trip.reminderDelivery
import com.example.travelplanner.data.trip.reminderTag
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Clock
import kotlin.time.toJavaDuration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone

// Manifest.permission has this name only from Android 13. Older versions never ask for it.
internal const val NotificationPermission = "android.permission.POST_NOTIFICATIONS"
private const val GuestOwner = "guest"
private const val AccountTag = "account-trip-reminder"
private const val ChannelId = "trip_reminders"
private const val NotificationId = 1
private const val OwnerInput = "owner"
private const val TripInput = "tripId"
private const val StartInput = "startEpochDay"

// Holds the reminders that were already shown, as reminder name to start day. WorkManager knows the queued ones.
private val Context.reminderStore by preferencesDataStore("trip_reminders")
private val PermissionAsked = booleanPreferencesKey("permission_asked")

// Every profile has its own database, so trip 1 can exist for the guest and for each account.
private fun reminderName(owner: String, tripId: Long) = "$owner/$tripId"
private fun ownerTag(owner: String) = "trip-reminder:$owner"

// The screen and the worker share this lock, so a reminder cannot appear while it is being moved or cancelled.
private val reminderLock = Mutex()

private fun Preferences.shownFor(owner: String): Map<Long, Long> = asMap().entries.mapNotNull { (key, value) ->
    val tripId = key.name.removePrefix("$owner/").takeIf { it != key.name }?.toLongOrNull()
    if (tripId != null && value is Long) tripId to value else null
}.toMap()

// Follows the notification switch in Android settings on every version, and the runtime permission from Android 13.
private fun Context.canNotify() = NotificationManagerCompat.from(this).areNotificationsEnabled()

/** Keeps one pending notification for every upcoming trip of the active profile. */
internal class TripReminders(context: Context) {
    private val app = context.applicationContext
    private val work = WorkManager.getInstance(app)
    private val notifications = NotificationManagerCompat.from(app)

    /** Schedules, moves and cancels reminders to match [trips]. Returns true when a trip is still ahead. */
    suspend fun update(account: AccountIdentity?, trips: List<TripSummary>): Boolean = reminderLock.withLock {
        val owner = account?.accountId ?: GuestOwner
        // Ask WorkManager instead of keeping a copy, which would be wrong if the app closed before queueing the work.
        val queued = work.getWorkInfosByTagFlow(ownerTag(owner)).first()
            .filterNot { it.state.isFinished }
            .mapNotNull { info -> info.tags.firstNotNullOfOrNull(::parseReminderTag) }
            .toMap()
        val shown = app.reminderStore.data.first().shownFor(owner)
        val zone = TimeZone.currentSystemDefault()
        val plan = planReminders(queued, shown, trips, Clock.System.now(), zone)
        for (tripId in plan.cancel) cancel(reminderName(owner, tripId))
        for ((trip, delay) in plan.schedule) {
            val name = reminderName(owner, trip.id)
            notifications.cancel(name, NotificationId)
            val request = OneTimeWorkRequestBuilder<TripReminderWorker>()
                .setInitialDelay(delay.toJavaDuration())
                .setInputData(
                    workDataOf(OwnerInput to owner, TripInput to trip.id, StartInput to trip.startEpochDay),
                )
                .addTag(ownerTag(owner))
                .addTag(reminderTag(trip.id, trip.startEpochDay, zone))
                .apply { if (account != null) addTag(AccountTag) }
                .build()
            work.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request).await()
        }
        plan.hasUpcomingTrip
    }

    /** After sign-out, the phone must not show trips from a private account. */
    suspend fun clearAccounts() = reminderLock.withLock {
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
    override suspend fun doWork(): Result = reminderLock.withLock {
        val owner = inputData.getString(OwnerInput) ?: return Result.failure()
        val start = inputData.getLong(StartInput, Long.MIN_VALUE)
        // The app may have closed after sign-out, or after the trip was moved or deleted, but before it could cancel
        // this reminder. Check what is stored now, so an old or private trip is never shown.
        val vault = SessionVault(applicationContext)
        val account = if (owner == GuestOwner) null else {
            withContext(Dispatchers.IO) { vault.withSignedInAccount { it } }
                ?.takeIf { it.accountId == owner } ?: return Result.success()
        }
        val trip = readTrip(applicationContext, account, inputData.getLong(TripInput, 0L))
        if (trip == null || trip.startEpochDay != start) return Result.success()
        // Without a record, the next update tries again. By then the traveler may have allowed notifications.
        if (!applicationContext.canNotify()) return Result.success()
        val destination = TripDestination.resolve(trip.placeId) ?: return Result.failure()
        val name = reminderName(owner, trip.id)
        // Room can suspend while the user signs out. Recheck inside the vault lock and post before releasing it.
        fun deliver(active: AccountIdentity?): ReminderDelivery {
            val decision = reminderDelivery(
                account?.accountId, active?.accountId, start, Clock.System.now(), TimeZone.currentSystemDefault(),
            )
            if (decision == ReminderDelivery.SHOW) show(name, destination.name, start)
            return decision
        }
        val delivery = if (account == null) deliver(null) else withContext(Dispatchers.IO) {
            vault.withSignedInAccount(::deliver)
        }
        when (delivery) {
            ReminderDelivery.SKIP -> Result.success()
            ReminderDelivery.RETRY -> Result.retry()
            ReminderDelivery.SHOW -> {
                applicationContext.reminderStore.edit { it[longPreferencesKey(name)] = start }
                Result.success()
            }
        }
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
