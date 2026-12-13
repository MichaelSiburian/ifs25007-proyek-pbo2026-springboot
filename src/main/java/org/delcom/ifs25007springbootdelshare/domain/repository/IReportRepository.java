package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.Report;
import java.util.List;

public interface IReportRepository extends IRepository<Report, Integer> {

    List<Report> findByUserId(Integer userId);
}
