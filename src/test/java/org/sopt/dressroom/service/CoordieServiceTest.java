package org.sopt.dressroom.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sopt.common.config.S3Properties;
import org.sopt.common.s3.service.ImageDeletionService;
import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.dressroom.dto.request.CoordieCreateRequest;
import org.sopt.dressroom.dto.response.CoordieListResponse;
import org.sopt.dressroom.dto.response.CoordieListResponse.CoordieItemResponse;
import org.sopt.dressroom.entity.Coordie;
import org.sopt.dressroom.exception.BlockedUserException;
import org.sopt.dressroom.exception.CoordieDeleteForbiddenException;
import org.sopt.dressroom.exception.CoordieNotFoundException;
import org.sopt.dressroom.exception.SelfCoordieException;
import org.sopt.dressroom.repository.CoordieRepository;
import org.sopt.party.entity.Party;
import org.sopt.party.entity.PartyMember;
import org.sopt.party.exception.NotPartyMemberException;
import org.sopt.party.exception.PartyMemberNotFoundException;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.user.entity.Block;
import org.sopt.user.entity.User;
import org.sopt.user.repository.BlockRepository;
import org.sopt.user.service.BlockService;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CoordieServiceTest {
	private static final Long PARTY_ID = 5L;
	private static final Long OWNER_ID = 10L;
	private static final Long MEMBER_ID = 20L;
	private static final Long STRANGER_ID = 99L;
	private static final CoordieCreateRequest REQUEST = new CoordieCreateRequest("데일리룩", "images/a");

	@Mock
	private CoordieRepository coordieRepository;
	@Mock
	private PartyMemberRepository partyMemberRepository;
	@Mock
	private BlockRepository blockRepository;
	@Mock
	private ImageDeletionService imageDeletionService;
	private CoordieService coordieService;
	private PartyMember owner;
	private PartyMember member;

	@BeforeEach
	void setUp() {
		coordieService = new CoordieService(
			coordieRepository,
			partyMemberRepository,
			new BlockService(blockRepository),
			imageDeletionService,
			new ImageStorageService(null, new S3Properties("bucket", "ap-northeast-2"))
		);
		Party party = withId(Party.builder().name("파티").inviteCode("12345678").build(), PARTY_ID);
		owner = member(party, 1L, OWNER_ID, "주인");
		member = member(party, 2L, MEMBER_ID, "김민수");
		lenient().when(partyMemberRepository.findByIdAndLeftAtIsNull(1L)).thenReturn(Optional.of(owner));
		for (PartyMember active : List.of(owner, member)) {
			Long userId = active.getUser().getId();
			lenient().when(partyMemberRepository.findByPartyIdAndUserIdAndLeftAtIsNull(PARTY_ID, userId))
				.thenReturn(Optional.of(active));
			lenient().when(partyMemberRepository.existsByParty_IdAndUser_IdAndLeftAtIsNull(PARTY_ID, userId))
				.thenReturn(true);
		}
	}

	@Test
	@DisplayName("코디를 만들면 만든 파티원과 받는 파티원을 함께 저장한다")
	void createCoordie() {
		givenSaved();

		assertThat(coordieService.createCoordie(1L, MEMBER_ID, REQUEST).coordieId()).isEqualTo(7L);

		ArgumentCaptor<Coordie> captor = ArgumentCaptor.forClass(Coordie.class);
		then(coordieRepository).should().save(captor.capture());
		assertThat(captor.getValue().getCreator()).isSameAs(member);
		assertThat(captor.getValue().getTargetUser()).isSameAs(owner);
		assertThat(captor.getValue().getTitle()).isEqualTo("데일리룩");
		assertThat(captor.getValue().getImageKey()).isEqualTo("images/a");
	}

	@Test
	@DisplayName("본인에게는 코디를 만들 수 없다")
	void createCoordieForMyself() {
		assertThatThrownBy(() -> coordieService.createCoordie(1L, OWNER_ID, REQUEST))
			.isInstanceOf(SelfCoordieException.class);
		then(coordieRepository).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("없거나 나간 파티원에게는 코디를 만들 수 없다")
	void createCoordieForUnknownMember() {
		assertThatThrownBy(() -> coordieService.createCoordie(404L, MEMBER_ID, REQUEST))
			.isInstanceOf(PartyMemberNotFoundException.class);
		then(coordieRepository).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("같은 파티원이 아니면 코디를 만들 수 없다")
	void createCoordieByStranger() {
		assertThatThrownBy(() -> coordieService.createCoordie(1L, STRANGER_ID, REQUEST))
			.isInstanceOf(NotPartyMemberException.class);
		then(coordieRepository).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("내가 차단한 사용자에게는 코디를 만들 수 없고 드레스룸도 볼 수 없다")
	void blockedByMe() {
		givenBlock(MEMBER_ID, OWNER_ID);

		assertBlocked();
	}

	@Test
	@DisplayName("나를 차단한 사용자에게는 코디를 만들 수 없고 드레스룸도 볼 수 없다")
	void blockedByOwner() {
		givenBlock(OWNER_ID, MEMBER_ID);

		assertBlocked();
	}

	@Test
	@DisplayName("다른 파티원의 드레스룸에서는 내가 만든 코디만 삭제할 수 있다")
	void getCoordies() {
		given(coordieRepository.findAllVisibleByTargetUserId(1L, MEMBER_ID))
			.willReturn(List.of(coordie(5L, member), coordie(3L, owner)));

		CoordieListResponse response = coordieService.getCoordies(1L, MEMBER_ID);

		assertThat(response.isMine()).isFalse();
		assertThat(response.totalCount()).isEqualTo(2);
		assertThat(response.coordies())
			.extracting(CoordieItemResponse::coordieId, CoordieItemResponse::creatorName, CoordieItemResponse::isDeletable)
			.containsExactly(tuple(5L, "김민수", true), tuple(3L, "주인", false));
		assertThat(response.coordies().get(0).imageUrl())
			.isEqualTo("https://bucket.s3.ap-northeast-2.amazonaws.com/images/a");
	}

	@Test
	@DisplayName("내 드레스룸에서는 모든 코디를 삭제할 수 있고, 나간 사용자의 닉네임은 null이다")
	void getMyCoordies() {
		ReflectionTestUtils.setField(member, "nickname", null);
		given(coordieRepository.findAllVisibleByTargetUserId(1L, OWNER_ID)).willReturn(List.of(coordie(5L, member)));

		CoordieListResponse response = coordieService.getCoordies(1L, OWNER_ID);

		assertThat(response.isMine()).isTrue();
		assertThat(response.coordies().get(0).isDeletable()).isTrue();
		assertThat(response.coordies().get(0).creatorName()).isNull();
	}

	@Test
	@DisplayName("없거나 나간 파티원의 드레스룸은 볼 수 없다")
	void getCoordiesOfUnknownMember() {
		assertThatThrownBy(() -> coordieService.getCoordies(404L, MEMBER_ID))
			.isInstanceOf(PartyMemberNotFoundException.class);
	}

	@Test
	@DisplayName("같은 파티원이 아니면 드레스룸을 볼 수 없다")
	void getCoordiesByStranger() {
		assertThatThrownBy(() -> coordieService.getCoordies(1L, STRANGER_ID))
			.isInstanceOf(NotPartyMemberException.class);
		then(coordieRepository).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("만든 사람이 코디를 삭제하면 이미지도 삭제한다")
	void deleteCoordieByCreator() {
		Coordie coordie = coordie(5L, member);
		given(coordieRepository.findById(5L)).willReturn(Optional.of(coordie));

		coordieService.deleteCoordie(5L, MEMBER_ID);

		then(coordieRepository).should().delete(coordie);
		then(imageDeletionService).should().deleteImageAfterCommit("images/a");
	}

	@Test
	@DisplayName("받은 사람도 코디를 삭제할 수 있다")
	void deleteCoordieByReceiver() {
		Coordie coordie = coordie(5L, member);
		given(coordieRepository.findById(5L)).willReturn(Optional.of(coordie));

		coordieService.deleteCoordie(5L, OWNER_ID);

		then(coordieRepository).should().delete(coordie);
	}

	@Test
	@DisplayName("만들거나 받은 사람이 아니면 코디를 삭제할 수 없다")
	void deleteCoordieByStranger() {
		given(coordieRepository.findById(5L)).willReturn(Optional.of(coordie(5L, member)));

		assertThatThrownBy(() -> coordieService.deleteCoordie(5L, STRANGER_ID))
			.isInstanceOf(CoordieDeleteForbiddenException.class);
		then(coordieRepository).should(never()).delete(any(Coordie.class));
		then(imageDeletionService).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("없는 코디는 삭제할 수 없다")
	void deleteUnknownCoordie() {
		assertThatThrownBy(() -> coordieService.deleteCoordie(404L, MEMBER_ID))
			.isInstanceOf(CoordieNotFoundException.class);
	}

	private void assertBlocked() {
		assertThatThrownBy(() -> coordieService.createCoordie(1L, MEMBER_ID, REQUEST))
			.isInstanceOf(BlockedUserException.class);
		assertThatThrownBy(() -> coordieService.getCoordies(1L, MEMBER_ID))
			.isInstanceOf(BlockedUserException.class);
		then(coordieRepository).shouldHaveNoInteractions();
	}

	private void givenBlock(Long blockerId, Long blockedId) {
		given(blockRepository.findByBlockerIdAndBlockedId(anyLong(), anyLong())).willAnswer(invocation ->
			blockerId.equals(invocation.getArgument(0)) && blockedId.equals(invocation.getArgument(1))
				? Optional.of(Block.builder().build()) : Optional.empty());
	}

	private void givenSaved() {
		given(coordieRepository.save(any(Coordie.class)))
			.willAnswer(invocation -> withId((Coordie)invocation.getArgument(0), 7L));
	}

	private Coordie coordie(Long id, PartyMember creator) {
		return withId(Coordie.builder().creator(creator).targetUser(owner).title("데일리룩").imageKey("images/a").build(), id);
	}

	private static PartyMember member(Party party, Long id, Long userId, String nickname) {
		User user = withId(User.builder().build(), userId);
		return withId(PartyMember.builder().party(party).user(user).nickname(nickname).build(), id);
	}

	private static <T> T withId(T entity, Long id) {
		ReflectionTestUtils.setField((Object)entity, "id", id);
		return entity;
	}
}
