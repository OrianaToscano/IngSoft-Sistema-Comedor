package ar.uba.fi.ingsoft1.buffet.ingredients;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    @Query(
            value = """
            SELECT COUNT(*) > 0
            FROM ingredients AS i
            JOIN product_ingredients AS pi
            ON i.id_ingredient = pi.id_ingredient
            JOIN purchasables AS p
            ON p.id_purchasable = pi.id_product
            WHERE i.id_ingredient = :ingredientId
            AND p.active = true
            """,
            nativeQuery = true
    )
    boolean existsProductThatDependsOnIngredient(@Param("ingredientId") long ingredientId);

    @Query(
            value = """
            SELECT p.id_purchasable
            FROM ingredients AS i
            JOIN product_ingredients AS pi
            ON i.id_ingredient = pi.id_ingredient
            JOIN purchasables AS p
            ON p.id_purchasable = pi.id_product
            WHERE i.id_ingredient = :ingredientId
            AND p.active = true
            """,
            nativeQuery = true
    )
    List<Long> getProductsThatDependOnIngredient(@Param("ingredientId") long ingredientId);
}
