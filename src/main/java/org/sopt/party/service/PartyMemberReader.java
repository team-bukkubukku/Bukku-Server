package org.sopt.party.service;

public interface PartyMemberReader {

	void validateParty(Long partyId);

	void validateMember(Long partyId, Long userId);
}
