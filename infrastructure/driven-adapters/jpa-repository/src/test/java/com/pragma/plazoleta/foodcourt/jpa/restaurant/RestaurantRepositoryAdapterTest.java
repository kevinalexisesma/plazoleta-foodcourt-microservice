package com.pragma.plazoleta.foodcourt.jpa.restaurant;

import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantRepositoryAdapterTest {

    private static final String NIT = "900123456";

    @Mock
    private RestaurantDataRepository restaurantDataRepository;

    @InjectMocks
    private RestaurantRepositoryAdapter restaurantRepositoryAdapter;

    @Captor
    private ArgumentCaptor<RestaurantData> restaurantDataCaptor;

    private static Restaurant newRestaurant() {
        return Restaurant.builder()
                .name("Restaurante El Sabor")
                .address("Calle 10 # 5-20")
                .nit(NIT)
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(2L)
                .build();
    }

    private static RestaurantData savedRestaurantData() {
        return RestaurantData.builder()
                .id(1L)
                .name("Restaurante El Sabor")
                .address("Calle 10 # 5-20")
                .nit(NIT)
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(2L)
                .build();
    }

    private static DataIntegrityViolationException integrityViolation(String detail) {
        return new DataIntegrityViolationException(
                "could not execute statement", new SQLIntegrityConstraintViolationException(detail));
    }

    @Test
    void shouldSendMappedRestaurantToRepositoryAndReturnSavedRestaurant() {
        Restaurant restaurant = newRestaurant();
        RestaurantData savedRestaurantData = savedRestaurantData();
        when(restaurantDataRepository.save(any(RestaurantData.class))).thenReturn(savedRestaurantData);

        Restaurant savedRestaurant = restaurantRepositoryAdapter.save(restaurant);

        verify(restaurantDataRepository).save(restaurantDataCaptor.capture());
        assertThat(restaurantDataCaptor.getValue()).usingRecursiveComparison().isEqualTo(restaurant);
        assertThat(savedRestaurant).usingRecursiveComparison().isEqualTo(savedRestaurantData);
    }

    @Test
    void shouldReturnMappedRestaurantWhenItExists() {
        RestaurantData restaurantData = savedRestaurantData();
        when(restaurantDataRepository.findById(1L)).thenReturn(Optional.of(restaurantData));

        Optional<Restaurant> foundRestaurant = restaurantRepositoryAdapter.findById(1L);

        assertThat(foundRestaurant).hasValueSatisfying(restaurant ->
                assertThat(restaurant).usingRecursiveComparison().isEqualTo(restaurantData));
    }

    @Test
    void shouldReturnEmptyWhenRestaurantDoesNotExist() {
        when(restaurantDataRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Restaurant> foundRestaurant = restaurantRepositoryAdapter.findById(99L);

        assertThat(foundRestaurant).isEmpty();
    }

    @Test
    void shouldThrowAlreadyExistsWhenNitUniqueConstraintIsViolated() {
        DataIntegrityViolationException violation = integrityViolation(
                "Duplicate entry '900123456' for key 'restaurantes.uk_restaurantes_nit'");
        when(restaurantDataRepository.save(any(RestaurantData.class))).thenThrow(violation);
        Restaurant restaurant = newRestaurant();

        assertThatThrownBy(() -> restaurantRepositoryAdapter.save(restaurant))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage(ErrorMessage.NIT_ALREADY_EXISTS.format())
                .hasCause(violation);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "Column 'direccion' cannot be null")
    void shouldRethrowWhenAnotherConstraintIsViolated(String detail) {
        DataIntegrityViolationException violation = integrityViolation(detail);
        when(restaurantDataRepository.save(any(RestaurantData.class))).thenThrow(violation);
        Restaurant restaurant = newRestaurant();

        assertThatThrownBy(() -> restaurantRepositoryAdapter.save(restaurant))
                .isSameAs(violation);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldDelegateNitExistenceToRepository(boolean isRegistered) {
        when(restaurantDataRepository.existsByNit(NIT)).thenReturn(isRegistered);

        assertThat(restaurantRepositoryAdapter.existsByNit(NIT)).isEqualTo(isRegistered);
    }
}
