package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.List;
import java.util.Optional;

public class InMemoryRatingRepository extends InMemoryRepository<Rating> implements IRatingRepository {

    public InMemoryRatingRepository() {
        super(Rating::id, Rating::withId);
    }

    @Override
    public List<Rating> findByItemId(Integer itemId) {
        return where(r -> r.itemId().equals(itemId));
    }

    @Override
    public Optional<Rating> findByLoanId(Integer loanId) {
        return firstWhere(r -> r.loanId().equals(loanId));
    }
}
