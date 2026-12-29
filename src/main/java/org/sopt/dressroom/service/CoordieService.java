package org.sopt.dressroom.service;

import java.util.List;

import org.sopt.common.s3.service.ImageDeletionService;
import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.dressroom.dto.request.CoordieCreateRequest;
import org.sopt.dressroom.dto.response.CoordieCreateResponse;
import org.sopt.dressroom.dto.response.CoordieListResponse;
import org.sopt.dressroom.entity.Coordie;
import org.sopt.dressroom.exception.BlockedUserException;
import org.sopt.dressroom.exception.CoordieDeleteForbiddenException;
import org.sopt.dressroom.exception.CoordieNotFoundException;
import org.sopt.dressroom.exception.SelfCoordieException;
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
	private final ImageStorageService imageStorageService;

	@Transactional
	public CoordieCreateResponse createCoordie(Long memberId, Long userId, CoordieCreateRequest request) {
		PartyMember target = getActiveMember(memberId);
		PartyMember creator = partyMemberRepository
			.findByPartyIdAndUserIdAndLeftAtIsNull(target.getParty().getId(), userId)
			.orElseThrow(() -> new NotPartyMemberException("같은 파티 멤버에게만 코디를 만들 수 있습니다."));
		Long targetUserId = target.getUser().getId();
		if (targetUserId.equals(userId)) {
			throw new SelfCoordieException();
		}
		if (blockService.isBlockedBetween(userId, targetUserId)) {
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

	@Transactional(readOnly = true)
	public CoordieListResponse getCoordies(Long memberId, Long userId) {
		PartyMember owner = getActiveMember(memberId);
		if (!partyMemberRepository.existsByParty_IdAndUser_IdAndLeftAtIsNull(owner.getParty().getId(), userId)) {
			throw new NotPartyMemberException("같은 파티 멤버의 드레스룸만 볼 수 있습니다.");
		}
		Long ownerUserId = owner.getUser().getId();
		if (blockService.isBlockedBetween(userId, ownerUserId)) {
			throw new BlockedUserException("차단 관계인 사용자의 드레스룸은 볼 수 없습니다.");
		}

		boolean isMine = ownerUserId.equals(userId);
		List<CoordieListResponse.CoordieItemResponse> coordies = coordieRepository
			.findAllVisibleByTargetUserId(memberId, userId).stream()
			.map(coordie -> toResponse(coordie, userId, isMine))
			.toList();
		return new CoordieListResponse(isMine, coordies.size(), coordies);
	}

	@Transactional
	public void deleteCoordie(Long coordieId, Long userId) {
		Coordie coordie = coordieRepository.findById(coordieId).orElseThrow(CoordieNotFoundException::new);
		boolean isCreator = coordie.getCreator().getUser().getId().equals(userId);
		boolean isReceiver = coordie.getTargetUser().getUser().getId().equals(userId);
		if (!isCreator && !isReceiver) {
			throw new CoordieDeleteForbiddenException();
		}

		coordieRepository.delete(coordie);
		imageDeletionService.deleteImageAfterCommit(coordie.getImageKey());
	}

	@Transactional
	public void deleteReceivedCoordiesByPartyMemberId(Long partyMemberId) {
		var imageKeys = coordieRepository.findImageKeysByTargetUserId(partyMemberId);
		coordieRepository.deleteByTargetUserId(partyMemberId);
		imageKeys.stream().distinct().forEach(imageDeletionService::deleteImageAfterCommit);
	}

	private PartyMember getActiveMember(Long memberId) {
		return partyMemberRepository.findByIdAndLeftAtIsNull(memberId)
			.orElseThrow(() -> new PartyMemberNotFoundException("존재하지 않는 파티 멤버입니다."));
	}

	private CoordieListResponse.CoordieItemResponse toResponse(Coordie coordie, Long userId, boolean isMine) {
		PartyMember creator = coordie.getCreator();
		return new CoordieListResponse.CoordieItemResponse(
			coordie.getId(),
			coordie.getTitle(),
			imageStorageService.getImageUrl(coordie.getImageKey()),
			creator.getId(),
			creator.getNickname(),
			creator.getLeftAt() == null,
			isMine || creator.getUser().getId().equals(userId),
			coordie.getCreatedAt()
		);
	}
}
