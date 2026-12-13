package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDateTime;

/** Rating bintang dari peminjam/penerima untuk barang pada transaksi yang sudah selesai. */
public record Rating(Integer id, Integer itemId, Integer loanId, Integer userId, int stars, LocalDateTime createdAt) {

    public Rating withId(Integer newId) {
        return new Rating(newId, itemId, loanId, userId, stars, createdAt);
    }
}
