package org.sopt.party.generator;

import java.security.SecureRandom;
import java.util.Locale;
import org.sopt.party.repository.PartyRepository;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

// 초대 코드 생성 및 사전 중복 확인
@Component
@RequiredArgsConstructor
public class InviteCodeGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_CODE_ATTEMPTS = 20;

    private final PartyRepository partyRepository;

    public String generate() {
        for (int attempt = 0; attempt < MAX_CODE_ATTEMPTS; attempt++) {
            String code = String.format(Locale.ROOT, "%08d", RANDOM.nextInt(100_000_000));
            if (!partyRepository.existsByInviteCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("초대 코드 생성에 실패했습니다.");
    }
}
