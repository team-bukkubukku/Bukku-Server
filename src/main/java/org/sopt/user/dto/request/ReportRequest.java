package org.sopt.user.dto.request;

import org.sopt.user.entity.ReportTargetType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReportRequest(
	@NotNull(message = "신고 대상 유형은 필수입니다.")
	ReportTargetType targetType,

	@NotNull(message = "신고 대상 ID는 필수입니다.")
	Long targetId
) {
}
