package org.sopt.dressroom.service;

import org.sopt.dressroom.repository.GuestbookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GuestbookService {
	private final GuestbookRepository guestbookRepository;

	@Transactional
	public void deleteReceivedGuestbooksByPartyMemberId(Long partyMemberId) {
		guestbookRepository.deleteByTargetId(partyMemberId);
	}
}
