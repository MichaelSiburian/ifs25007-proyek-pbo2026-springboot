package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDate;

/** Catatan kontribusi pemilik untuk satu transaksi yang selesai, lengkap dengan poinnya. */
public record ContributionLog(
        Integer id,
        Integer ownerId,
        Integer borrowerId,
        Integer loanId,
        String itemName,
        String itemImage,
        String borrowerName,
        LocalDate date,
        int points,
        ContributionTag tag,
        int sequence) {

    public ContributionLog withId(Integer newId) {
        return new ContributionLog(newId, ownerId, borrowerId, loanId, itemName, itemImage, borrowerName, date,
                points, tag, sequence);
    }
}
