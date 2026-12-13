package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.AiSearchRecord;
import java.util.List;

public interface IAiSearchRepository extends IRepository<AiSearchRecord, Integer> {

    List<AiSearchRecord> findByUserId(Integer userId);
}
