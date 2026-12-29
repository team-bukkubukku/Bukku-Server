package org.sopt.user.service;

import org.sopt.clothes.repository.ClothesRepository;
import org.sopt.dressroom.repository.CoordieRepository;
import org.sopt.dressroom.repository.GuestbookRepository;
import org.sopt.user.entity.Report;
import org.sopt.user.entity.ReportTargetType;
import org.sopt.user.entity.User;
import org.sopt.user.exception.ReportTargetNotFoundException;
import org.sopt.user.exception.SelfReportException;
import org.sopt.user.exception.UserNotFoundException;
import org.sopt.user.repository.ReportRepository;
import org.sopt.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportService {
	private final UserRepository userRepository;
	private final ReportRepository reportRepository;
	private final CoordieRepository coordieRepository;
	private final GuestbookRepository guestbookRepository;
	private final ClothesRepository clothesRepository;

	@Transactional
	public void createReport(Long userId, ReportTargetType targetType, Long targetId) {
		User reporter = userRepository.findByIdAndDeletedAtIsNull(userId)
			.orElseThrow(UserNotFoundException::new);
		User owner = findTargetOwner(targetType, targetId);
		if (owner != null && userId.equals(owner.getId())) {
			throw new SelfReportException();
		}

		reportRepository.save(Report.builder()
			.reporter(reporter)
			.targetType(targetType)
			.targetId(targetId)
			.build());
	}

	private User findTargetOwner(ReportTargetType targetType, Long targetId) {
		return switch (targetType) {
			case USER -> userRepository.findByIdAndDeletedAtIsNull(targetId)
				.orElseThrow(ReportTargetNotFoundException::new);
			case COORDIE -> coordieRepository.findById(targetId)
				.orElseThrow(ReportTargetNotFoundException::new).getCreator().getUser();
			case GUESTBOOK -> guestbookRepository.findById(targetId)
				.orElseThrow(ReportTargetNotFoundException::new).getAuthor().getUser();
		};
	}
}
