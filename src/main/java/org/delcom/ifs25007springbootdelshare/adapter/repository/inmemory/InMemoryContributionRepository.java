package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.Comparator;
import java.util.List;

public class InMemoryContributionRepository extends InMemoryRepository<ContributionLog>
        implements IContributionRepository {

    public InMemoryContributionRepository() {
        super(ContributionLog::id, ContributionLog::withId);
    }

    @Override
    public List<ContributionLog> findByOwnerId(Integer ownerId) {
        return where(c -> c.ownerId().equals(ownerId)).stream()
                .sorted(Comparator.comparing(ContributionLog::id).reversed())
                .toList();
    }
}
