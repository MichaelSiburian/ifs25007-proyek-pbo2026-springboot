package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.Comparator;
import java.util.List;

public class InMemoryReportRepository extends InMemoryRepository<Report> implements IReportRepository {

    public InMemoryReportRepository() {
        super(Report::id, Report::withId);
    }

    @Override
    public List<Report> findByUserId(Integer userId) {
        return where(r -> r.userId().equals(userId)).stream()
                .sorted(Comparator.comparing(Report::id).reversed())
                .toList();
    }
}
