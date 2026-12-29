package org.sopt.clothes.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sopt.clothes.dto.request.ClothesCreateRequest;
import org.sopt.clothes.dto.response.ClothesListResponse.ClothesItemResponse;
import org.sopt.clothes.entity.Clothes;
import org.sopt.clothes.entity.ClothesCategory;
import org.sopt.clothes.exception.InvalidClothesCategoryException;
import org.sopt.clothes.repository.ClothesRepository;
import org.sopt.common.config.S3Properties;
import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.party.entity.Party;
import org.sopt.party.exception.NotPartyMemberException;
import org.sopt.party.exception.PartyNotFoundException;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.party.repository.PartyRepository;
import org.sopt.user.entity.User;
import org.sopt.user.repository.UserRepository;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ClothesServiceTest {
	private static final Long PARTY_ID = 1L;
	private static final Long MEMBER_ID = 10L;
	private static final Long STRANGER_ID = 99L;

	@Mock
	private ClothesRepository clothesRepository;
	@Mock
	private PartyRepository partyRepository;
	@Mock
	private PartyMemberRepository partyMemberRepository;
	@Mock
	private UserRepository userRepository;
	private ClothesService clothesService;

	@BeforeEach
	void setUp() {
		clothesService = new ClothesService(
			clothesRepository,
			partyRepository,
			partyMemberRepository,
			userRepository,
			new ImageStorageService(null, new S3Properties("bucket", "ap-northeast-2"))
		);
		lenient().when(partyRepository.existsById(PARTY_ID)).thenReturn(true);
		lenient().when(partyMemberRepository.existsByParty_IdAndUser_IdAndLeftAtIsNull(PARTY_ID, MEMBER_ID))
			.thenReturn(true);
	}

	@Test
	@DisplayName("파티원이 옷을 추가하면 파티와 추가한 사용자를 함께 저장한다")
	void createClothes() {
		Party party = Party.builder().name("파티").inviteCode("ABCD1234").build();
		User user = User.builder().build();
		given(partyRepository.getReferenceById(PARTY_ID)).willReturn(party);
		given(userRepository.getReferenceById(MEMBER_ID)).willReturn(user);
		given(clothesRepository.save(any(Clothes.class))).willAnswer(invocation -> {
			Clothes clothes = invocation.getArgument(0);
			ReflectionTestUtils.setField(clothes, "id", 6L);
			return clothes;
		});

		assertThat(clothesService.createClothes(PARTY_ID, MEMBER_ID, request("OUTER")).clothesId()).isEqualTo(6L);

		ArgumentCaptor<Clothes> captor = ArgumentCaptor.forClass(Clothes.class);
		verify(clothesRepository).save(captor.capture());
		Clothes saved = captor.getValue();
		assertThat(saved.getParty()).isSameAs(party);
		assertThat(saved.getUser()).isSameAs(user);
		assertThat(saved.getName()).isEqualTo("블레이저");
		assertThat(saved.getImageKey()).isEqualTo("images/a");
		assertThat(saved.getCategory()).isEqualTo(ClothesCategory.OUTER);
	}

	@ParameterizedTest
	@ValueSource(strings = {"SHOES", "HAT", "top", "0"})
	@DisplayName("추가할 수 없는 카테고리면 예외가 발생한다")
	void createClothesWithInvalidCategory(String category) {
		assertThatThrownBy(() -> clothesService.createClothes(PARTY_ID, MEMBER_ID, request(category)))
			.isInstanceOf(InvalidClothesCategoryException.class)
			.hasMessage("옷 추가는 TOP, BOTTOM, OUTER 카테고리만 가능합니다.");
		verifyNoInteractions(clothesRepository);
	}

	@Test
	@DisplayName("없는 파티에는 옷을 추가할 수 없다")
	void createClothesWithUnknownParty() {
		assertThatThrownBy(() -> clothesService.createClothes(404L, MEMBER_ID, request("TOP")))
			.isInstanceOf(PartyNotFoundException.class);
		verifyNoInteractions(clothesRepository);
	}

	@Test
	@DisplayName("파티원이 아니면 옷을 추가할 수 없다")
	void createClothesByStranger() {
		assertThatThrownBy(() -> clothesService.createClothes(PARTY_ID, STRANGER_ID, request("TOP")))
			.isInstanceOf(NotPartyMemberException.class)
			.hasMessage("파티 멤버만 옷을 추가할 수 있습니다.");
		verifyNoInteractions(clothesRepository);
	}

	@Test
	@DisplayName("해당 파티와 카테고리의 옷을 조회 순서대로 반환한다")
	void getClothes() {
		given(clothesRepository.findAllByPartyIdAndCategoryOrderByIdDesc(PARTY_ID, ClothesCategory.SHOES))
			.willReturn(List.of(clothes(2L, "구두"), clothes(1L, "운동화")));

		assertThat(clothesService.getClothes(PARTY_ID, MEMBER_ID, ClothesCategory.SHOES).clothes())
			.containsExactly(
				new ClothesItemResponse(2L, "구두",
					"https://bucket.s3.ap-northeast-2.amazonaws.com/images/2"),
				new ClothesItemResponse(1L, "운동화",
					"https://bucket.s3.ap-northeast-2.amazonaws.com/images/1"));
	}

	@Test
	@DisplayName("옷이 없으면 빈 목록을 반환한다")
	void getEmptyClothes() {
		given(clothesRepository.findAllByPartyIdAndCategoryOrderByIdDesc(PARTY_ID, ClothesCategory.TOP))
			.willReturn(List.of());

		assertThat(clothesService.getClothes(PARTY_ID, MEMBER_ID, ClothesCategory.TOP).clothes()).isEmpty();
	}

	@Test
	@DisplayName("없는 파티의 옷장은 조회할 수 없다")
	void getClothesWithUnknownParty() {
		assertThatThrownBy(() -> clothesService.getClothes(404L, MEMBER_ID, ClothesCategory.TOP))
			.isInstanceOf(PartyNotFoundException.class);
		verifyNoInteractions(clothesRepository);
	}

	@Test
	@DisplayName("파티원이 아니면 옷장을 조회할 수 없다")
	void getClothesByStranger() {
		assertThatThrownBy(() -> clothesService.getClothes(PARTY_ID, STRANGER_ID, ClothesCategory.TOP))
			.isInstanceOf(NotPartyMemberException.class)
			.hasMessage("파티 멤버만 옷장을 볼 수 있습니다.");
		verifyNoInteractions(clothesRepository);
	}

	private ClothesCreateRequest request(String category) {
		return new ClothesCreateRequest("블레이저", category, "images/a");
	}

	private Clothes clothes(Long id, String name) {
		Clothes clothes = Clothes.builder()
			.name(name).imageKey("images/" + id).category(ClothesCategory.SHOES).build();
		ReflectionTestUtils.setField(clothes, "id", id);
		return clothes;
	}
}
