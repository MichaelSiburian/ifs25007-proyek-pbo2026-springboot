package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.Comparator;
import java.util.List;

public class InMemoryAiSearchRepository extends InMemoryRepository<AiSearchRecord>
        implements IAiSearchRepository {

    public InMemoryAiSearchRepository() {
        super(AiSearchRecord::id, AiSearchRecord::withId);
    }

    @Override
    public List<AiSearchRecord> findByUserId(Integer userId) {
        return where(a -> a.userId().equals(userId)).stream()
                .sorted(Comparator.comparing(AiSearchRecord::id).reversed())
                .toList();
    }
}
