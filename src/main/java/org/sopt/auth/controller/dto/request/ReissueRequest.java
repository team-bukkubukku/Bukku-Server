package org.sopt.auth.controller.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ReissueRequest(
	@NotBlank String refreshToken
) {
}
