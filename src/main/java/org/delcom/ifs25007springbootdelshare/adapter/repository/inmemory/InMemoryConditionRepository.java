package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.List;
import java.util.Optional;

public class InMemoryConditionRepository extends InMemoryRepository<ConditionCheck>
        implements IConditionRepository {

    public InMemoryConditionRepository() {
        super(ConditionCheck::id, ConditionCheck::withId);
    }

    @Override
    public List<ConditionCheck> findByLoanId(Integer loanId) {
        return where(c -> c.loanId().equals(loanId));
    }

    @Override
    public Optional<ConditionCheck> findByLoanIdAndPhase(Integer loanId, CheckPhase phase) {
        return firstWhere(c -> c.loanId().equals(loanId) && c.phase() == phase);
    }
}
