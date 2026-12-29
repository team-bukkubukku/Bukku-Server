package org.sopt.clothes.service;

import java.util.Arrays;

import lombok.RequiredArgsConstructor;
import org.sopt.clothes.dto.request.ClothesCreateRequest;
import org.sopt.clothes.dto.response.ClothesCreateResponse;
import org.sopt.clothes.dto.response.ClothesListResponse;
import org.sopt.clothes.entity.Clothes;
import org.sopt.clothes.entity.ClothesCategory;
import org.sopt.clothes.exception.InvalidClothesCategoryException;
import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.clothes.repository.ClothesRepository;
import org.sopt.party.exception.NotPartyMemberException;
import org.sopt.party.exception.PartyNotFoundException;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.party.repository.PartyRepository;
import org.sopt.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClothesService {
	private final ClothesRepository clothesRepository;
	private final PartyRepository partyRepository;
	private final PartyMemberRepository partyMemberRepository;
	private final UserRepository userRepository;
	private final ImageStorageService imageStorageService;

	@Transactional
	public ClothesCreateResponse createClothes(Long partyId, Long userId, ClothesCreateRequest request) {
		ClothesCategory category = parseCreatableCategory(request.category());
		validatePartyMember(partyId, userId, "파티 멤버만 옷을 추가할 수 있습니다.");

		Clothes clothes = clothesRepository.save(Clothes.builder()
			.party(partyRepository.getReferenceById(partyId))
			.user(userRepository.getReferenceById(userId))
			.name(request.name())
			.imageKey(request.imageKey())
			.category(category)
			.build());
		return new ClothesCreateResponse(clothes.getId());
	}

	@Transactional(readOnly = true)
	public ClothesListResponse getClothes(Long partyId, Long userId, ClothesCategory category) {
		validatePartyMember(partyId, userId, "파티 멤버만 옷장을 볼 수 있습니다.");

		return new ClothesListResponse(
			clothesRepository.findAllByPartyIdAndCategoryOrderByIdDesc(partyId, category).stream()
				.map(this::toResponse)
				.toList()
		);
	}

	private ClothesCategory parseCreatableCategory(String value) {
		return Arrays.stream(ClothesCategory.values())
			.filter(category -> category.name().equals(value) && category.isCreatable())
			.findFirst()
			.orElseThrow(InvalidClothesCategoryException::new);
	}

	private void validatePartyMember(Long partyId, Long userId, String notMemberMessage) {
		if (!partyRepository.existsById(partyId)) {
			throw new PartyNotFoundException();
		}
		if (!partyMemberRepository.existsByParty_IdAndUser_IdAndLeftAtIsNull(partyId, userId)) {
			throw new NotPartyMemberException(notMemberMessage);
		}
	}

	private ClothesListResponse.ClothesItemResponse toResponse(Clothes clothes) {
		return new ClothesListResponse.ClothesItemResponse(
			clothes.getId(),
			clothes.getName(),
			imageStorageService.getImageUrl(clothes.getImageKey())
		);
	}
}
