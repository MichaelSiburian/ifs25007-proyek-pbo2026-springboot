package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Laporan barang rusak atau hilang beserta bukti foto. */
public record Report(
        Integer id,
        Integer userId,
        ReportType type,
        String itemName,
        String chronology,
        LocalDate incidentDate,
        String location,
        List<String> photos,
        ReportStatus status,
        String resolution,
        LocalDateTime createdAt) {

    public Report withId(Integer newId) {
        return new Report(newId, userId, type, itemName, chronology, incidentDate, location, photos, status,
                resolution, createdAt);
    }

    public Report withStatus(ReportStatus newStatus, String newResolution) {
        return new Report(id, userId, type, itemName, chronology, incidentDate, location, photos, newStatus,
                newResolution, createdAt);
    }
}
