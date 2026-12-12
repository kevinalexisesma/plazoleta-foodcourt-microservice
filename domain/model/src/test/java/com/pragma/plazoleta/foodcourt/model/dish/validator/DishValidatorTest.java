package com.pragma.plazoleta.foodcourt.model.dish.validator;

import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.DishUpdate;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DishValidatorTest {

    private static final String BLANK = "   ";
    private static final String PRICE_MESSAGE = "The price must be a positive integer greater than 0";

    private static Dish validDish() {
        return Dish.builder()
                .name("Hamburguesa clásica")
                .price(25000)
                .description("Carne de res, queso cheddar y papas a la francesa")
                .imageUrl("https://cdn.example.com/dishes/hamburguesa.png")
                .categoryId(1L)
                .restaurantId(1L)
                .build();
    }

    private static void assertDishIsAccepted(Dish dish) {
        assertThatCode(() -> DishValidator.validate(dish))
                .doesNotThrowAnyException();
    }

    private static void assertDishIsRejected(Dish dish, String expectedMessage) {
        assertThatThrownBy(() -> DishValidator.validate(dish))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(expectedMessage);
    }

    private static void assertUpdateIsAccepted(DishUpdate dishUpdate) {
        assertThatCode(() -> DishValidator.validateUpdate(dishUpdate))
                .doesNotThrowAnyException();
    }

    private static void assertUpdateIsRejected(DishUpdate dishUpdate, String expectedMessage) {
        assertThatThrownBy(() -> DishValidator.validateUpdate(dishUpdate))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    void shouldNotThrowWhenAllFieldsAreValid() {
        assertDishIsAccepted(validDish());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenNameIsMissing(String name) {
        Dish dish = validDish().toBuilder()
                .name(name)
                .build();

        assertDishIsRejected(dish, "name is required");
    }

    @Test
    void shouldThrowWhenPriceIsMissing() {
        Dish dish = validDish().toBuilder()
                .price(null)
                .build();

        assertDishIsRejected(dish, "price is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenDescriptionIsMissing(String description) {
        Dish dish = validDish().toBuilder()
                .description(description)
                .build();

        assertDishIsRejected(dish, "description is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenImageUrlIsMissing(String imageUrl) {
        Dish dish = validDish().toBuilder()
                .imageUrl(imageUrl)
                .build();

        assertDishIsRejected(dish, "imageUrl is required");
    }

    @Test
    void shouldThrowWhenCategoryIdIsMissing() {
        Dish dish = validDish().toBuilder()
                .categoryId(null)
                .build();

        assertDishIsRejected(dish, "categoryId is required");
    }

    @Test
    void shouldThrowWhenRestaurantIdIsMissing() {
        Dish dish = validDish().toBuilder()
                .restaurantId(null)
                .build();

        assertDishIsRejected(dish, "restaurantId is required");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void shouldThrowWhenPriceIsNotPositive(int price) {
        Dish dish = validDish().toBuilder()
                .price(price)
                .build();

        assertDishIsRejected(dish, PRICE_MESSAGE);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 25000, Integer.MAX_VALUE})
    void shouldNotThrowWhenPriceIsPositive(int price) {
        Dish dish = validDish().toBuilder()
                .price(price)
                .build();

        assertDishIsAccepted(dish);
    }

    @Test
    void shouldAcceptUpdateWithPriceAndDescription() {
        assertUpdateIsAccepted(new DishUpdate(1, "Con doble carne"));
    }

    @Test
    void shouldAcceptUpdateWithOnlyPrice() {
        assertUpdateIsAccepted(new DishUpdate(30000, null));
    }

    @Test
    void shouldAcceptUpdateWithOnlyDescription() {
        assertUpdateIsAccepted(new DishUpdate(null, "Con doble carne"));
    }

    @Test
    void shouldRejectUpdateWithoutFields() {
        assertUpdateIsRejected(new DishUpdate(null, null), "At least one field must be sent to update");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectUpdateWhenPriceIsNotPositive(int price) {
        assertUpdateIsRejected(new DishUpdate(price, "Con doble carne"), PRICE_MESSAGE);
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = BLANK)
    void shouldRejectUpdateWhenDescriptionIsBlank(String description) {
        assertUpdateIsRejected(new DishUpdate(30000, description), "description is required");
    }
}
