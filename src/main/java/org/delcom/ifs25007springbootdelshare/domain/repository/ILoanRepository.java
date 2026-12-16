package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import java.util.List;
import java.util.function.Supplier;

public interface ILoanRepository extends IRepository<Loan, Integer> {

    /** Transaksi di mana pengguna menjadi pemilik atau peminjam. */
    List<Loan> findByUserId(Integer userId);

    List<Loan> findByItemId(Integer itemId);

    /**
     * Menjalankan {@code work} sebagai satu transaksi: semua perubahan di dalamnya (transaksi pinjam, status barang,
     * notifikasi, poin) tersimpan bersama atau dibatalkan semuanya bila terjadi error.
     */
    <T> T atomically(Supplier<T> work);
}
