package com.pragma.plazoleta.foodcourt.usecase.createrestaurant;

import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.user.Role;
import com.pragma.plazoleta.foodcourt.model.user.User;
import com.pragma.plazoleta.foodcourt.model.user.gateways.UserGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateRestaurantUseCaseTest {

    private static final Long OWNER_ID = 1L;
    private static final String NIT = "900123456";

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private UserGateway userGateway;

    @InjectMocks
    private CreateRestaurantUseCase createRestaurantUseCase;

    @Captor
    private ArgumentCaptor<Restaurant> restaurantCaptor;

    private static Restaurant validRestaurant() {
        return Restaurant.builder()
                .name("Restaurante El Sabor")
                .address("Calle 10 # 5-20")
                .nit(NIT)
                .phone("+573005698325")
                .logoUrl("https://cdn.example.com/logos/el-sabor.png")
                .ownerId(OWNER_ID)
                .build();
    }

    private void givenUserHasRole(Role role) {
        User user = User.builder()
                .id(OWNER_ID)
                .role(role)
                .build();
        when(userGateway.findById(OWNER_ID)).thenReturn(Optional.of(user));
    }

    private void givenNitIsNotRegistered() {
        when(restaurantRepository.existsByNit(NIT)).thenReturn(false);
    }

    @Test
    void shouldReturnRestaurantSavedByRepository() {
        Restaurant savedRestaurant = validRestaurant().toBuilder()
                .id(10L)
                .build();
        givenUserHasRole(Role.OWNER);
        givenNitIsNotRegistered();
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(savedRestaurant);

        Restaurant result = createRestaurantUseCase.createRestaurant(validRestaurant());

        assertThat(result).isSameAs(savedRestaurant);
    }

    @Test
    void shouldSaveRestaurantWithoutTheIdSentInTheRequest() {
        Restaurant request = validRestaurant().toBuilder()
                .id(99L)
                .build();
        givenUserHasRole(Role.OWNER);
        givenNitIsNotRegistered();

        createRestaurantUseCase.createRestaurant(request);

        verify(restaurantRepository).save(restaurantCaptor.capture());
        Restaurant restaurantToSave = restaurantCaptor.getValue();
        assertThat(restaurantToSave.getId()).isNull();
        assertThat(restaurantToSave)
                .usingRecursiveComparison()
                .ignoringFields("id")
                .isEqualTo(request);
    }

    @Test
    void shouldThrowAndTouchNoDependencyWhenRestaurantIsInvalid() {
        Restaurant request = validRestaurant().toBuilder()
                .nit("90012345a")
                .build();

        assertThatThrownBy(() -> createRestaurantUseCase.createRestaurant(request))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("The NIT must consist solely of numbers");

        verifyNoInteractions(userGateway, restaurantRepository);
    }

    @Test
    void shouldThrowAndNotSaveWhenOwnerDoesNotExist() {
        when(userGateway.findById(OWNER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createRestaurantUseCase.createRestaurant(validRestaurant()))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("User 1 does not exist");

        verifyNoInteractions(restaurantRepository);
    }

    @ParameterizedTest
    @NullSource
    @EnumSource(value = Role.class, names = "OWNER", mode = EnumSource.Mode.EXCLUDE)
    void shouldThrowAndNotSaveWhenUserIsNotOwner(Role role) {
        givenUserHasRole(role);

        assertThatThrownBy(() -> createRestaurantUseCase.createRestaurant(validRestaurant()))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("User 1 does not have the owner role");

        verifyNoInteractions(restaurantRepository);
    }

    @Test
    void shouldThrowAndNotSaveWhenNitIsAlreadyRegistered() {
        givenUserHasRole(Role.OWNER);
        when(restaurantRepository.existsByNit(NIT)).thenReturn(true);

        assertThatThrownBy(() -> createRestaurantUseCase.createRestaurant(validRestaurant()))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage("This NIT is already registered");

        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }
}
