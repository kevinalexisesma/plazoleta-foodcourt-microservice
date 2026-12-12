package com.pragma.plazoleta.foodcourt.usecase.createrestaurant;

import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.DomainValidationException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.foodcourt.model.restaurant.validator.RestaurantValidator;
import com.pragma.plazoleta.foodcourt.model.user.User;
import com.pragma.plazoleta.foodcourt.model.user.gateways.UserGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateRestaurantUseCase {

    private static final String OWNER_ROLE_NAME = "OWNER";

    private final RestaurantRepository restaurantRepository;
    private final UserGateway userGateway;

    public Restaurant createRestaurant(Restaurant restaurant) {
        RestaurantValidator.validate(restaurant);
        validateOwnerRole(restaurant.getOwnerId());
        validateNitIsNotRegistered(restaurant.getNit());

        Restaurant restaurantToSave = restaurant.toBuilder()
                .id(null)
                .build();

        return restaurantRepository.save(restaurantToSave);
    }

    private void validateOwnerRole(Long ownerId) {
        User owner = userGateway.findById(ownerId)
                .orElseThrow(() -> new DomainValidationException(ErrorMessage.OWNER_NOT_FOUND.format(ownerId)));

        if (!OWNER_ROLE_NAME.equals(owner.getRole())) {
            throw new DomainValidationException(ErrorMessage.USER_IS_NOT_OWNER.format(ownerId));
        }
    }

    private void validateNitIsNotRegistered(String nit) {
        if (restaurantRepository.existsByNit(nit)) {
            throw new AlreadyExistsException(ErrorMessage.NIT_ALREADY_EXISTS.format());
        }
    }
}
