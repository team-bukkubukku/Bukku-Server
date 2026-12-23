package org.sopt.dressroom.service;

import org.sopt.common.s3.service.ImageDeletionService;
import org.sopt.dressroom.repository.CoordieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CoordieService {
	private final CoordieRepository coordieRepository;
	private final ImageDeletionService imageDeletionService;

	@Transactional
	public void deleteReceivedCoordiesByPartyMemberId(Long partyMemberId) {
		var imageKeys = coordieRepository.findImageKeysByTargetUserId(partyMemberId);
		coordieRepository.deleteByTargetUserId(partyMemberId);
		imageKeys.stream().distinct().forEach(imageDeletionService::deleteImageAfterCommit);
	}
}
