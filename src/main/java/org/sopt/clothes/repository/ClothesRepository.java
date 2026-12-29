package org.sopt.clothes.repository;

import java.util.List;

import org.sopt.clothes.entity.Clothes;
import org.sopt.clothes.entity.ClothesCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClothesRepository extends JpaRepository<Clothes, Long> {
	List<Clothes> findAllByPartyIdAndCategoryOrderByIdDesc(Long partyId, ClothesCategory category);
}
