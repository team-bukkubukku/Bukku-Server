package org.sopt.clothes.controller;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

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
import org.sopt.clothes.entity.Clothes;
import org.sopt.clothes.entity.ClothesCategory;
import org.sopt.clothes.repository.ClothesRepository;
import org.sopt.clothes.service.ClothesService;
import org.sopt.common.s3.service.ImageStorageService;
import org.sopt.party.repository.PartyMemberRepository;
import org.sopt.party.repository.PartyRepository;
import org.sopt.user.entity.UserRole;
import org.sopt.user.repository.UserRepository;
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

@WebMvcTest(ClothesController.class)
@Import({ClothesService.class, SecurityConfig.class, JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class})
class ClothesControllerTest {
	private static final String URL = "/api/v1/parties/1/clothes";
	private static final String UNKNOWN_PARTY_URL = "/api/v1/parties/404/clothes";
	private static final Long MEMBER_ID = 10L;
	private static final Long STRANGER_ID = 99L;
	private static final String VALID_BODY = body("블레이저", "TOP", "images/a");

	@Autowired
	private MockMvc mockMvc;
	@MockitoBean
	private ClothesRepository clothesRepository;
	@MockitoBean
	private ImageStorageService imageStorageService;
	@MockitoBean
	private PartyRepository partyRepository;
	@MockitoBean
	private PartyMemberRepository partyMemberRepository;
	@MockitoBean
	private UserRepository userRepository;
	@MockitoBean
	private JwtProcessor jwtProcessor;
	@MockitoBean
	private TokenBlacklistRepository tokenBlacklistRepository;
	@MockitoBean
	private UserService userService;

	@BeforeEach
	void setUp() {
		registerToken("member", MEMBER_ID);
		registerToken("stranger", STRANGER_ID);
		given(partyRepository.existsById(1L)).willReturn(true);
		given(partyMemberRepository.existsByParty_IdAndUser_IdAndLeftAtIsNull(1L, MEMBER_ID)).willReturn(true);
	}

	@Test
	@DisplayName("옷 추가 성공")
	void createClothes() throws Exception {
		given(clothesRepository.save(any(Clothes.class))).willAnswer(invocation -> {
			Clothes clothes = invocation.getArgument(0);
			ReflectionTestUtils.setField(clothes, "id", 6L);
			return clothes;
		});

		create(URL, "member", body("가".repeat(20), "TOP", "images/a"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.status").value(201))
			.andExpect(jsonPath("$.code").value("CLOTHES_CREATED"))
			.andExpect(jsonPath("$.message").value("새로운 옷이 추가되었습니다."))
			.andExpect(jsonPath("$.data.clothesId").value(6));
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"{\"category\":\"TOP\",\"imageKey\":\"images/a\"}",
		"{\"name\":\"블레이저\",\"imageKey\":\"images/a\"}",
		"{\"name\":\"블레이저\",\"category\":\"TOP\"}",
		"{\"name\":\" \",\"category\":\"TOP\",\"imageKey\":\"images/a\"}",
		"{\"name\":\"블레이저\",\"category\":\"TOP\",\"imageKey\":\"other/a\"}",
		"{\"name\":\"스무 글자를 훌쩍 넘어가는 아주 아주 긴 옷 이름\",\"category\":\"TOP\"}",
		"{\"name\":",
		""
	})
	@DisplayName("옷 추가 실패 - 필수값 누락, JSON 형식 오류")
	void createClothesWithInvalidRequest(String body) throws Exception {
		expectError(create(URL, "member", body), 400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
	}

	@Test
	@DisplayName("옷 추가 실패 - 이름 20자 초과")
	void createClothesWithTooLongName() throws Exception {
		expectError(create(URL, "member", body("가".repeat(21), "TOP", "images/a")),
			400, "CLOTHES_NAME_TOO_LONG", "옷 이름은 20자 이하여야 합니다.");
	}

	@ParameterizedTest
	@ValueSource(strings = {"SHOES", "HAT"})
	@DisplayName("옷 추가 실패 - 허용되지 않는 카테고리")
	void createClothesWithInvalidCategory(String category) throws Exception {
		expectError(create(URL, "member", body("블레이저", category, "images/a")),
			400, "INVALID_CATEGORY", "옷 추가는 TOP, BOTTOM, OUTER 카테고리만 가능합니다.");
	}

	@Test
	@DisplayName("옷 추가 실패 - 인증 없음")
	void createClothesWithoutToken() throws Exception {
		expectError(create(URL, null, VALID_BODY), 401, "UNAUTHORIZED", "인증되지 않은 사용자입니다.");
	}

	@Test
	@DisplayName("옷 추가 실패 - 파티원이 아님")
	void createClothesByStranger() throws Exception {
		expectError(create(URL, "stranger", VALID_BODY), 403, "NOT_PARTY_MEMBER", "파티 멤버만 옷을 추가할 수 있습니다.");
	}

	@Test
	@DisplayName("옷 추가 실패 - 없는 파티")
	void createClothesWithUnknownParty() throws Exception {
		expectError(create(UNKNOWN_PARTY_URL, "member", VALID_BODY), 404, "PARTY_NOT_FOUND", "해당 파티를 찾을 수 없습니다.");
	}

	@Test
	@DisplayName("옷 추가 실패 - 서버 내부 오류")
	void createClothesWithServerError() throws Exception {
		given(clothesRepository.save(any(Clothes.class))).willThrow(new IllegalStateException("DB 오류"));

		expectError(create(URL, "member", VALID_BODY), 500, "INTERNAL_SERVER_ERROR", "예상하지 못한 서버 에러");
	}

	@Test
	@DisplayName("옷 목록 조회 성공")
	void getClothes() throws Exception {
		Clothes clothes = Clothes.builder()
			.name("오버핏 블레이저").imageKey("images/a").category(ClothesCategory.TOP).build();
		ReflectionTestUtils.setField(clothes, "id", 1L);
		given(clothesRepository.findAllByPartyIdAndCategoryOrderByIdDesc(1L, ClothesCategory.TOP))
			.willReturn(List.of(clothes));
		given(imageStorageService.getImageUrl("images/a")).willReturn("https://example.com/images/a");

		list(URL + "?category=TOP", "member")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value(200))
			.andExpect(jsonPath("$.code").value("CLOTHES_LIST_FOUND"))
			.andExpect(jsonPath("$.message").value("옷 목록 조회에 성공했습니다."))
			.andExpect(jsonPath("$.data.clothes", hasSize(1)))
			.andExpect(jsonPath("$.data.clothes[0].clothesId").value(1))
			.andExpect(jsonPath("$.data.clothes[0].name").value("오버핏 블레이저"))
			.andExpect(jsonPath("$.data.clothes[0].imageUrl").value("https://example.com/images/a"))
			.andExpect(jsonPath("$.data.clothes[0].category").doesNotExist());
	}

	@Test
	@DisplayName("옷 목록 조회 성공 - 옷이 없으면 빈 배열")
	void getEmptyClothes() throws Exception {
		list(URL + "?category=SHOES", "member")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.clothes", hasSize(0)));
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "?category="})
	@DisplayName("옷 목록 조회 실패 - 카테고리 누락")
	void getClothesWithoutCategory(String query) throws Exception {
		expectError(list(URL + query, "member"), 400, "CATEGORY_REQUIRED", "카테고리(category)는 필수입니다.");
	}

