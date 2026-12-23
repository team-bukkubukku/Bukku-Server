package org.sopt.dressroom.service;

import org.sopt.dressroom.dto.request.GuestbookCreateRequest;
import org.sopt.dressroom.dto.response.GuestbookCreateResponse;
import org.sopt.dressroom.entity.Guestbook;
import org.sopt.dressroom.exception.BlockedUserException;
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

	@Transactional
	public void deleteReceivedGuestbooksByPartyMemberId(Long partyMemberId) {
		guestbookRepository.deleteByTargetId(partyMemberId);
	}

	private PartyMember getActiveMember(Long memberId) {
		return partyMemberRepository.findByIdAndLeftAtIsNull(memberId)
			.orElseThrow(() -> new PartyMemberNotFoundException("존재하지 않는 파티 멤버입니다."));
	}
}
