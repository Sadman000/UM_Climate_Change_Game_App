package com.appengers.climatechangegameapp.services.notifications;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.appengers.climatechangegameapp.data.model.PreparednessItem;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * the scheduler in charge of the WorkManager background tasks >.<
 */
public final class PreparednessReminderScheduler {

    private static final String DAILY_WORK_NAME = "preparedness_daily_reminder";
    private static final String ITEM_WORK_PREFIX = "preparedness_item_";
    private static final String ITEM_WORK_TAG = "preparedness_item_reminder";
    private static final String IMMEDIATE_WORK_NAME = "preparedness_immediate_check";

    private PreparednessReminderScheduler() {}

    /**
     * this is to ensure that it would run periodically even if the app is closed
     */
    public static void ensureDailyReminderScheduled(@NonNull Context context) {
        Context appContext = context.getApplicationContext();
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                PreparednessReminderWorker.class,
                24, TimeUnit.HOURS
        ).build();

        WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
                DAILY_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
        );
    }

    /**
     * to schedule for the earliest upcoming due date (could be the result of expiry or next check)
     */
    public static void scheduleForItem(@NonNull Context context, @Nullable PreparednessItem item) {
        Context appContext = context.getApplicationContext();
        ensureDailyReminderScheduled(appContext);

        if (item == null || TextUtils.isEmpty(item.getId())) return;

        Date triggerDate = getEarliestTriggerDate(item.getExpiresAt(), item.getNextCheckAt());
        if (triggerDate == null) {
            cancelForItem(appContext, item.getId());
            return;
        }

        long delayMs = computeDelayUntilDayStartMs(triggerDate);
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(PreparednessReminderWorker.class)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .addTag(ITEM_WORK_TAG)
                .build();

        WorkManager.getInstance(appContext).enqueueUniqueWork(
                ITEM_WORK_PREFIX + item.getId(),
                ExistingWorkPolicy.REPLACE,
                request
        );
    }

    /**
     * this will ensure that each item will have reminders!
     * - reference to myself: keep policy is so that there wouldn't be any duplication of reminders
     */
    public static void ensureFutureItemsScheduled(@NonNull Context context,
                                                  @Nullable List<PreparednessContainerModel> containers) {
        Context appContext = context.getApplicationContext();
        ensureDailyReminderScheduled(appContext);

        if (containers == null || containers.isEmpty()) return;

        WorkManager workManager = WorkManager.getInstance(appContext);
        for (PreparednessContainerModel container : containers) {
            if (container == null || container.getItems() == null) continue;
            for (PreparednessItem item : container.getItems()) {
                if (item == null || TextUtils.isEmpty(item.getId())) continue;
                Date triggerDate = getEarliestTriggerDate(item.getExpiresAt(), item.getNextCheckAt());
                if (triggerDate == null) continue;

                long delayMs = computeDelayUntilDayStartMs(triggerDate);
                if (delayMs <= 0L) continue; // expired/overdue items alr handled by the daily check, so skip this >.<

                OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(PreparednessReminderWorker.class)
                        .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                        .addTag(ITEM_WORK_TAG)
                        .build();
                workManager.enqueueUniqueWork(
                        ITEM_WORK_PREFIX + item.getId(),
                        ExistingWorkPolicy.KEEP,
                        request
                );
            }
        }
    }

    /**
     * it will check right after the user gives permission
     * it will check and issue the notification right away~
     * - reference to myself: use this to check for expired/overdue items right after the perms was granted
     * - hey it's me in the future: ykw, initially this was just for testing stuff, but now that i thought about it, keeping this!
     */
    public static void triggerImmediateCheck(@NonNull Context context) {
        Context appContext = context.getApplicationContext();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(PreparednessReminderWorker.class)
                .build();
        WorkManager.getInstance(appContext).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
        );
    }

    public static void cancelForItem(@NonNull Context context, @Nullable String itemId) {
        if (TextUtils.isEmpty(itemId)) return;
        WorkManager.getInstance(context.getApplicationContext())
                .cancelUniqueWork(ITEM_WORK_PREFIX + itemId);
    }

    public static void cancelAllItemReminders(@NonNull Context context) {
        WorkManager.getInstance(context.getApplicationContext())
                .cancelAllWorkByTag(ITEM_WORK_TAG);
    }

    @Nullable
    private static Date getEarliestTriggerDate(@Nullable Date expiresAt, @Nullable Date nextCheckAt) {
        if (expiresAt == null) return nextCheckAt;
        if (nextCheckAt == null) return expiresAt;
        return expiresAt.before(nextCheckAt) ? expiresAt : nextCheckAt;
    }

    private static long computeDelayUntilDayStartMs(@NonNull Date targetDate) {
        Calendar now = Calendar.getInstance();
        Calendar todayStart = Calendar.getInstance();
        todayStart.set(Calendar.HOUR_OF_DAY, 0);
        todayStart.set(Calendar.MINUTE, 0);
        todayStart.set(Calendar.SECOND, 0);
        todayStart.set(Calendar.MILLISECOND, 0);

        Calendar targetMorning = Calendar.getInstance();
        targetMorning.setTime(targetDate);
        targetMorning.set(Calendar.HOUR_OF_DAY, 9);
        targetMorning.set(Calendar.MINUTE, 0);
        targetMorning.set(Calendar.SECOND, 0);
        targetMorning.set(Calendar.MILLISECOND, 0);

        // if targ date is today/earlier, fire~ AAAAA IT'S ON FIRE!?!?!?!? HELP FIRE FIRE FIRE FIRE /j
        if (!targetMorning.after(todayStart) || isSameCalendarDay(targetMorning, now)) {
            return 0L;
        }
        return Math.max(0L, targetMorning.getTimeInMillis() - now.getTimeInMillis());
    }

    private static boolean isSameCalendarDay(@NonNull Calendar a, @NonNull Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }
}
