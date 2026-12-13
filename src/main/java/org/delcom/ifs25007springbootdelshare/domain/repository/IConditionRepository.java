package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.CheckPhase;
import org.delcom.ifs25007springbootdelshare.domain.entity.ConditionCheck;
import java.util.List;
import java.util.Optional;

public interface IConditionRepository extends IRepository<ConditionCheck, Integer> {

    List<ConditionCheck> findByLoanId(Integer loanId);

    Optional<ConditionCheck> findByLoanIdAndPhase(Integer loanId, CheckPhase phase);
}
