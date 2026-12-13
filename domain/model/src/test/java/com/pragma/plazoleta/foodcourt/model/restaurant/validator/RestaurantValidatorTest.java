package com.pragma.plazoleta.foodcourt.model.restaurant.validator;

import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ForbiddenOperationException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RestaurantValidatorTest {

    private static final String BLANK = "   ";
    private static final String NIT_FORMAT_MESSAGE = "The NIT must consist solely of numbers";
    private static final String PHONE_FORMAT_MESSAGE = "The phone number must not be longer than 13 characters "
            + "and must consist only of digits and an optional +";
    private static final String NAME_ONLY_NUMBERS_MESSAGE = "The restaurant name cannot consist only of numbers";

    private static Restaurant validRestaurant() {
        return Restaurant.builder()
                .name("Restaurante El Sabor")
                .address("Calle 10 # 5-20")
                .nit("900123456")
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(1L)
                .build();
    }

    private static void assertRestaurantIsAccepted(Restaurant restaurant) {
        assertThatCode(() -> RestaurantValidator.validate(restaurant))
                .doesNotThrowAnyException();
    }

    private static void assertRestaurantIsRejected(Restaurant restaurant, String expectedMessage) {
        assertThatThrownBy(() -> RestaurantValidator.validate(restaurant))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    void shouldNotThrowWhenAllFieldsAreValid() {
        assertRestaurantIsAccepted(validRestaurant());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenNameIsMissing(String name) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .name(name)
                .build();

        assertRestaurantIsRejected(restaurant, "name is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenAddressIsMissing(String address) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .address(address)
                .build();

        assertRestaurantIsRejected(restaurant, "address is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenNitIsMissing(String nit) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .nit(nit)
                .build();

        assertRestaurantIsRejected(restaurant, "nit is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenPhoneIsMissing(String phone) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .phone(phone)
                .build();

        assertRestaurantIsRejected(restaurant, "phone is required");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = BLANK)
    void shouldThrowWhenLogoUrlIsMissing(String logoUrl) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .logoUrl(logoUrl)
                .build();

        assertRestaurantIsRejected(restaurant, "logoUrl is required");
    }

    @Test
    void shouldThrowWhenOwnerIdIsMissing() {
        Restaurant restaurant = validRestaurant().toBuilder()
                .ownerId(null)
                .build();

        assertRestaurantIsRejected(restaurant, "ownerId is required");
    }

    @ParameterizedTest
    @ValueSource(strings = {"90012345a", "900-123456", "900.123.456", "900 123456", "+900123456"})
    void shouldThrowWhenNitHasInvalidFormat(String nit) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .nit(nit)
                .build();

        assertRestaurantIsRejected(restaurant, NIT_FORMAT_MESSAGE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "9001234567"})
    void shouldNotThrowWhenNitHasOnlyDigits(String nit) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .nit(nit)
                .build();

        assertRestaurantIsAccepted(restaurant);
    }

    @ParameterizedTest
    @ValueSource(strings = {"+5730056983251", "12345678901234", "300569832a", "57+3005698325", "300 5698325", "+"})
    void shouldThrowWhenPhoneHasInvalidFormat(String phone) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .phone(phone)
                .build();

        assertRestaurantIsRejected(restaurant, PHONE_FORMAT_MESSAGE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"573005698325", "+573005698325", "1234567890123"})
    void shouldNotThrowWhenPhoneHasValidFormat(String phone) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .phone(phone)
                .build();

        assertRestaurantIsAccepted(restaurant);
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "0", "123 456", " 2024 "})
    void shouldThrowWhenNameHasOnlyNumbers(String name) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .name(name)
                .build();

        assertRestaurantIsRejected(restaurant, NAME_ONLY_NUMBERS_MESSAGE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Restaurante 123", "123 Sabores", "El 7", "McDonald's", "Pizza & Pasta"})
    void shouldNotThrowWhenNameIsNotOnlyNumbers(String name) {
        Restaurant restaurant = validRestaurant().toBuilder()
                .name(name)
                .build();

        assertRestaurantIsAccepted(restaurant);
    }

    @Test
    void shouldNotThrowWhenUserIsTheRestaurantOwner() {
        Restaurant restaurant = validRestaurant().toBuilder()
                .id(10L)
                .build();

        assertThatCode(() -> RestaurantValidator.validateOwnership(restaurant, 1L))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowForbiddenWhenUserIsNotTheRestaurantOwner() {
        Restaurant restaurant = validRestaurant().toBuilder()
                .id(10L)
                .build();

        assertThatThrownBy(() -> RestaurantValidator.validateOwnership(restaurant, 2L))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("User 2 is not the owner of restaurant 10");
    }
}
