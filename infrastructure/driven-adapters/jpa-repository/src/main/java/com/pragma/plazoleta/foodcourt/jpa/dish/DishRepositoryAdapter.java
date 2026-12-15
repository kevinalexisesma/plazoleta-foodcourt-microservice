package com.pragma.plazoleta.foodcourt.jpa.dish;

import com.pragma.plazoleta.foodcourt.jpa.mapper.DishDataMapper;
import com.pragma.plazoleta.foodcourt.jpa.mapper.PageDataMapper;
import com.pragma.plazoleta.foodcourt.model.dish.Dish;
import com.pragma.plazoleta.foodcourt.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.foodcourt.model.pagination.PageQuery;
import com.pragma.plazoleta.foodcourt.model.pagination.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DishRepositoryAdapter implements DishRepository {

    private static final Sort ALPHABETICAL_ORDER = Sort.by("name", "id");

    private final DishDataRepository dishDataRepository;

    @Override
    public Dish save(Dish dish) {
        DishData savedDish = dishDataRepository.save(DishDataMapper.toData(dish));
        return DishDataMapper.toDomain(savedDish);
    }

    @Override
    public Optional<Dish> findById(Long id) {
        return dishDataRepository.findById(id)
                .map(DishDataMapper::toDomain);
    }

    @Override
    public PageResult<Dish> findActiveByRestaurantId(Long restaurantId, Long categoryId, PageQuery pageQuery) {
        PageRequest pageRequest = PageDataMapper.toPageRequest(pageQuery, ALPHABETICAL_ORDER);
        Page<Dish> dishes = dishDataRepository.findActiveByRestaurantId(restaurantId, categoryId, pageRequest)
                .map(DishDataMapper::toDomain);

        return PageDataMapper.toPageResult(dishes);
    }

    @Override
    public List<Dish> findActiveByRestaurantIdAndIds(Long restaurantId, List<Long> dishIds) {
        return dishDataRepository.findByRestaurantIdAndActiveTrueAndIdIn(restaurantId, dishIds).stream()
                .map(DishDataMapper::toDomain)
                .toList();
    }
}
