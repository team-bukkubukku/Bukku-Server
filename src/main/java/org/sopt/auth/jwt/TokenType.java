package org.sopt.auth.jwt;

public enum TokenType {
	ACCESS,
	REFRESH;

	public String value() {
		return name().toLowerCase();
	}
}
