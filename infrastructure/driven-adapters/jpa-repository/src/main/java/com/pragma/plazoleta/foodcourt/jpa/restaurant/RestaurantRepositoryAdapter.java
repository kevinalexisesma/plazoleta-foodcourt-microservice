package com.pragma.plazoleta.foodcourt.jpa.restaurant;

import com.pragma.plazoleta.foodcourt.jpa.mapper.RestaurantDataMapper;
import com.pragma.plazoleta.foodcourt.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.foodcourt.model.exception.ErrorMessage;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import com.pragma.plazoleta.foodcourt.model.restaurant.Restaurant;
import com.pragma.plazoleta.foodcourt.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RestaurantRepositoryAdapter implements RestaurantRepository {

    private static final String NIT_UNIQUE_CONSTRAINT = "uk_restaurantes_nit";
    private static final Sort ALPHABETICAL_ORDER = Sort.by("name", "id");

    private final RestaurantDataRepository restaurantDataRepository;

    @Override
    public Restaurant save(Restaurant restaurant) {
        try {
            RestaurantData savedRestaurant = restaurantDataRepository.save(RestaurantDataMapper.toData(restaurant));
            return RestaurantDataMapper.toDomain(savedRestaurant);
        } catch (DataIntegrityViolationException exception) {
            if (isNitUniqueViolation(exception)) {
                throw new AlreadyExistsException(ErrorMessage.NIT_ALREADY_EXISTS.format(), exception);
            }
            throw exception;
        }
    }

    @Override
    public Optional<Restaurant> findById(Long id) {
        return restaurantDataRepository.findById(id)
                .map(RestaurantDataMapper::toDomain);
    }

    @Override
    public PageResult<Restaurant> findAll(PageQuery pageQuery) {
        Page<Restaurant> restaurants = restaurantDataRepository
                .findAll(PageRequest.of(pageQuery.page(), pageQuery.size(), ALPHABETICAL_ORDER))
                .map(RestaurantDataMapper::toDomain);

        return new PageResult<>(
                restaurants.getContent(), restaurants.getTotalElements(), restaurants.getTotalPages());
    }

    @Override
    public boolean existsByNit(String nit) {
        return restaurantDataRepository.existsByNit(nit);
    }

    private boolean isNitUniqueViolation(DataIntegrityViolationException exception) {
        String detail = exception.getMostSpecificCause().getMessage();
        return detail != null && detail.contains(NIT_UNIQUE_CONSTRAINT);
    }
}
