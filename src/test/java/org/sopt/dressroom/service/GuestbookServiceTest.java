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
import org.sopt.dressroom.dto.request.GuestbookCreateRequest;
import org.sopt.dressroom.dto.request.GuestbookUpdateRequest;
import org.sopt.dressroom.dto.response.GuestbookListResponse;
import org.sopt.dressroom.dto.response.GuestbookListResponse.GuestbookItemResponse;
import org.sopt.dressroom.entity.Guestbook;
import org.sopt.dressroom.exception.BlockedUserException;
import org.sopt.dressroom.exception.GuestbookDeleteForbiddenException;
import org.sopt.dressroom.exception.GuestbookNotFoundException;
import org.sopt.dressroom.exception.GuestbookUpdateForbiddenException;
import org.sopt.dressroom.repository.GuestbookRepository;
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
class GuestbookServiceTest {
	private static final Long PARTY_ID = 5L;
	private static final Long OWNER_ID = 10L;
	private static final Long MEMBER_ID = 20L;
	private static final Long STRANGER_ID = 99L;
	private static final GuestbookCreateRequest REQUEST = new GuestbookCreateRequest("오늘 코디 대박");

	@Mock
	private GuestbookRepository guestbookRepository;
	@Mock
	private PartyMemberRepository partyMemberRepository;
	@Mock
	private BlockRepository blockRepository;
	private GuestbookService guestbookService;
	private PartyMember owner;
	private PartyMember member;

