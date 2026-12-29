package org.sopt.clothes.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ClothesCategory {
	TOP("상의"),
	BOTTOM("하의"),
	OUTER("아우터"),
	SHOES("신발");

	private final String label;

	public boolean isCreatable() {
		return this != SHOES;
	}
}
