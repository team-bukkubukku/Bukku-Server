package org.sopt.party.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import org.sopt.common.s3.service.ImageDeletionService;
import org.sopt.dressroom.repository.CoordieRepository;
import org.sopt.dressroom.repository.GuestbookRepository;
import org.sopt.dressroom.service.CoordieService;
import org.sopt.dressroom.service.GuestbookService;
import org.sopt.party.entity.PartyMember;
import org.sopt.party.exception.PartyMemberNotFoundException;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.user.entity.ReportTargetType;
import org.sopt.user.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PartyMemberService {
	private final PartyMemberRepository partyMemberRepository;
	private final CoordieRepository coordieRepository;
	private final GuestbookRepository guestbookRepository;
	private final CoordieService coordieService;
	private final GuestbookService guestbookService;
	private final ReportRepository reportRepository;
	private final ImageDeletionService imageDeletionService;

	@Transactional
	public void leaveParty(Long userId, Long partyId) {
		PartyMember member = partyMemberRepository.findByPartyIdAndUserIdAndLeftAtIsNull(partyId, userId)
			.orElseThrow(PartyMemberNotFoundException::new);
		deleteReceivedContent(member.getId());
		deleteProfileImages(member);
		member.leave(LocalDateTime.now());
	}

	private void deleteProfileImages(PartyMember member) {
		Stream.of(member.getProfileImageKey(), member.getDefaultCoordieImageKey())
			.filter(key -> key != null && !key.isBlank())
			.distinct()
			.forEach(imageDeletionService::deleteImageAfterCommit);
	}

	private void deleteReceivedContent(Long memberId) {

		List<Long> coordieIds = coordieRepository.findIdsByTargetUserId(memberId);
		if (!coordieIds.isEmpty()) {
			reportRepository.deleteByTargetTypeAndTargetIds(ReportTargetType.COORDIE, coordieIds);
		}
		List<Long> guestbookIds = guestbookRepository.findIdsByTargetId(memberId);
		if (!guestbookIds.isEmpty()) {
			reportRepository.deleteByTargetTypeAndTargetIds(ReportTargetType.GUESTBOOK, guestbookIds);
		}

		coordieService.deleteReceivedCoordiesByPartyMemberId(memberId);
		guestbookService.deleteReceivedGuestbooksByPartyMemberId(memberId);
	}

	@Transactional
	public void leaveAllParties(Long userId) {
		List<Long> partyIds = partyMemberRepository.findAllByUserIdAndLeftAtIsNull(userId)
			.stream()
			.map(member -> member.getParty().getId())
			.toList();
		for (Long partyId : partyIds) {
			leaveParty(userId, partyId);
		}
	}

	@Transactional
	public void deleteUserDataForWithdraw(Long userId) {
		partyMemberRepository.findAllByUserId(userId)
			.forEach(member -> {
				if (member.getLeftAt() != null) {
					deleteReceivedContent(member.getId());
					deleteProfileImages(member);
					member.clearProfile();
				}
			});
	}
}
