package org.sopt.dressroom.service;

import java.util.List;

import org.sopt.dressroom.dto.request.GuestbookCreateRequest;
import org.sopt.dressroom.dto.request.GuestbookUpdateRequest;
import org.sopt.dressroom.dto.response.GuestbookCreateResponse;
import org.sopt.dressroom.dto.response.GuestbookListResponse;
import org.sopt.dressroom.dto.response.GuestbookUpdateResponse;
import org.sopt.dressroom.entity.Guestbook;
import org.sopt.dressroom.exception.BlockedUserException;
import org.sopt.dressroom.exception.GuestbookDeleteForbiddenException;
import org.sopt.dressroom.exception.GuestbookNotFoundException;
import org.sopt.dressroom.exception.GuestbookUpdateForbiddenException;
import org.sopt.dressroom.repository.GuestbookRepository;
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
public class GuestbookService {
	private final GuestbookRepository guestbookRepository;
	private final PartyMemberRepository partyMemberRepository;
	private final BlockService blockService;

	@Transactional
	public GuestbookCreateResponse createGuestbook(Long memberId, Long userId, GuestbookCreateRequest request) {
		PartyMember target = getActiveMember(memberId);
		PartyMember author = partyMemberRepository
			.findByPartyIdAndUserIdAndLeftAtIsNull(target.getParty().getId(), userId)
			.orElseThrow(() -> new NotPartyMemberException("같은 파티 멤버의 드레스룸에만 방명록을 남길 수 있습니다."));
		if (blockService.isBlockedBetween(userId, target.getUser().getId())) {
			throw new BlockedUserException("차단 관계인 사용자에게는 방명록을 남길 수 없습니다.");
		}

		Guestbook guestbook = guestbookRepository.save(Guestbook.builder()
			.author(author)
			.target(target)
			.content(request.content())
			.build());
		return new GuestbookCreateResponse(guestbook.getId(), guestbook.getCreatedAt());
	}

	@Transactional(readOnly = true)
	public GuestbookListResponse getGuestbooks(Long memberId, Long userId) {
		PartyMember owner = getActiveMember(memberId);
		if (!partyMemberRepository.existsByParty_IdAndUser_IdAndLeftAtIsNull(owner.getParty().getId(), userId)) {
			throw new NotPartyMemberException("같은 파티 멤버의 드레스룸만 볼 수 있습니다.");
		}
		Long ownerUserId = owner.getUser().getId();
		if (blockService.isBlockedBetween(userId, ownerUserId)) {
			throw new BlockedUserException("차단 관계인 사용자의 드레스룸은 볼 수 없습니다.");
		}

		boolean isMine = ownerUserId.equals(userId);
		List<GuestbookListResponse.GuestbookItemResponse> guestbooks = guestbookRepository
			.findAllVisibleByTargetId(memberId, userId).stream()
			.map(guestbook -> toResponse(guestbook, userId, isMine))
			.toList();
		return new GuestbookListResponse(isMine, guestbooks.size(), guestbooks);
	}

	@Transactional
	public GuestbookUpdateResponse updateGuestbook(Long guestbookId, Long userId, GuestbookUpdateRequest request) {
		Guestbook guestbook = guestbookRepository.findById(guestbookId).orElseThrow(GuestbookNotFoundException::new);
		if (!guestbook.getAuthor().getUser().getId().equals(userId)) {
			throw new GuestbookUpdateForbiddenException();
		}

		guestbook.updateContent(request.content());
		return new GuestbookUpdateResponse(guestbook.getId(), guestbook.getContent());
	}

	@Transactional
	public void deleteGuestbook(Long guestbookId, Long userId) {
		Guestbook guestbook = guestbookRepository.findById(guestbookId).orElseThrow(GuestbookNotFoundException::new);
		boolean isAuthor = guestbook.getAuthor().getUser().getId().equals(userId);
		boolean isOwner = guestbook.getTarget().getUser().getId().equals(userId);
		if (!isAuthor && !isOwner) {
			throw new GuestbookDeleteForbiddenException();
		}

		guestbookRepository.delete(guestbook);
	}

	@Transactional
	public void deleteReceivedGuestbooksByPartyMemberId(Long partyMemberId) {
		guestbookRepository.deleteByTargetId(partyMemberId);
	}

	private PartyMember getActiveMember(Long memberId) {
		return partyMemberRepository.findByIdAndLeftAtIsNull(memberId)
			.orElseThrow(() -> new PartyMemberNotFoundException("존재하지 않는 파티 멤버입니다."));
	}

	private GuestbookListResponse.GuestbookItemResponse toResponse(Guestbook guestbook, Long userId, boolean isMine) {
		PartyMember author = guestbook.getAuthor();
		boolean isAuthor = author.getUser().getId().equals(userId);
		return new GuestbookListResponse.GuestbookItemResponse(
			guestbook.getId(),
			author.getId(),
			author.getNickname(),
			author.getLeftAt() == null,
			guestbook.getContent(),
			isAuthor,
			isAuthor || isMine,
			guestbook.getCreatedAt()
		);
	}
}
