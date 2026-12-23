package org.sopt.user.repository;

import java.util.Collection;

import org.sopt.user.entity.Report;
import org.sopt.user.entity.ReportTargetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ReportRepository extends JpaRepository<Report, Long> {
	@Modifying
	@Query("delete from Report r where r.reporter.id = :userId")
	void deleteByReporterId(Long userId);

	@Modifying
	@Query("delete from Report r where r.targetType = :targetType and r.targetId in :targetIds")
	void deleteByTargetTypeAndTargetIds(ReportTargetType targetType, Collection<Long> targetIds);
}
