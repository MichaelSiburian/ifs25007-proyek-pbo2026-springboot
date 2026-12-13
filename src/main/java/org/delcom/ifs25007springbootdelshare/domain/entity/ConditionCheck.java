package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDateTime;
import java.util.List;

/** Dokumentasi kondisi barang (foto + penilaian) saat diambil atau dikembalikan. */
public record ConditionCheck(
        Integer id,
        Integer loanId,
        CheckPhase phase,
        ConditionLevel level,
        String note,
        List<String> photos,
        LocalDateTime createdAt) {

    public ConditionCheck withId(Integer newId) {
        return new ConditionCheck(newId, loanId, phase, level, note, photos, createdAt);
    }
}
