package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import java.util.List;

public interface ILoanRepository extends IRepository<Loan, Integer> {

    /** Transaksi di mana pengguna menjadi pemilik atau peminjam. */
    List<Loan> findByUserId(Integer userId);

    List<Loan> findByItemId(Integer itemId);
}
