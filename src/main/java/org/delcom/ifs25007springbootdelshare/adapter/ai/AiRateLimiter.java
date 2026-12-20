package org.delcom.ifs25007springbootdelshare.adapter.ai;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

/**
 * Pembatas laju pemakaian AI: jendela geser per pengguna (per jam) dan anggaran harian untuk seluruh aplikasi.
 * Disimpan di memori, jadi berlaku per instance aplikasi dan kembali nol saat aplikasi dihidupkan ulang.
 */
public class AiRateLimiter {

    private static final Duration WINDOW = Duration.ofHours(1);
    private static final int SYSTEM_USER = -1;

    private final int perUserPerHour;
    private final int dailyBudget;
    private final Clock clock;
    private final Map<Integer, ArrayDeque<Instant>> windows = new HashMap<>();
    private LocalDate day;
    private int usedToday;

    public AiRateLimiter(int perUserPerHour, int dailyBudget, Clock clock) {
        if (perUserPerHour < 1 || dailyBudget < 1) {
            throw new IllegalArgumentException("Batas pemakaian AI harus lebih dari nol.");
        }
        this.perUserPerHour = perUserPerHour;
        this.dailyBudget = dailyBudget;
        this.clock = clock;
    }

    /** Mencoba memakai satu jatah; true bila diizinkan. Tidak memakai jatah apa pun bila ditolak. */
    public synchronized boolean tryAcquire(Integer userId) {
        Instant now = clock.instant();
        LocalDate today = LocalDate.now(clock);
        if (!today.equals(day)) {
            day = today;
            usedToday = 0;
        }
        if (usedToday >= dailyBudget) {
            return false;
        }
        ArrayDeque<Instant> window = windows.computeIfAbsent(userId == null ? SYSTEM_USER : userId,
                k -> new ArrayDeque<>());
        while (!window.isEmpty() && !window.peekFirst().isAfter(now.minus(WINDOW))) {
            window.removeFirst();
        }
        if (window.size() >= perUserPerHour) {
            return false;
        }
        window.addLast(now);
        usedToday++;
        return true;
    }
}
