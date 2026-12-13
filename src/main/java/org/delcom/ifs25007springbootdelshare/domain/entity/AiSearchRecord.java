package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDateTime;

/** Riwayat pencarian AI yang disimpan pengguna. */
public record AiSearchRecord(
        Integer id,
        Integer userId,
        String prodi,
        String angkatan,
        String courses,
        String story,
        String neededWhen,
        String suggestions,
        LocalDateTime createdAt) {

    public AiSearchRecord withId(Integer newId) {
        return new AiSearchRecord(newId, userId, prodi, angkatan, courses, story, neededWhen, suggestions,
                createdAt);
    }
}
