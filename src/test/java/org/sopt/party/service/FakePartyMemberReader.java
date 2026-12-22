package org.sopt.party.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.sopt.party.exception.NotPartyMemberException;
import org.sopt.party.exception.PartyNotFoundException;

public class FakePartyMemberReader implements PartyMemberReader {
	private final Map<Long, Set<Long>> membersByParty = new HashMap<>();

	public FakePartyMemberReader addParty(Long partyId, Long... memberIds) {
		membersByParty.put(partyId, new HashSet<>(Set.of(memberIds)));
		return this;
	}

	@Override
	public void validateParty(Long partyId) {
		if (!membersByParty.containsKey(partyId)) {
			throw new PartyNotFoundException();
		}
	}

	@Override
	public void validateMember(Long partyId, Long userId) {
		if (!membersByParty.getOrDefault(partyId, Set.of()).contains(userId)) {
			throw new NotPartyMemberException();
		}
	}
}
