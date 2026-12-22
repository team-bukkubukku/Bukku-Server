package org.sopt.clothes.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.sopt.clothes.dto.request.ClothesCreateRequest;
import org.sopt.clothes.dto.response.ClothesCreateResponse;
import org.sopt.clothes.dto.response.ClothesListResponse;
import org.sopt.clothes.entity.Clothes;
import org.sopt.clothes.entity.ClothesCategory;
import org.sopt.clothes.exception.InvalidClothesCategoryException;
import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.clothes.repository.ClothesRepository;
import org.sopt.party.entity.Party;
import org.sopt.party.exception.NotPartyMemberException;
import org.sopt.party.service.PartyMemberReader;
import org.sopt.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClothesService {
	private final ClothesRepository clothesRepository;
	private final PartyMemberReader partyMemberReader;
	private final ImageStorageService imageStorageService;
	private final EntityManager entityManager;

	@Transactional
	public ClothesCreateResponse createClothes(Long partyId, Long userId, ClothesCreateRequest request) {
		ClothesCategory category = parseCreatableCategory(request.category());
		validatePartyMember(partyId, userId, "파티원만 옷을 추가할 수 있습니다.");

		Clothes clothes = clothesRepository.save(Clothes.builder()
			.party(entityManager.getReference(Party.class, partyId))
			.user(entityManager.getReference(User.class, userId))
			.name(request.name())
			.imageKey(request.imageKey())
			.category(category)
			.build());
		return new ClothesCreateResponse(clothes.getId());
	}

	@Transactional(readOnly = true)
	public ClothesListResponse getClothes() {
		List<ClothesListResponse.ClothesItemResponse> top = new ArrayList<>();
		List<ClothesListResponse.ClothesItemResponse> bottom = new ArrayList<>();

		for (Clothes clothes : clothesRepository.findAllByOrderByIdDesc()) {
			ClothesListResponse.ClothesItemResponse item = toResponse(clothes);
			if (clothes.getCategory() == ClothesCategory.TOP) {
				top.add(item);
			} else {
				bottom.add(item);
			}
		}

		return new ClothesListResponse(top, bottom);
	}

	private ClothesCategory parseCreatableCategory(String value) {
		return Arrays.stream(ClothesCategory.values())
			.filter(category -> category.name().equals(value) && category.isCreatable())
			.findFirst()
			.orElseThrow(InvalidClothesCategoryException::new);
	}

	private void validatePartyMember(Long partyId, Long userId, String notMemberMessage) {
		partyMemberReader.validateParty(partyId);
		try {
			partyMemberReader.validateMember(partyId, userId);
		} catch (NotPartyMemberException e) {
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
