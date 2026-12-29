package org.sopt.dressroom.controller;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.sopt.auth.config.SecurityConfig;
import org.sopt.auth.exception.InvalidTokenException;
import org.sopt.auth.exception.TokenExpiredException;
import org.sopt.auth.filter.JwtAccessDeniedHandler;
import org.sopt.auth.filter.JwtAuthenticationEntryPoint;
import org.sopt.auth.jwt.JwtProcessor;
import org.sopt.auth.jwt.TokenType;
import org.sopt.auth.repository.TokenBlacklistRepository;
import org.sopt.dressroom.entity.Guestbook;
import org.sopt.dressroom.repository.GuestbookRepository;
import org.sopt.dressroom.service.GuestbookService;
import org.sopt.party.entity.Party;
import org.sopt.party.entity.PartyMember;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.user.entity.User;
import org.sopt.user.entity.UserRole;
import org.sopt.user.service.BlockService;
import org.sopt.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import io.jsonwebtoken.Claims;

@WebMvcTest(GuestbookController.class)
@Import({GuestbookService.class, SecurityConfig.class, JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class})
class GuestbookControllerTest {
	private static final String URL = "/api/v1/members/1/guestbooks";
	private static final String UNKNOWN_MEMBER_URL = "/api/v1/members/404/guestbooks";
	private static final Long OWNER_ID = 10L;
	private static final Long MEMBER_ID = 20L;
	private static final Long STRANGER_ID = 99L;
	private static final String UPDATE_URL = "/api/v1/guestbooks/5";
	private static final String DELETE_URL = "/api/v1/guestbooks/5";
	private static final String VALID_BODY = body("오늘 코디 대박");

	@Autowired
	private MockMvc mockMvc;
	@MockitoBean
	private GuestbookRepository guestbookRepository;
	@MockitoBean
	private PartyMemberRepository partyMemberRepository;
	@MockitoBean
	private BlockService blockService;
	@MockitoBean
	private JwtProcessor jwtProcessor;
	@MockitoBean
	private TokenBlacklistRepository tokenBlacklistRepository;
	@MockitoBean
	private UserService userService;

	private PartyMember owner;
	private PartyMember member;

	@BeforeEach
	void setUp() {
		registerToken("member", MEMBER_ID);
		registerToken("stranger", STRANGER_ID);
		Party party = withId(Party.builder().name("파티").inviteCode("12345678").build(), 5L);
		owner = member(party, 1L, OWNER_ID, "주인");
		member = member(party, 2L, MEMBER_ID, "김민수");
		given(partyMemberRepository.findByIdAndLeftAtIsNull(1L)).willReturn(Optional.of(owner));
		given(partyMemberRepository.findByPartyIdAndUserIdAndLeftAtIsNull(5L, MEMBER_ID)).willReturn(Optional.of(member));
		given(partyMemberRepository.existsByParty_IdAndUser_IdAndLeftAtIsNull(5L, MEMBER_ID)).willReturn(true);
	}

