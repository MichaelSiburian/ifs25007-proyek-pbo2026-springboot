package org.delcom.ifs25007springbootdelshare.config;

import org.delcom.ifs25007springbootdelshare.usecase.ReminderUseCase;
import org.springframework.scheduling.annotation.Scheduled;

/** Menjalankan pengingat batas kembali secara berkala. */
public class ReminderJob {

    private static final long ONE_HOUR_MS = 3_600_000L;

    private final ReminderUseCase reminders;

    public ReminderJob(ReminderUseCase reminders) {
        this.reminders = reminders;
    }

    @Scheduled(fixedDelay = ONE_HOUR_MS, initialDelay = 60_000L)
    public int run() {
        return reminders.run();
    }
}
