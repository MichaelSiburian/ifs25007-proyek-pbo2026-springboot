package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import java.util.List;
import java.util.Optional;

public interface IItemRepository extends IRepository<Item, Integer> {

    List<Item> findByOwnerId(Integer ownerId);

    /**
     * Membaca barang sambil mengunci barisnya sampai transaksi berjalan selesai, sehingga proses lain pada barang
     * yang sama menunggu. Dipakai di dalam {@link ILoanRepository#atomically} untuk menyerialkan alur pinjam.
     */
    Optional<Item> lockById(Integer id);
}