	@Test
	@DisplayName("방명록 생성 성공")
	void createGuestbook() throws Exception {
		given(guestbookRepository.save(any(Guestbook.class)))
			.willAnswer(invocation -> withCreatedAt(withId((Guestbook)invocation.getArgument(0), 1L)));

		create(URL, "member", body("가".repeat(60)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.status").value(201))
			.andExpect(jsonPath("$.code").value("GUESTBOOK_CREATED"))
			.andExpect(jsonPath("$.message").value("방명록 작성에 성공했습니다."))
			.andExpect(jsonPath("$.data.guestbookId").value(1))
			.andExpect(jsonPath("$.data.createdAt").value("2026-12-21T14:00:00"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"{}", "{\"content\":\" \"}", "{\"content\":", ""})
	@DisplayName("방명록 생성, 수정 실패 - 내용 누락, JSON 형식 오류")
	void requestWithInvalidBody(String body) throws Exception {
		expectError(create(URL, "member", body), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
		expectError(update(UPDATE_URL, "member", body), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
	}

	@Test
	@DisplayName("방명록 생성, 수정 실패 - 60자 초과")
	void requestWithTooLongContent() throws Exception {
		String body = body("가".repeat(61));

		expectError(create(URL, "member", body), 400, "GUESTBOOK_CONTENT_TOO_LONG", "방명록은 60자 이하여야 합니다.");
		expectError(update(UPDATE_URL, "member", body), 400, "GUESTBOOK_CONTENT_TOO_LONG", "방명록은 60자 이하여야 합니다.");
	}

	@Test
	@DisplayName("방명록 생성, 조회, 수정, 삭제 실패 - 숫자가 아닌 ID")
	void requestWithInvalidId() throws Exception {
		expectError(create("/api/v1/members/abc/guestbooks", "member", VALID_BODY), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
		expectError(list("/api/v1/members/abc/guestbooks", "member"), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
		expectError(update("/api/v1/guestbooks/abc", "member", VALID_BODY), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
		expectError(remove("/api/v1/guestbooks/abc", "member"), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
	}

	@Test
	@DisplayName("방명록 생성, 조회, 수정, 삭제 실패 - 인증 없음")
	void requestWithoutToken() throws Exception {
		expectError(create(URL, null, VALID_BODY), 401, "UNAUTHORIZED", "인증되지 않은 사용자입니다.");
		expectError(list(URL, null), 401, "UNAUTHORIZED", "인증되지 않은 사용자입니다.");
		expectError(update(UPDATE_URL, null, VALID_BODY), 401, "UNAUTHORIZED", "인증되지 않은 사용자입니다.");
		expectError(remove(DELETE_URL, null), 401, "UNAUTHORIZED", "인증되지 않은 사용자입니다.");
	}

	@Test
	@DisplayName("방명록 생성, 조회 실패 - 같은 파티 멤버가 아님")
	void requestByStranger() throws Exception {
		expectError(create(URL, "stranger", VALID_BODY),
			403, "NOT_PARTY_MEMBER", "같은 파티 멤버의 드레스룸에만 방명록을 남길 수 있습니다.");
		expectError(list(URL, "stranger"), 403, "NOT_PARTY_MEMBER", "같은 파티 멤버의 드레스룸만 볼 수 있습니다.");
	}

	@Test
	@DisplayName("방명록 생성, 조회 실패 - 차단 관계")
	void requestForBlockedUser() throws Exception {
		given(blockService.isBlockedBetween(MEMBER_ID, OWNER_ID)).willReturn(true);

		expectError(create(URL, "member", VALID_BODY),
			403, "BLOCKED_USER", "차단 관계인 사용자에게는 방명록을 남길 수 없습니다.");
		expectError(list(URL, "member"), 403, "BLOCKED_USER", "차단 관계인 사용자의 드레스룸은 볼 수 없습니다.");
	}

	@Test
	@DisplayName("방명록 생성, 조회 실패 - 없는 파티 멤버")
	void requestForUnknownMember() throws Exception {
		expectError(create(UNKNOWN_MEMBER_URL, "member", VALID_BODY),
			404, "PARTY_MEMBER_NOT_FOUND", "존재하지 않는 파티 멤버입니다.");
		expectError(list(UNKNOWN_MEMBER_URL, "member"), 404, "PARTY_MEMBER_NOT_FOUND", "존재하지 않는 파티 멤버입니다.");
	}

	@Test
	@DisplayName("방명록 생성, 조회, 수정, 삭제 실패 - 서버 내부 오류")
	void requestWithServerError() throws Exception {
		given(guestbookRepository.save(any(Guestbook.class))).willThrow(new IllegalStateException("DB 오류"));
		given(guestbookRepository.findAllVisibleByTargetId(1L, MEMBER_ID)).willThrow(new IllegalStateException("DB 오류"));
		given(guestbookRepository.findById(5L)).willThrow(new IllegalStateException("DB 오류"));

		expectError(create(URL, "member", VALID_BODY), 500, "INTERNAL_SERVER_ERROR", "예상하지 못한 서버 에러");
		expectError(list(URL, "member"), 500, "INTERNAL_SERVER_ERROR", "예상하지 못한 서버 에러");
		expectError(update(UPDATE_URL, "member", VALID_BODY), 500, "INTERNAL_SERVER_ERROR", "예상하지 못한 서버 에러");
		expectError(remove(DELETE_URL, "member"), 500, "INTERNAL_SERVER_ERROR", "예상하지 못한 서버 에러");
	}

	@Test
	@DisplayName("방명록 목록 조회 성공")
	void getGuestbooks() throws Exception {
		given(guestbookRepository.findAllVisibleByTargetId(1L, MEMBER_ID)).willReturn(List.of(guestbook()));

		list(URL, "member")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value(200))
			.andExpect(jsonPath("$.code").value("GUESTBOOK_LIST_FOUND"))
			.andExpect(jsonPath("$.message").value("방명록 목록 조회에 성공했습니다."))
			.andExpect(jsonPath("$.data.isMine").value(false))
			.andExpect(jsonPath("$.data.totalCount").value(1))
			.andExpect(jsonPath("$.data.guestbooks[0].guestbookId").value(5))
			.andExpect(jsonPath("$.data.guestbooks[0].authorMemberId").value(2))
			.andExpect(jsonPath("$.data.guestbooks[0].authorName").value("김민수"))
			.andExpect(jsonPath("$.data.guestbooks[0].content").value("오늘 코디 대박"))
			.andExpect(jsonPath("$.data.guestbooks[0].isEditable").value(true))
			.andExpect(jsonPath("$.data.guestbooks[0].isDeletable").value(true))
			.andExpect(jsonPath("$.data.guestbooks[0].createdAt").value("2026-12-21T14:00:00"));
	}

	@Test
	@DisplayName("방명록 목록 조회 성공 - 방명록이 없으면 빈 배열")
	void getEmptyGuestbooks() throws Exception {
		list(URL, "member")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.totalCount").value(0))
			.andExpect(jsonPath("$.data.guestbooks").isEmpty());
	}

	@Test
	@DisplayName("방명록 수정 성공")
	void updateGuestbook() throws Exception {
		given(guestbookRepository.findById(5L)).willReturn(Optional.of(guestbook()));

		update(UPDATE_URL, "member", body("오늘 코디 정말 예뻐요!"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value(200))
			.andExpect(jsonPath("$.code").value("GUESTBOOK_UPDATED"))
			.andExpect(jsonPath("$.message").value("방명록 수정에 성공했습니다."))
			.andExpect(jsonPath("$.data.guestbookId").value(5))
			.andExpect(jsonPath("$.data.content").value("오늘 코디 정말 예뻐요!"));
	}

	@Test
	@DisplayName("방명록 수정 실패 - 작성자가 아님")
	void updateGuestbookByStranger() throws Exception {
		given(guestbookRepository.findById(5L)).willReturn(Optional.of(guestbook()));

		expectError(update(UPDATE_URL, "stranger", VALID_BODY),
			403, "GUESTBOOK_UPDATE_FORBIDDEN", "방명록 작성자만 수정할 수 있습니다.");
	}

	@Test
	@DisplayName("방명록 수정 실패 - 없는 방명록")
	void updateUnknownGuestbook() throws Exception {
		expectError(update(UPDATE_URL, "member", VALID_BODY), 404, "GUESTBOOK_NOT_FOUND", "존재하지 않는 방명록입니다.");
	}

	@Test
	@DisplayName("방명록 삭제 성공")
	void deleteGuestbook() throws Exception {
		given(guestbookRepository.findById(5L)).willReturn(Optional.of(guestbook()));

		remove(DELETE_URL, "member")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value(200))
			.andExpect(jsonPath("$.code").value("GUESTBOOK_DELETED"))
			.andExpect(jsonPath("$.message").value("방명록 삭제에 성공했습니다."))
			.andExpect(jsonPath("$.data").value(nullValue()));
	}

	@Test
	@DisplayName("방명록 삭제 실패 - 삭제 권한 없음")
	void deleteGuestbookByStranger() throws Exception {
		given(guestbookRepository.findById(5L)).willReturn(Optional.of(guestbook()));

		expectError(remove(DELETE_URL, "stranger"),
			403, "GUESTBOOK_DELETE_FORBIDDEN", "방명록 작성자나 드레스룸 주인만 삭제할 수 있습니다.");
	}

	@Test
	@DisplayName("방명록 삭제 실패 - 없는 방명록")
	void deleteUnknownGuestbook() throws Exception {
		expectError(remove(DELETE_URL, "member"), 404, "GUESTBOOK_NOT_FOUND", "존재하지 않는 방명록입니다.");
	}

	@Test
	@DisplayName("인증 실패 - 잘못된 토큰")
	void requestWithInvalidToken() throws Exception {
		given(jwtProcessor.validate("invalid")).willThrow(new InvalidTokenException());

		expectError(create(URL, "invalid", VALID_BODY), 401, "INVALID_TOKEN", "유효하지 않은 토큰입니다.");
	}

	@Test
	@DisplayName("인증 실패 - 만료된 토큰")
	void requestWithExpiredToken() throws Exception {
		given(jwtProcessor.validate("expired")).willThrow(new TokenExpiredException());

		expectError(list(URL, "expired"), 401, "TOKEN_EXPIRED", "만료된 토큰입니다.");
	}

	private static PartyMember member(Party party, Long id, Long userId, String nickname) {
		User user = withId(User.builder().build(), userId);
		return withId(PartyMember.builder().party(party).user(user).nickname(nickname).build(), id);
	}

	private static <T> T withId(T entity, Long id) {
		ReflectionTestUtils.setField((Object)entity, "id", id);
		return entity;
	}

	private static Guestbook withCreatedAt(Guestbook guestbook) {
		ReflectionTestUtils.setField(guestbook, "createdAt", LocalDateTime.of(2026, 12, 21, 14, 0));
		return guestbook;
	}

	private void registerToken(String token, Long userId) {
		Claims claims = mock(Claims.class);
		given(jwtProcessor.validate(token)).willReturn(claims);
		given(jwtProcessor.extractTokenType(claims)).willReturn(TokenType.ACCESS);
		given(jwtProcessor.extractUserId(claims)).willReturn(userId);
		given(jwtProcessor.extractUserRole(claims)).willReturn(UserRole.ROLE_USER);
		given(userService.existsById(userId)).willReturn(true);
	}

	private ResultActions create(String url, String token, String body) throws Exception {
		return perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body), token);
	}

	private Guestbook guestbook() {
		return withCreatedAt(withId(
			Guestbook.builder().author(member).target(owner).content("오늘 코디 대박").build(), 5L));
	}

	private ResultActions update(String url, String token, String body) throws Exception {
		return perform(patch(url).contentType(MediaType.APPLICATION_JSON).content(body), token);
	}

	private ResultActions remove(String url, String token) throws Exception {
		return perform(delete(url), token);
	}

	private ResultActions list(String url, String token) throws Exception {
		return perform(get(url), token);
	}

	private ResultActions perform(MockHttpServletRequestBuilder request, String token) throws Exception {
		if (token != null) {
			request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
		}
		return mockMvc.perform(request);
	}

	private void expectError(ResultActions result, int status, String code, String message) throws Exception {
		result.andExpect(status().is(status))
			.andExpect(jsonPath("$.status").value(status))
			.andExpect(jsonPath("$.code").value(code))
			.andExpect(jsonPath("$.message").value(message))
			.andExpect(jsonPath("$.data").value(nullValue()));
	}

	private static String body(String content) {
		return "{\"content\":\"%s\"}".formatted(content);
	}
}