	@BeforeEach
	void setUp() {
		guestbookService = new GuestbookService(
			guestbookRepository,
			partyMemberRepository,
			new BlockService(blockRepository)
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
	@DisplayName("방명록을 남기면 작성자와 받는 파티 멤버를 함께 저장한다")
	void createGuestbook() {
		given(guestbookRepository.save(any(Guestbook.class)))
			.willAnswer(invocation -> withId((Guestbook)invocation.getArgument(0), 7L));

		assertThat(guestbookService.createGuestbook(1L, MEMBER_ID, REQUEST).guestbookId()).isEqualTo(7L);

		ArgumentCaptor<Guestbook> captor = ArgumentCaptor.forClass(Guestbook.class);
		then(guestbookRepository).should().save(captor.capture());
		assertThat(captor.getValue().getAuthor()).isSameAs(member);
		assertThat(captor.getValue().getTarget()).isSameAs(owner);
		assertThat(captor.getValue().getContent()).isEqualTo("오늘 코디 대박");
	}

	@Test
	@DisplayName("없거나 나간 파티 멤버의 드레스룸에는 방명록을 남기거나 볼 수 없다")
	void unknownMember() {
		assertThatThrownBy(() -> guestbookService.createGuestbook(404L, MEMBER_ID, REQUEST))
			.isInstanceOf(PartyMemberNotFoundException.class);
		assertThatThrownBy(() -> guestbookService.getGuestbooks(404L, MEMBER_ID))
			.isInstanceOf(PartyMemberNotFoundException.class);
		then(guestbookRepository).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("같은 파티 멤버가 아니면 방명록을 남기거나 볼 수 없다")
	void stranger() {
		assertThatThrownBy(() -> guestbookService.createGuestbook(1L, STRANGER_ID, REQUEST))
			.isInstanceOf(NotPartyMemberException.class);
		assertThatThrownBy(() -> guestbookService.getGuestbooks(1L, STRANGER_ID))
			.isInstanceOf(NotPartyMemberException.class);
		then(guestbookRepository).shouldHaveNoInteractions();
	}

	@Test
	@DisplayName("내가 차단한 사용자에게는 방명록을 남기거나 볼 수 없다")
	void blockedByMe() {
		givenBlock(MEMBER_ID, OWNER_ID);

		assertBlocked();
	}

	@Test
	@DisplayName("나를 차단한 사용자에게는 방명록을 남기거나 볼 수 없다")
	void blockedByOwner() {
		givenBlock(OWNER_ID, MEMBER_ID);

		assertBlocked();
	}

	@Test
	@DisplayName("다른 파티 멤버의 드레스룸에서는 내가 쓴 방명록만 수정, 삭제할 수 있다")
	void getGuestbooks() {
		given(guestbookRepository.findAllVisibleByTargetId(1L, MEMBER_ID))
			.willReturn(List.of(guestbook(5L, member), guestbook(3L, owner)));

		GuestbookListResponse response = guestbookService.getGuestbooks(1L, MEMBER_ID);

		assertThat(response.isMine()).isFalse();
		assertThat(response.totalCount()).isEqualTo(2);
		assertThat(response.guestbooks())
			.extracting(GuestbookItemResponse::guestbookId, GuestbookItemResponse::isEditable, GuestbookItemResponse::isDeletable)
			.containsExactly(tuple(5L, true, true), tuple(3L, false, false));
	}

	@Test
	@DisplayName("내 드레스룸에서는 남이 쓴 방명록을 삭제만 할 수 있고, 나간 사용자의 닉네임은 null이다")
	void getMyGuestbooks() {
		ReflectionTestUtils.setField(member, "nickname", null);
		given(guestbookRepository.findAllVisibleByTargetId(1L, OWNER_ID)).willReturn(List.of(guestbook(5L, member)));

		GuestbookListResponse response = guestbookService.getGuestbooks(1L, OWNER_ID);

		assertThat(response.isMine()).isTrue();
		assertThat(response.guestbooks())
			.extracting(GuestbookItemResponse::authorName, GuestbookItemResponse::isEditable, GuestbookItemResponse::isDeletable)
			.containsExactly(tuple(null, false, true));
	}

	@Test
	@DisplayName("작성자는 방명록을 수정할 수 있다")
	void updateGuestbook() {
		Guestbook guestbook = guestbook(5L, member);
		given(guestbookRepository.findById(5L)).willReturn(Optional.of(guestbook));

		guestbookService.updateGuestbook(5L, MEMBER_ID, new GuestbookUpdateRequest("수정"));

		assertThat(guestbook.getContent()).isEqualTo("수정");
	}

	@Test
	@DisplayName("드레스룸 주인이라도 작성자가 아니면 방명록을 수정할 수 없다")
	void updateGuestbookByOwner() {
		Guestbook guestbook = guestbook(5L, member);
		given(guestbookRepository.findById(5L)).willReturn(Optional.of(guestbook));

		assertThatThrownBy(() -> guestbookService.updateGuestbook(5L, OWNER_ID, new GuestbookUpdateRequest("수정")))
			.isInstanceOf(GuestbookUpdateForbiddenException.class);
		assertThat(guestbook.getContent()).isEqualTo("오늘 코디 대박");
	}

	@Test
	@DisplayName("없는 방명록은 수정할 수 없다")
	void updateUnknownGuestbook() {
		assertThatThrownBy(() -> guestbookService.updateGuestbook(404L, MEMBER_ID, new GuestbookUpdateRequest("수정")))
			.isInstanceOf(GuestbookNotFoundException.class);
	}

	@Test
	@DisplayName("작성자와 드레스룸 주인은 방명록을 삭제할 수 있다")
	void deleteGuestbook() {
		Guestbook guestbook = guestbook(5L, member);
		given(guestbookRepository.findById(5L)).willReturn(Optional.of(guestbook));

		guestbookService.deleteGuestbook(5L, MEMBER_ID);
		guestbookService.deleteGuestbook(5L, OWNER_ID);

		then(guestbookRepository).should(times(2)).delete(guestbook);
	}

	@Test
	@DisplayName("작성자나 드레스룸 주인이 아니면 방명록을 삭제할 수 없다")
	void deleteGuestbookByStranger() {
		given(guestbookRepository.findById(5L)).willReturn(Optional.of(guestbook(5L, member)));

		assertThatThrownBy(() -> guestbookService.deleteGuestbook(5L, STRANGER_ID))
			.isInstanceOf(GuestbookDeleteForbiddenException.class);
		then(guestbookRepository).should(never()).delete(any(Guestbook.class));
	}

	private void assertBlocked() {
		assertThatThrownBy(() -> guestbookService.createGuestbook(1L, MEMBER_ID, REQUEST))
			.isInstanceOf(BlockedUserException.class);
		assertThatThrownBy(() -> guestbookService.getGuestbooks(1L, MEMBER_ID))
			.isInstanceOf(BlockedUserException.class);
		then(guestbookRepository).shouldHaveNoInteractions();
	}

	private void givenBlock(Long blockerId, Long blockedId) {
		given(blockRepository.findByBlockerIdAndBlockedId(anyLong(), anyLong())).willAnswer(invocation ->
			blockerId.equals(invocation.getArgument(0)) && blockedId.equals(invocation.getArgument(1))
				? Optional.of(Block.builder().build()) : Optional.empty());
	}

	private Guestbook guestbook(Long id, PartyMember author) {
		return withId(Guestbook.builder().author(author).target(owner).content("오늘 코디 대박").build(), id);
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
