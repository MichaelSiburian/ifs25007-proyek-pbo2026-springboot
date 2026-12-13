package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.ContributionLog;
import java.util.List;

public interface IContributionRepository extends IRepository<ContributionLog, Integer> {

    /** Log kontribusi pemilik, yang terbaru di atas. */
    List<ContributionLog> findByOwnerId(Integer ownerId);
}
