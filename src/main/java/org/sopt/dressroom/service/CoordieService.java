package org.sopt.dressroom.service;

import org.sopt.common.s3.service.ImageDeletionService;
import org.sopt.dressroom.dto.request.CoordieCreateRequest;
import org.sopt.dressroom.dto.response.CoordieCreateResponse;
import org.sopt.dressroom.entity.Coordie;
import org.sopt.dressroom.exception.BlockedUserException;
import org.sopt.dressroom.repository.CoordieRepository;
import org.sopt.party.entity.PartyMember;
import org.sopt.party.exception.NotPartyMemberException;
import org.sopt.party.exception.PartyMemberNotFoundException;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.user.service.BlockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CoordieService {
	private final CoordieRepository coordieRepository;
	private final PartyMemberRepository partyMemberRepository;
	private final BlockService blockService;
	private final ImageDeletionService imageDeletionService;

	@Transactional
	public CoordieCreateResponse createCoordie(Long memberId, Long userId, CoordieCreateRequest request) {
		PartyMember target = getActiveMember(memberId);
		PartyMember creator = partyMemberRepository
			.findByPartyIdAndUserIdAndLeftAtIsNull(target.getParty().getId(), userId)
			.orElseThrow(() -> new NotPartyMemberException("같은 파티원에게만 코디를 만들 수 있습니다."));
		if (blockService.isBlockedBetween(userId, target.getUser().getId())) {
			throw new BlockedUserException("차단 관계인 사용자에게는 코디를 만들 수 없습니다.");
		}

		Coordie coordie = coordieRepository.save(Coordie.builder()
			.creator(creator)
			.targetUser(target)
			.title(request.title())
			.imageKey(request.imageKey())
			.build());
		return new CoordieCreateResponse(coordie.getId(), coordie.getCreatedAt());
	}

	@Transactional
	public void deleteReceivedCoordiesByPartyMemberId(Long partyMemberId) {
		var imageKeys = coordieRepository.findImageKeysByTargetUserId(partyMemberId);
		coordieRepository.deleteByTargetUserId(partyMemberId);
		imageKeys.stream().distinct().forEach(imageDeletionService::deleteImageAfterCommit);
	}

	private PartyMember getActiveMember(Long memberId) {
		return partyMemberRepository.findByIdAndLeftAtIsNull(memberId)
			.orElseThrow(() -> new PartyMemberNotFoundException("존재하지 않는 파티원입니다."));
	}
}
