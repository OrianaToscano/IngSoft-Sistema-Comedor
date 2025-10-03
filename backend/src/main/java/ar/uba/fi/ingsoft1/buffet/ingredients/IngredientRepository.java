package ar.uba.fi.ingsoft1.buffet.ingredients;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
}
