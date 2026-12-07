package com.appengers.climatechangegameapp.services.notifications;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavDeepLinkBuilder;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.appengers.climatechangegameapp.MainActivity;
import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.appengers.climatechangegameapp.data.model.PreparednessItem;
import com.appengers.climatechangegameapp.data.repository.PreparednessRepository;
import com.appengers.climatechangegameapp.ui.preparedness.PreparednessFragmentDetail;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * daily background WorkManager worker that checks all da preparedness containers and give notification when they're due
 */
public class PreparednessReminderWorker extends Worker {

    // if u open the notification settings, there would be this specified channel description
    // cool isn't it??? i feel so sigma knowing this /j
    public static final String CHANNEL_ID = "preparedness_reminders";
    private static final String CHANNEL_NAME = "Emergency Kit & Item Reminders";
    private static final String CHANNEL_DESC = "Reminders for expired kit items and due maintenance checks";

    public PreparednessReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        if (!hasNotificationPermission(context)) {
            return Result.success();
        }

        List<PreparednessContainerModel> containers = PreparednessRepository.readLocalContainersSnapshot(context);
        if (containers.isEmpty()) {
            return Result.success();
        }

        // to check that all preexistin items alr have scheduled checking
        PreparednessReminderScheduler.ensureFutureItemsScheduled(context, containers);

        ensureNotificationChannel(context);
        Date endOfToday = getEndOfToday();

        for (PreparednessContainerModel container : containers) {
            if (container == null || container.getItems() == null || TextUtils.isEmpty(container.getId())) {
                continue;
            }

            List<String> expiredNames = new ArrayList<>();
            List<String> dueNames = new ArrayList<>();

            for (PreparednessItem item : container.getItems()) {
                if (item == null) continue;
                String itemName = !TextUtils.isEmpty(item.getName()) ? item.getName() : "Item";

                if (item.getExpiresAt() != null && !item.getExpiresAt().after(endOfToday)) {
                    expiredNames.add(itemName);
                } else if (item.getNextCheckAt() != null && !item.getNextCheckAt().after(endOfToday)) {
                    dueNames.add(itemName);
                }
            }

            if (!expiredNames.isEmpty() || !dueNames.isEmpty()) {
                postContainerReminder(context, container, expiredNames, dueNames);
            }
        }

        return Result.success();
    }

    private void postContainerReminder(@NonNull Context context, @NonNull PreparednessContainerModel container, @NonNull List<String> expiredNames, @NonNull List<String> dueNames) {
        StringBuilder summary = new StringBuilder();
        if (!expiredNames.isEmpty()) {
            summary.append(expiredNames.size())
                    .append(expiredNames.size() == 1 ? " item expired/expiring today" : " items expired/expiring today");
        }
        if (!dueNames.isEmpty()) {
            if (summary.length() > 0) summary.append(" • ");
            summary.append(dueNames.size())
                    .append(dueNames.size() == 1 ? " check due" : " checks due");
        }

        List<String> combined = new ArrayList<>();
        combined.addAll(expiredNames);
        combined.addAll(dueNames);
        String detailLine = TextUtils.join(", ", combined.subList(0, Math.min(combined.size(), 3)));
        if (combined.size() > 3) {
            detailLine += " +" + (combined.size() - 3) + " more";
        }

        Bundle args = new Bundle();
        args.putString(PreparednessFragmentDetail.ARG_CONTAINER_ID, container.getId());

        // now, now~ this is the deeplink i mentioned!
        // so this will open the fragment detail and give the args of the container id to be opened!
        Intent[] intents = new NavDeepLinkBuilder(context)
                .setComponentName(MainActivity.class)
                .setGraph(R.navigation.nav_graph)
                .setDestination(R.id.preparednessFragmentDetail)
                .setArguments(args)
                .createTaskStackBuilder()
                .getIntents();

        int notificationId = container.getId().hashCode();
        PendingIntent pendingIntent = PendingIntent.getActivities(
                context,
                notificationId,
                intents,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_personal_bag)
                .setContentTitle("Your Emergency Kit Bag Needs Action")
                .setContentText(summary.toString())
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText(summary + "\n" + detailLine))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build());
        }
    }

    private static Date getEndOfToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }

    private static boolean hasNotificationPermission(@NonNull Context context) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private static void ensureNotificationChannel(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) return;
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager.IMPORTANCE_DEFAULT
                );
                channel.setDescription(CHANNEL_DESC);
                manager.createNotificationChannel(channel);
            }
        }
    }
}
