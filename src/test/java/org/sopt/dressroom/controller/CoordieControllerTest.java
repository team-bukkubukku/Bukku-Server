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
import org.sopt.common.s3.service.ImageDeletionService;
import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.dressroom.entity.Coordie;
import org.sopt.dressroom.repository.CoordieRepository;
import org.sopt.dressroom.service.CoordieService;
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

@WebMvcTest(CoordieController.class)
@Import({CoordieService.class, SecurityConfig.class, JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class})
class CoordieControllerTest {
	private static final String URL = "/api/v1/members/1/coordies";
	private static final String UNKNOWN_MEMBER_URL = "/api/v1/members/404/coordies";
	private static final Long OWNER_ID = 10L;
	private static final Long MEMBER_ID = 20L;
	private static final Long STRANGER_ID = 99L;
	private static final String DELETE_URL = "/api/v1/coordies/5";
	private static final String VALID_BODY = body("오늘의 데일리룩", "images/a");

	@Autowired
	private MockMvc mockMvc;
	@MockitoBean
	private CoordieRepository coordieRepository;
	@MockitoBean
	private PartyMemberRepository partyMemberRepository;
	@MockitoBean
	private BlockService blockService;
	@MockitoBean
	private ImageDeletionService imageDeletionService;
	@MockitoBean
	private ImageStorageService imageStorageService;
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
	@DisplayName("코디 생성 성공")
	void createCoordie() throws Exception {
		given(coordieRepository.save(any(Coordie.class))).willAnswer(invocation -> {
			Coordie coordie = invocation.getArgument(0);
			return withCreatedAt(withId(coordie, 1L));
		});

		create(URL, "member", body("가".repeat(20), "images/a"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.status").value(201))
			.andExpect(jsonPath("$.code").value("COORDIE_CREATED"))
			.andExpect(jsonPath("$.message").value("코디 생성에 성공했습니다."))
			.andExpect(jsonPath("$.data.coordieId").value(1))
			.andExpect(jsonPath("$.data.createdAt").value("2026-12-21T14:00:00"));
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"{\"imageKey\":\"images/a\"}",
		"{\"title\":\"데일리룩\"}",
		"{\"title\":\" \",\"imageKey\":\"images/a\"}",
		"{\"title\":\"데일리룩\",\"imageKey\":\"other/a\"}",
		"{\"title\":\"스무 글자를 훌쩍 넘어가는 아주 아주 긴 코디 제목\"}",
		"{\"title\":",
		""
	})
	@DisplayName("코디 생성 실패 - 필수값 누락, JSON 형식 오류")
	void createCoordieWithInvalidRequest(String body) throws Exception {
		expectError(create(URL, "member", body), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
	}

	@Test
	@DisplayName("코디 생성 실패 - 제목 20자 초과")
	void createCoordieWithTooLongTitle() throws Exception {
		expectError(create(URL, "member", body("가".repeat(21), "images/a")),
			400, "COORDIE_TITLE_TOO_LONG", "코디 제목은 20자 이하여야 합니다.");
	}

	@Test
	@DisplayName("코디 생성 실패 - 인증 없음")
	void createCoordieWithoutToken() throws Exception {
		expectError(create(URL, null, VALID_BODY), 401, "UNAUTHORIZED", "인증되지 않은 사용자입니다.");
	}

	@Test
	@DisplayName("코디 생성 실패 - 같은 파티원이 아님")
	void createCoordieByStranger() throws Exception {
		expectError(create(URL, "stranger", VALID_BODY),
			403, "NOT_PARTY_MEMBER", "같은 파티 멤버에게만 코디를 만들 수 있습니다.");
	}

	@Test
	@DisplayName("코디 생성 실패 - 본인에게 생성")
	void createCoordieForMyself() throws Exception {
		registerToken("owner", OWNER_ID);
		given(partyMemberRepository.findByPartyIdAndUserIdAndLeftAtIsNull(5L, OWNER_ID)).willReturn(Optional.of(owner));

		expectError(create(URL, "owner", VALID_BODY),
			400, "CANNOT_CREATE_COORDIE_FOR_SELF", "본인에게는 코디를 만들 수 없습니다.");
	}

	@Test
	@DisplayName("코디 생성 실패 - 차단 관계")
	void createCoordieForBlockedUser() throws Exception {
		given(blockService.isBlockedBetween(MEMBER_ID, OWNER_ID)).willReturn(true);

		expectError(create(URL, "member", VALID_BODY),
			403, "BLOCKED_USER", "차단 관계인 사용자에게는 코디를 만들 수 없습니다.");
	}

	@Test
	@DisplayName("코디 생성 실패 - 없는 파티원")
	void createCoordieForUnknownMember() throws Exception {
		expectError(create(UNKNOWN_MEMBER_URL, "member", VALID_BODY),
			404, "PARTY_MEMBER_NOT_FOUND", "존재하지 않는 파티 멤버입니다.");
	}

	@Test
	@DisplayName("코디 생성 실패 - 서버 내부 오류")
	void createCoordieWithServerError() throws Exception {
		given(coordieRepository.save(any(Coordie.class))).willThrow(new IllegalStateException("DB 오류"));

		expectError(create(URL, "member", VALID_BODY), 500, "INTERNAL_SERVER_ERROR", "예상하지 못한 서버 에러");
	}

	@Test
	@DisplayName("코디 목록 조회 성공")
	void getCoordies() throws Exception {
		Coordie coordie = withCreatedAt(withId(
			Coordie.builder().creator(member).targetUser(owner).title("오늘의 데일리룩").imageKey("images/a").build(), 5L));
		given(coordieRepository.findAllVisibleByTargetUserId(1L, MEMBER_ID)).willReturn(List.of(coordie));
		given(imageStorageService.getImageUrl("images/a")).willReturn("https://example.com/images/a");

		list(URL, "member")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value(200))
			.andExpect(jsonPath("$.code").value("COORDIE_LIST_FOUND"))
			.andExpect(jsonPath("$.message").value("코디 목록 조회에 성공했습니다."))
			.andExpect(jsonPath("$.data.isMine").value(false))
			.andExpect(jsonPath("$.data.totalCount").value(1))
			.andExpect(jsonPath("$.data.coordies", hasSize(1)))
			.andExpect(jsonPath("$.data.coordies[0].coordieId").value(5))
			.andExpect(jsonPath("$.data.coordies[0].title").value("오늘의 데일리룩"))
			.andExpect(jsonPath("$.data.coordies[0].imageUrl").value("https://example.com/images/a"))
			.andExpect(jsonPath("$.data.coordies[0].creatorMemberId").value(2))
			.andExpect(jsonPath("$.data.coordies[0].creatorName").value("김민수"))
			.andExpect(jsonPath("$.data.coordies[0].isDeletable").value(true))
			.andExpect(jsonPath("$.data.coordies[0].createdAt").value("2026-12-21T14:00:00"));
	}

	@Test
	@DisplayName("코디 목록 조회 성공 - 코디가 없으면 빈 배열")
	void getEmptyCoordies() throws Exception {
		list(URL, "member")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.totalCount").value(0))
			.andExpect(jsonPath("$.data.coordies", hasSize(0)));
	}

	@Test
	@DisplayName("코디 목록 조회 실패 - 숫자가 아닌 파티원 ID")
	void getCoordiesWithInvalidMemberId() throws Exception {
		expectError(list("/api/v1/members/abc/coordies", "member"), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
	}

	@Test
	@DisplayName("코디 목록 조회 실패 - 인증 없음")
	void getCoordiesWithoutToken() throws Exception {
		expectError(list(URL, null), 401, "UNAUTHORIZED", "인증되지 않은 사용자입니다.");
	}

	@Test
	@DisplayName("코디 목록 조회 실패 - 같은 파티원이 아님")
	void getCoordiesByStranger() throws Exception {
		expectError(list(URL, "stranger"), 403, "NOT_PARTY_MEMBER", "같은 파티 멤버의 드레스룸만 볼 수 있습니다.");
	}

	@Test
	@DisplayName("코디 목록 조회 실패 - 차단 관계")
	void getCoordiesOfBlockedUser() throws Exception {
		given(blockService.isBlockedBetween(MEMBER_ID, OWNER_ID)).willReturn(true);

		expectError(list(URL, "member"), 403, "BLOCKED_USER", "차단 관계인 사용자의 드레스룸은 볼 수 없습니다.");
	}

	@Test
	@DisplayName("코디 목록 조회 실패 - 없는 파티원")
	void getCoordiesOfUnknownMember() throws Exception {
		expectError(list(UNKNOWN_MEMBER_URL, "member"), 404, "PARTY_MEMBER_NOT_FOUND", "존재하지 않는 파티 멤버입니다.");
	}

	@Test
	@DisplayName("코디 목록 조회 실패 - 서버 내부 오류")
	void getCoordiesWithServerError() throws Exception {
		given(coordieRepository.findAllVisibleByTargetUserId(1L, MEMBER_ID))
			.willThrow(new IllegalStateException("DB 오류"));

		expectError(list(URL, "member"), 500, "INTERNAL_SERVER_ERROR", "예상하지 못한 서버 에러");
	}

	@Test
	@DisplayName("코디 삭제 성공")
	void deleteCoordie() throws Exception {
		givenCoordie();

		remove(DELETE_URL, "member")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value(200))
			.andExpect(jsonPath("$.code").value("COORDIE_DELETED"))
			.andExpect(jsonPath("$.message").value("코디 삭제에 성공했습니다."))
			.andExpect(jsonPath("$.data").value(nullValue()));
	}

	@Test
	@DisplayName("코디 삭제 실패 - 숫자가 아닌 코디 ID")
	void deleteCoordieWithInvalidId() throws Exception {
		expectError(remove("/api/v1/coordies/abc", "member"), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
	}

	@Test
	@DisplayName("코디 삭제 실패 - 인증 없음")
	void deleteCoordieWithoutToken() throws Exception {
		expectError(remove(DELETE_URL, null), 401, "UNAUTHORIZED", "인증되지 않은 사용자입니다.");
	}

	@Test
	@DisplayName("코디 삭제 실패 - 삭제 권한 없음")
	void deleteCoordieByStranger() throws Exception {
		givenCoordie();

		expectError(remove(DELETE_URL, "stranger"),
			403, "COORDIE_DELETE_FORBIDDEN", "코디를 만든 사람이나 받은 사람만 삭제할 수 있습니다.");
	}

	@Test
	@DisplayName("코디 삭제 실패 - 없는 코디")
	void deleteUnknownCoordie() throws Exception {
		expectError(remove(DELETE_URL, "member"), 404, "COORDIE_NOT_FOUND", "존재하지 않는 코디입니다.");
	}

	@Test
	@DisplayName("코디 삭제 실패 - 서버 내부 오류")
	void deleteCoordieWithServerError() throws Exception {
		given(coordieRepository.findById(5L)).willThrow(new IllegalStateException("DB 오류"));

		expectError(remove(DELETE_URL, "member"), 500, "INTERNAL_SERVER_ERROR", "예상하지 못한 서버 에러");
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

	private static Coordie withCreatedAt(Coordie coordie) {
		ReflectionTestUtils.setField(coordie, "createdAt", LocalDateTime.of(2026, 12, 21, 14, 0));
		return coordie;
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

	private void givenCoordie() {
		given(coordieRepository.findById(5L)).willReturn(Optional.of(withId(
			Coordie.builder().creator(member).targetUser(owner).title("데일리룩").imageKey("images/a").build(), 5L)));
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

	private static String body(String title, String imageKey) {
		return "{\"title\":\"%s\",\"imageKey\":\"%s\"}".formatted(title, imageKey);
	}
}