	@Test
	@DisplayName("옷 목록 조회 실패 - 없는 카테고리")
	void getClothesWithInvalidCategory() throws Exception {
		expectError(list(URL + "?category=HAT", "member"),
			400, "INVALID_CATEGORY", "카테고리는 TOP, BOTTOM, OUTER, SHOES 중 하나여야 합니다.");
	}

	@Test
	@DisplayName("옷 목록 조회 실패 - 숫자가 아닌 파티 ID")
	void getClothesWithInvalidPartyId() throws Exception {
		expectError(list("/api/v1/parties/abc/clothes?category=TOP", "member"),
			400, "INVALID_REQUEST", "잘못된 요청 형식입니다.");
	}

	@Test
	@DisplayName("옷 목록 조회 실패 - 인증 없음")
	void getClothesWithoutToken() throws Exception {
		expectError(list(URL + "?category=TOP", null), 401, "UNAUTHORIZED", "인증되지 않은 사용자입니다.");
	}

	@Test
	@DisplayName("옷 목록 조회 실패 - 파티원이 아님")
	void getClothesByStranger() throws Exception {
		expectError(list(URL + "?category=TOP", "stranger"), 403, "NOT_PARTY_MEMBER", "파티 멤버만 옷장을 볼 수 있습니다.");
	}

	@Test
	@DisplayName("옷 목록 조회 실패 - 없는 파티")
	void getClothesWithUnknownParty() throws Exception {
		expectError(list(UNKNOWN_PARTY_URL + "?category=TOP", "member"),
			404, "PARTY_NOT_FOUND", "해당 파티를 찾을 수 없습니다.");
	}

	@Test
	@DisplayName("옷 목록 조회 실패 - 서버 내부 오류")
	void getClothesWithServerError() throws Exception {
		given(clothesRepository.findAllByPartyIdAndCategoryOrderByIdDesc(1L, ClothesCategory.TOP))
			.willThrow(new IllegalStateException("DB 오류"));

		expectError(list(URL + "?category=TOP", "member"), 500, "INTERNAL_SERVER_ERROR", "예상하지 못한 서버 에러");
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

		expectError(list(URL + "?category=TOP", "expired"), 401, "TOKEN_EXPIRED", "만료된 토큰입니다.");
	}

	@Test
	@DisplayName("요청 실패 - 지원하지 않는 Content-Type")
	void requestWithUnsupportedMediaType() throws Exception {
		expectError(perform(post(URL).contentType(MediaType.TEXT_PLAIN).content(VALID_BODY), "member"),
			415, "UNSUPPORTED_MEDIA_TYPE", "지원하지 않는 Content-Type입니다.");
	}

	@Test
	@DisplayName("요청 실패 - 지원하지 않는 HTTP 메서드")
	void requestWithUnsupportedMethod() throws Exception {
		expectError(perform(put(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY), "member"),
			405, "METHOD_NOT_ALLOWED", "지원하지 않는 HTTP 메서드");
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

	private static String body(String name, String category, String imageKey) {
		return "{\"name\":\"%s\",\"category\":\"%s\",\"imageKey\":\"%s\"}".formatted(name, category, imageKey);
	}
}
