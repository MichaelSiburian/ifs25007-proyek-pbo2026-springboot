package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.Rating;
import java.util.List;
import java.util.Optional;

public interface IRatingRepository extends IRepository<Rating, Integer> {

    List<Rating> findByItemId(Integer itemId);

    Optional<Rating> findByLoanId(Integer loanId);
}
