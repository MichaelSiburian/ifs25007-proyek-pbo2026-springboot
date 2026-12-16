package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.List;
import java.util.function.Supplier;

public class InMemoryLoanRepository extends InMemoryRepository<Loan> implements ILoanRepository {

    public InMemoryLoanRepository() {
        super(Loan::id, Loan::withId);
    }

    @Override
    public List<Loan> findByUserId(Integer userId) {
        return where(l -> l.involves(userId));
    }

    @Override
    public List<Loan> findByItemId(Integer itemId) {
        return where(l -> l.itemId().equals(itemId));
    }

    @Override
    public synchronized <T> T atomically(Supplier<T> work) {
        return work.get();
    }
}
